package com.jarforge.ide.feature.editor

/** A half-open match range in Kotlin/JVM UTF-16 offsets. */
data class EditorSearchMatch(val start: Int, val end: Int)

/** Pure, allocation-conscious search helpers for the current editor document. */
object EditorSearch {
    /**
     * Finds every occurrence of [query]. Matches may overlap; offsets are UTF-16 indices,
     * matching Compose TextFieldState selection coordinates.
     */
    fun findAll(
        text: CharSequence,
        query: String,
        ignoreCase: Boolean = true
    ): List<EditorSearchMatch> {
        if (query.isEmpty() || query.length > text.length) return emptyList()

        val matches = ArrayList<EditorSearchMatch>()
        // KMP keeps worst-case work linear even for repetitive source text and long queries.
        val prefix = IntArray(query.length)
        var matched = 0
        for (index in 1 until query.length) {
            while (matched > 0 && !sameChar(query[index], query[matched], ignoreCase)) {
                matched = prefix[matched - 1]
            }
            if (sameChar(query[index], query[matched], ignoreCase)) matched++
            prefix[index] = matched
        }

        matched = 0
        for (index in text.indices) {
            while (matched > 0 && !sameChar(text[index], query[matched], ignoreCase)) {
                matched = prefix[matched - 1]
            }
            if (sameChar(text[index], query[matched], ignoreCase)) matched++
            if (matched == query.length) {
                val start = index - query.length + 1
                matches += EditorSearchMatch(start, index + 1)
                // Keep overlapping occurrences.
                matched = prefix[matched - 1]
            }
        }
        return matches
    }

    private fun sameChar(first: Char, second: Char, ignoreCase: Boolean): Boolean =
        if (ignoreCase) first.equals(second, ignoreCase = true) else first == second

    /** Returns the next match index, wrapping to the first result. */
    fun nextIndex(currentIndex: Int, matchCount: Int): Int {
        if (matchCount <= 0) return -1
        return if (currentIndex < 0 || currentIndex >= matchCount - 1) 0 else currentIndex + 1
    }

    /** Returns the previous match index, wrapping to the last result. */
    fun previousIndex(currentIndex: Int, matchCount: Int): Int {
        if (matchCount <= 0) return -1
        return if (currentIndex <= 0 || currentIndex >= matchCount) {
            matchCount - 1
        } else {
            currentIndex - 1
        }
    }

    /** Picks the match containing the cursor, or the first match at/after it. */
    fun indexAtOrAfter(matches: List<EditorSearchMatch>, offset: Int): Int {
        if (matches.isEmpty()) return -1
        val containing = matches.indexOfFirst { offset in it.start until it.end }
        if (containing >= 0) return containing
        val following = matches.indexOfFirst { it.start >= offset }
        return if (following >= 0) following else 0
    }
}
