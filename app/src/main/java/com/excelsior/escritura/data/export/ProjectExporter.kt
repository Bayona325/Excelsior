package com.excelsior.escritura.data.export

import android.content.ContentResolver
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.data.local.FragmentEntity
import com.excelsior.escritura.data.local.FragmentAreaEntity
import com.excelsior.escritura.data.repository.ProjectExportData
import com.excelsior.escritura.data.repository.ProjectRepository
import com.excelsior.escritura.domain.model.ProjectType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(val mimeType: String, val extension: String) {
    PDF("application/pdf", "pdf"),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx"),
    HTML("text/html", "html")
}

class ProjectExporter(
    private val repository: ProjectRepository,
    private val contentResolver: ContentResolver
) {
    suspend fun export(projectId: Long, destination: Uri, format: ExportFormat) =
        withContext(Dispatchers.IO) {
            val data = repository.getExportData(projectId)
            val output = contentResolver.openOutputStream(destination, "w")
                ?: throw IOException("No se pudo abrir el destino de exportación.")
            output.use {
                when (format) {
                    ExportFormat.PDF -> writePdf(
                        it, data.project.name, data.project.type, data.areas, data.fragments, data.fragmentAreas
                    )
                    ExportFormat.DOCX -> DocxDocumentWriter.write(
                        it,
                        data.project.name,
                        data.project.type,
                        data.areas,
                        data.fragments,
                        data.fragmentAreas
                    )
                    ExportFormat.HTML -> writeHtml(it, data)
                }
            }
        }

    private fun writePdf(
        output: OutputStream,
        projectName: String,
        projectType: String,
        areas: List<AreaEntity>,
        fragments: List<FragmentEntity>,
        fragmentAreas: List<FragmentAreaEntity>
    ) {
        val document = PdfDocument()
        try {
            PdfWriter(document, projectName, projectType, areas, fragments, fragmentAreas).write()
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun writeHtml(output: OutputStream, data: ProjectExportData) {
        fun esc(value: String) = value.replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")
        fun paragraphs(value: String) = value.split(Regex("\\n\\s*\\n")).joinToString("") {
            "<p>${esc(it).replace("\n", "<br>")}</p>"
        }
        val html = buildString {
            append("<!doctype html><html lang=\"es\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>${esc(data.project.name)}</title>")
            append("<style>body{max-width:48rem;margin:3rem auto;padding:0 1.25rem;color:#282725;font:1.05rem/1.75 Georgia,serif}h1,h2,h3{font-family:Arial,sans-serif;line-height:1.25}h1{color:#15354d}section{margin:2.5rem 0}article{margin:1.5rem 0}small{color:#666}</style></head><body>")
            append("<header><h1>${esc(data.project.name)}</h1><p>${esc(ProjectType.fromStoredValue(data.project.type).label)}</p></header>")
            append("<nav><h2>Índice</h2><ul><li><a href=\"#historias\">Historias</a></li><li><a href=\"#mundo\">Worldbuilding</a></li><li><a href=\"#notas\">Notas organizadas</a></li></ul></nav>")
            append("<main><section id=\"historias\"><h2>Historias</h2>")
            data.stories.forEach { story ->
                append("<article><h3>${esc(story.name)}${if (story.kind == "AU") " (AU)" else ""}</h3>")
                data.arcs.filter { it.storyId == story.id }.forEach { arc ->
                    append("<h3>${esc(arc.title)}</h3>")
                    data.chapters.filter { it.arcId == arc.id }.forEach { chapter ->
                        append("<h4>${esc(chapter.title)}</h4>")
                        if (chapter.content.isNotBlank()) append(paragraphs(chapter.content))
                        data.scenes.filter { it.chapterId == chapter.id }.forEach { scene ->
                            append("<h5>${esc(scene.title)}</h5>")
                            if (scene.content.isNotBlank()) append(paragraphs(scene.content))
                        }
                    }
                }
                append("</article>")
            }
            append("</section><section id=\"mundo\"><h2>Worldbuilding</h2>")
            data.worldEntries.groupBy { it.type }.forEach { (type, entries) ->
                append("<h3>${esc(type)}</h3>")
                entries.forEach { entry ->
                    append("<article><h4>${esc(entry.name)}</h4>")
                    if (entry.summary.isNotBlank()) append("<p><strong>${esc(entry.summary)}</strong></p>")
                    if (entry.details.isNotBlank()) append(paragraphs(entry.details))
                    val linkedNames = data.worldRelationships.filter { it.sourceEntryId == entry.id }
                        .mapNotNull { relation -> data.worldEntries.find { it.id == relation.targetEntryId }?.let { "${relation.label}: ${it.name}" } }
                    if (linkedNames.isNotEmpty()) append("<p><small>${esc(linkedNames.joinToString(" · "))}</small></p>")
                    append("</article>")
                }
            }
            append("</section><section id=\"notas\"><h2>Notas organizadas</h2>")
            val assigned = data.fragmentAreas.groupBy { it.fragmentId }.mapValues { row -> row.value.map { it.areaId } }
            val grouped = data.areas.associate { area -> area.name to data.fragments.filter { it.areaId == area.id || area.id in assigned[it.id].orEmpty() }.distinctBy { it.id } }.toMutableMap()
            grouped["Sin clasificar"] = data.fragments.filter { it.areaId == null && assigned[it.id].isNullOrEmpty() }
            grouped.forEach { (name, fragments) ->
                append("<h3>${esc(name)}</h3>")
                fragments.forEach { fragment ->
                    append("<article>")
                    if (fragment.title.isNotBlank()) append("<h4>${esc(fragment.title)}</h4>")
                    append(paragraphs(fragment.text))
                    fragment.sourcePage?.let { append("<small>Página de origen: $it</small>") }
                    append("</article>")
                }
            }
            append("</section></main></body></html>")
        }
        output.write(html.toByteArray(Charsets.UTF_8))
    }

}

internal object DocxDocumentWriter {
    fun write(
        output: OutputStream,
        projectName: String,
        projectType: String,
        areas: List<AreaEntity>,
        fragments: List<FragmentEntity>,
        fragmentAreas: List<FragmentAreaEntity>
    ) {
        ZipOutputStream(output, Charsets.UTF_8).use { zip ->
            zip.writeEntry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                    <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                    <Default Extension="xml" ContentType="application/xml"/>
                    <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
                    </Types>""".trimIndent()
            )
            zip.writeEntry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
                    </Relationships>""".trimIndent()
            )
            zip.writeEntry("word/document.xml", createDocumentXml(projectName, projectType, areas, fragments, fragmentAreas))
        }
    }

    private fun createDocumentXml(
        projectName: String,
        projectType: String,
        areas: List<AreaEntity>,
        fragments: List<FragmentEntity>,
        fragmentAreas: List<FragmentAreaEntity>
    ): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
        append(paragraph(projectName, bold = true, size = 36))
        append(paragraph(ProjectType.fromStoredValue(projectType).label, size = 24))
        append(paragraph(""))
        val linkedAreaIds = fragmentAreas.groupBy { it.fragmentId }.mapValues { (_, rows) -> rows.map { it.areaId }.toSet() }
        appendAreaContent("Sin clasificar", fragments.filter { it.areaId == null && linkedAreaIds[it.id].isNullOrEmpty() })
        areas.forEach { area ->
            appendAreaContent(area, fragments.filter {
                it.areaId == area.id || area.id in linkedAreaIds[it.id].orEmpty()
            }.distinctBy { it.id })
        }
        append(
            """<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr>"""
        )
        append("</w:body></w:document>")
    }

    private fun StringBuilder.appendAreaContent(area: AreaEntity, fragments: List<FragmentEntity>) {
        appendAreaContent(area.name, fragments)
    }

    private fun StringBuilder.appendAreaContent(title: String, fragments: List<FragmentEntity>) {
        append(paragraph(title, bold = true, size = 28))
        if (fragments.isEmpty()) {
            append(paragraph("Sin fragmentos."))
        } else {
            fragments.forEach { fragment ->
                append(paragraph(fragment.text))
                if (fragment.customFields.isNotBlank()) append(paragraph(fragment.customFields, italic = true))
                fragment.sourcePage?.let { append(paragraph("Página de origen: $it", italic = true, size = 18)) }
            }
        }
    }

    private fun paragraph(text: String, bold: Boolean = false, italic: Boolean = false, size: Int = 22): String {
        val runProperties = buildString {
            if (bold) append("<w:b/>")
            if (italic) append("<w:i/>")
            append("""<w:sz w:val="$size"/>""")
        }
        val runs = text.split('\n').mapIndexed { index, line ->
            (if (index > 0) "<w:r><w:br/></w:r>" else "") +
                """<w:r><w:rPr>$runProperties</w:rPr><w:t xml:space="preserve">${line.escapeXml()}</w:t></w:r>"""
        }.joinToString("")
        return "<w:p>$runs</w:p>"
    }

    private fun String.escapeXml(): String = replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private fun ZipOutputStream.writeEntry(name: String, contents: String) {
        putNextEntry(ZipEntry(name))
        write(contents.toByteArray(Charsets.UTF_8))
        closeEntry()
    }
}

