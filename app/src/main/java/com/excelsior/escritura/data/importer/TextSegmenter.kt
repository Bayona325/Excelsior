package com.excelsior.escritura.data.importer

object TextSegmenter {
    const val MAX_BLOCK_CHARACTERS = 3_000

    fun split(text: String, maxCharacters: Int = MAX_BLOCK_CHARACTERS): List<String> {
        require(maxCharacters > 0) { "El tamaño máximo debe ser mayor que cero." }
        if (text.isEmpty()) return emptyList()

        val paragraphs = mutableListOf<String>()
        val paragraphBreak = Regex("(?:\\r?\\n[\\t ]*){2,}")
        var paragraphStart = 0
        paragraphBreak.findAll(text).forEach { match ->
            val paragraphEnd = match.range.last + 1
            paragraphs += text.substring(paragraphStart, paragraphEnd)
            paragraphStart = paragraphEnd
        }
        if (paragraphStart < text.length) paragraphs += text.substring(paragraphStart)

        return paragraphs.flatMap { splitLongBlock(it, maxCharacters) }
    }

    private fun splitLongBlock(text: String, maxCharacters: Int): List<String> {
        if (text.length <= maxCharacters) return listOf(text)
        val blocks = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            val hardEnd = minOf(start + maxCharacters, text.length)
            if (hardEnd == text.length) {
                blocks += text.substring(start)
                break
            }
            val searchEnd = hardEnd.coerceAtMost(text.lastIndex)
            val breakAt = text.lastIndexOfAny(charArrayOf(' ', '\n', '\r', '\t'), searchEnd)
            val end = if (breakAt >= start + maxCharacters / 2) breakAt + 1 else hardEnd
            blocks += text.substring(start, end)
            start = end
        }
        return blocks
    }
}
