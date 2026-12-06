package com.jarforge.ide.feature.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorSearchTest {
    @Test fun findsSingleMatch() {
        assertEquals(listOf(EditorSearchMatch(2, 5)), EditorSearch.findAll("xxcatyy", "cat"))
    }

    @Test fun findsMultipleMatches() {
        assertEquals(
            listOf(EditorSearchMatch(0, 2), EditorSearchMatch(4, 6), EditorSearchMatch(8, 10)),
            EditorSearch.findAll("ab--ab--ab", "ab")
        )
    }

    @Test fun returnsNoMatches() {
        assertTrue(EditorSearch.findAll("hello", "world").isEmpty())
    }

    @Test fun emptyQueryReturnsNoMatches() {
        assertTrue(EditorSearch.findAll("hello", "").isEmpty())
    }

    @Test fun findsAtBeginningAndEnd() {
        assertEquals(
            listOf(EditorSearchMatch(0, 2), EditorSearchMatch(4, 6)),
            EditorSearch.findAll("ab--ab", "ab")
        )
    }

    @Test fun findsOverlappingOccurrences() {
        assertEquals(
            listOf(EditorSearchMatch(0, 2), EditorSearchMatch(1, 3)),
            EditorSearch.findAll("aaa", "aa")
        )
    }

    @Test fun ignoresCaseByDefault() {
        assertEquals(
            listOf(EditorSearchMatch(0, 3), EditorSearchMatch(4, 7)),
            EditorSearch.findAll("Cat cAT", "cat")
        )
    }

    @Test fun supportsUnicodeUtf16Offsets() {
        assertEquals(
            listOf(EditorSearchMatch(2, 4)),
            EditorSearch.findAll("😀Ж😀", "Ж")
        )
        assertEquals(
            listOf(EditorSearchMatch(0, 2)),
            EditorSearch.findAll("😀x", "😀")
        )
    }

    @Test fun supportsLfAndCrLf() {
        assertEquals(
            listOf(EditorSearchMatch(2, 5), EditorSearchMatch(9, 12)),
            EditorSearch.findAll("a\nbbb\nc\r\nbbb", "bbb")
        )
    }

    @Test fun navigationMovesForwardAndWraps() {
        assertEquals(1, EditorSearch.nextIndex(0, 3))
        assertEquals(2, EditorSearch.nextIndex(1, 3))
        assertEquals(0, EditorSearch.nextIndex(2, 3))
        assertEquals(0, EditorSearch.nextIndex(-1, 3))
    }

    @Test fun navigationMovesBackwardAndWraps() {
        assertEquals(2, EditorSearch.previousIndex(0, 3))
        assertEquals(1, EditorSearch.previousIndex(2, 3))
        assertEquals(0, EditorSearch.previousIndex(1, 3))
    }

    @Test fun emptyNavigationIsSafe() {
        assertEquals(-1, EditorSearch.nextIndex(0, 0))
        assertEquals(-1, EditorSearch.previousIndex(0, 0))
    }

    @Test fun updatedDocumentProducesFreshRanges() {
        val before = EditorSearch.findAll("one two one", "one")
        val after = EditorSearch.findAll("one xx two one", "one")
        assertEquals(listOf(EditorSearchMatch(0, 3), EditorSearchMatch(8, 11)), before)
        assertEquals(listOf(EditorSearchMatch(0, 3), EditorSearchMatch(12, 15)), after)
    }

    @Test fun handlesAdversarialRepeatedPrefixes() {
        val text = "a".repeat(200_000)
        val query = "a".repeat(2_000) + "b"
        assertTrue(EditorSearch.findAll(text, query).isEmpty())
    }

    @Test fun handlesLargeText() {
        val text = "x".repeat(500_000) + "needle" + "x".repeat(500_000)
        assertEquals(
            listOf(EditorSearchMatch(500_000, 500_006)),
            EditorSearch.findAll(text, "needle")
        )
    }

    @Test fun rangesAreHalfOpenAndWithinText() {
        val text = "a😀b😀"
        val matches = EditorSearch.findAll(text, "😀")
        assertEquals(listOf(EditorSearchMatch(1, 3), EditorSearchMatch(4, 6)), matches)
        assertTrue(matches.all { it.start >= 0 && it.end <= text.length && it.start < it.end })
    }
}
