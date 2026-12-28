package com.excelsior.escritura.data.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSegmenterTest {
    @Test
    fun splitsParagraphsWithoutDroppingAnyCharacters() {
        val text = "Primera idea.\n\nSegunda idea.\n\nTercera idea."

        val blocks = TextSegmenter.split(text)

        assertEquals(text, blocks.joinToString(""))
        assertEquals(3, blocks.size)
    }

    @Test
    fun longTextIsSplitAtWordBoundariesAndRespectsMaximumSize() {
        val text = (1..80).joinToString(" ") { "palabra$it" }

        val blocks = TextSegmenter.split(text, maxCharacters = 40)

        assertTrue(blocks.all { it.length <= 40 })
        assertEquals(text, blocks.joinToString(""))
    }
}
