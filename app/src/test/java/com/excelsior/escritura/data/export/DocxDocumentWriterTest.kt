package com.excelsior.escritura.data.export

import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.data.local.FragmentEntity
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DocxDocumentWriterTest {
    @Test
    fun writesValidDocxWithAreasOriginalTextAndSourcePages() {
        val output = ByteArrayOutputStream()
        DocxDocumentWriter.write(
            output = output,
            projectName = "Tomo & <uno>",
            projectType = "NOVELA",
            areas = listOf(AreaEntity(id = 3, projectId = 1, name = "Personajes", sortOrder = 0, isDefault = true)),
            fragments = listOf(
                FragmentEntity(
                    projectId = 1,
                    areaId = null,
                    text = "Nota sin clasificar",
                    sourcePage = 2,
                    sortOrder = 0,
                    updatedAt = 0
                ),
                FragmentEntity(
                    projectId = 1,
                    areaId = 3,
                    text = "A < B & C",
                    sourcePage = 7,
                    sortOrder = 1,
                    updatedAt = 0
                )
            )
        )

        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(output.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
            }
        }

        assertTrue(entries.containsKey("[Content_Types].xml"))
        assertTrue(entries.containsKey("_rels/.rels"))
        val documentXml = entries.getValue("word/document.xml")
        val document = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder().parse(ByteArrayInputStream(documentXml.toByteArray(Charsets.UTF_8)))
        val content = document.documentElement.textContent

        assertTrue(content.contains("Tomo & <uno>"))
        assertTrue(content.contains("Nota sin clasificar"))
        assertTrue(content.contains("A < B & C"))
        assertTrue(content.contains("Página de origen: 7"))
        assertTrue(documentXml.indexOf("Sin clasificar") < documentXml.indexOf("Personajes"))
        assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml",
            entries.getValue("[Content_Types].xml").let {
                val types = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(ByteArrayInputStream(it.toByteArray(Charsets.UTF_8)))
                types.getElementsByTagName("Override").item(0).attributes
                    .getNamedItem("ContentType").nodeValue
            }
        )
    }
}