private class PdfWriter(
    private val document: PdfDocument,
    private val projectName: String,
    private val projectType: String,
    private val areas: List<AreaEntity>,
    private val fragments: List<FragmentEntity>,
    private val fragmentAreas: List<FragmentAreaEntity>
) {
    private val pageWidth = 595
    private val pageHeight = 842
    private val margin = 44f
    private val maxTextWidth = pageWidth - margin * 2
    private var pageNumber = 0
    private lateinit var page: PdfDocument.Page
    private var y = margin

    fun write() {
        newPage()
        drawText(projectName, titlePaint)
        drawText(ProjectType.fromStoredValue(projectType).label, subtitlePaint)
        drawText("", bodyPaint)
        val linkedAreaIds = fragmentAreas.groupBy { it.fragmentId }.mapValues { (_, rows) -> rows.map { it.areaId }.toSet() }
        drawArea("Sin clasificar", fragments.filter { it.areaId == null && linkedAreaIds[it.id].isNullOrEmpty() })
        areas.forEach { area ->
            drawArea(area.name, fragments.filter {
                it.areaId == area.id || area.id in linkedAreaIds[it.id].orEmpty()
            }.distinctBy { it.id })
        }
        document.finishPage(page)
    }

    private fun drawArea(title: String, areaFragments: List<FragmentEntity>) {
        ensureSpace(32f)
        drawText(title, headingPaint)
        if (areaFragments.isEmpty()) {
            drawText("Sin fragmentos.", bodyPaint)
        } else {
            areaFragments.forEach { fragment ->
                wrap(fragment.text, bodyPaint).forEach { line -> drawText(line, bodyPaint) }
                if (fragment.customFields.isNotBlank()) {
                    wrap(fragment.customFields, sourcePaint).forEach { line -> drawText(line, sourcePaint) }
                }
                fragment.sourcePage?.let { drawText("Página de origen: $it", sourcePaint) }
                y += 8f
            }
        }
        y += 8f
    }

    private fun drawText(text: String, paint: Paint) {
        val lineHeight = paint.fontSpacing
        val lines = if (text.isEmpty()) listOf("") else wrap(text, paint)
        lines.forEach { line ->
            ensureSpace(lineHeight)
            page.canvas.drawText(line, margin, y, paint)
            y += lineHeight
        }
    }

    private fun wrap(text: String, paint: Paint): List<String> {
        val lines = mutableListOf<String>()
        text.split('\n').forEach { sourceLine ->
            if (sourceLine.isEmpty()) {
                lines += ""
            } else {
                var start = 0
                while (start < sourceLine.length) {
                    val measured = paint.breakText(sourceLine, start, sourceLine.length, true, maxTextWidth, null)
                        .coerceAtLeast(1)
                    var end = (start + measured).coerceAtMost(sourceLine.length)
                    if (end < sourceLine.length) {
                        val whitespace = sourceLine.lastIndexOf(' ', end - 1)
                        if (whitespace > start) end = whitespace + 1
                    }
                    lines += sourceLine.substring(start, end).trimEnd()
                    start = end
                    while (start < sourceLine.length && sourceLine[start].isWhitespace()) start++
                }
            }
        }
        return lines
    }

    private fun ensureSpace(height: Float) {
        if (y + height > pageHeight - margin) {
            document.finishPage(page)
            newPage()
        }
    }

    private fun newPage() {
        pageNumber++
        page = document.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        y = margin
    }

    private fun makePaint(size: Float, bold: Boolean = false, color: Int = 0xFF202124.toInt()): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            typeface = if (bold) Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) else Typeface.SANS_SERIF
            this.color = color
        }

    private val titlePaint = makePaint(24f, bold = true)
    private val subtitlePaint = makePaint(14f, color = 0xFF5F6368.toInt())
    private val headingPaint = makePaint(18f, bold = true)
    private val bodyPaint = makePaint(11f)
    private val sourcePaint = makePaint(9f, color = 0xFF5F6368.toInt())
}
