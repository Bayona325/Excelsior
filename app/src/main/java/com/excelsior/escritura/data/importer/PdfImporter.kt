package com.excelsior.escritura.data.importer

import android.content.Context
import android.util.Xml
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.Locale

data class PdfPageText(val pageNumber: Int, val text: String)

data class PdfImportResult(
    val fileHash: String,
    val pages: List<PdfPageText>,
    val totalPages: Int = pages.size
)

class PdfImporter(private val context: Context) {
    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun displayName(uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor: Cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
            }
            ?: "Documento.pdf"
    }

    suspend fun extract(
        uri: Uri,
        onProgress: (page: Int, total: Int, usingOcr: Boolean) -> Unit
    ): PdfImportResult = withContext(Dispatchers.IO) {
        PDFBoxResourceLoader.init(context)
        val tempFile = File.createTempFile("excelsior-pdf-", ".pdf", context.cacheDir)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("No se pudo abrir el PDF seleccionado.")
            input.use { source ->
                DigestInputStream(source, digest).use { digestInput ->
                    FileOutputStream(tempFile).use { output -> digestInput.copyTo(output) }
                }
            }
            val fileHash = digest.digest().toHex()
            val pages = ArrayList<PdfPageText>()
            val displayName = displayName(uri)
            val extension = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
            if (extension in setOf("txt", "md", "markdown", "docx")) {
                val text = when (extension) {
                    "docx" -> extractDocxText(tempFile)
                    else -> tempFile.readText(Charsets.UTF_8).removePrefix("\uFEFF")
                }.trim()
                onProgress(1, 1, false)
                if (text.isNotBlank()) pages += PdfPageText(1, text)
                return@withContext PdfImportResult(fileHash, pages, 1)
            }
            if (extension.isNotBlank() && extension != "pdf") {
                throw IOException("Formato no compatible. Selecciona PDF, DOCX, Markdown o TXT.")
            }
            var totalPages = 0

            try {
            PDDocument.load(tempFile).use { document ->
                if (document.isEncrypted) {
                    throw IOException("El PDF está protegido con contraseña y no se puede leer.")
                }
                val fileDescriptor = ParcelFileDescriptor.open(
                    tempFile,
                    ParcelFileDescriptor.MODE_READ_ONLY
                )
                PdfRenderer(fileDescriptor).use { renderer ->
                    val pageCount = maxOf(document.numberOfPages, renderer.pageCount)
                    totalPages = pageCount
                    for (pageIndex in 0 until pageCount) {
                        val pageNumber = pageIndex + 1
                        val extractedText = if (pageIndex < document.numberOfPages) {
                            val stripper = PDFTextStripper().apply {
                                startPage = pageNumber
                                endPage = pageNumber
                            }
                            stripper.getText(document).trim()
                        } else {
                            ""
                        }
                        val needsOcr = extractedText.length < MIN_TEXT_LENGTH
                        onProgress(pageNumber, pageCount, needsOcr)
                        val pageText = if (needsOcr && pageIndex < renderer.pageCount) {
                            recognizePage(renderer, pageIndex)
                        } else {
                            extractedText
                        }
                        if (pageText.isNotBlank()) {
                            pages += PdfPageText(pageNumber, pageText)
                        }
                    }
                }
            }
            } catch (parseError: IOException) {
                // Recover PDFs whose page-tree objects PDFBox cannot parse when the
                // Android renderer can still open and rasterize all pages.
                pages.clear()
                try {
                    totalPages = extractWithOcr(tempFile, pages, onProgress)
                } catch (renderError: Exception) {
                    renderError.addSuppressed(parseError)
                    throw IOException(
                        "No se pudo leer la estructura ni abrir las pÃ¡ginas del PDF. " +
                            "Prueba a abrirlo y guardarlo de nuevo como PDF.",
                        renderError
                    )
                }
            }
            PdfImportResult(fileHash, pages, totalPages)
        } finally {
            tempFile.delete()
        }
    }

    private fun extractDocxText(file: File): String {
        var documentXml: ByteArray? = null
        ZipInputStream(file.inputStream()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.name == "word/document.xml") {
                    val buffer = ByteArrayOutputStream()
                    zip.copyTo(buffer)
                    documentXml = buffer.toByteArray()
                    break
                }
            }
        }
        val xml = documentXml ?: throw IOException("El DOCX no contiene el documento principal de Word.")
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(xml), "UTF-8")
        val text = StringBuilder()
        var insideText = false
        while (parser.eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                org.xmlpull.v1.XmlPullParser.START_TAG -> when (parser.name) {
                    "t" -> insideText = true
                    "tab" -> text.append('\t')
                    "br" -> text.append('\n')
                }
                org.xmlpull.v1.XmlPullParser.TEXT -> if (insideText) text.append(parser.text)
                org.xmlpull.v1.XmlPullParser.END_TAG -> when (parser.name) {
                    "t" -> insideText = false
                    "p" -> text.append('\n')
                    "tr" -> text.append('\n')
                }
            }
            parser.next()
        }
        return text.toString()
    }

    private suspend fun extractWithOcr(
        file: File,
        pages: MutableList<PdfPageText>,
        onProgress: (page: Int, total: Int, usingOcr: Boolean) -> Unit
    ): Int {
        val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        PdfRenderer(fileDescriptor).use { renderer ->
            for (pageIndex in 0 until renderer.pageCount) {
                val pageNumber = pageIndex + 1
                onProgress(pageNumber, renderer.pageCount, true)
                val text = recognizePage(renderer, pageIndex)
                if (text.isNotBlank()) pages += PdfPageText(pageNumber, text)
            }
            return renderer.pageCount
        }
    }

    private suspend fun recognizePage(renderer: PdfRenderer, pageIndex: Int): String {
        renderer.openPage(pageIndex).use { page ->
            val scale = minOf(2f, MAX_RENDER_DIMENSION.toFloat() / maxOf(page.width, page.height))
            val bitmap = Bitmap.createBitmap(
                (page.width * scale).toInt().coerceAtLeast(1),
                (page.height * scale).toInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            try {
                page.render(
                    bitmap,
                    null,
                    Matrix().apply { setScale(scale, scale) },
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                )
                return recognizer.process(InputImage.fromBitmap(bitmap, 0)).await().text
            } finally {
                bitmap.recycle()
            }
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") {
        String.format(Locale.ROOT, "%02x", it)
    }

    companion object {
        private const val MIN_TEXT_LENGTH = 24
        private const val MAX_RENDER_DIMENSION = 2400
    }
}
