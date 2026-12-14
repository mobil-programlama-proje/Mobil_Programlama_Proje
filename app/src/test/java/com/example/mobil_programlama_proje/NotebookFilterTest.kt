package com.example.mobil_programlama_proje

import com.example.mobil_programlama_proje.algorithm.NotebookFilter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotebookFilterTest {

    @Test
    fun emptyQuery_matchesEverything() {
        assertTrue(NotebookFilter.matchesQuery("dome", "kubbe", ""))
        assertTrue(NotebookFilter.matchesQuery("dome", "kubbe", "   "))
    }

    @Test
    fun query_matchesEnglishOrTurkish_ignoringCase() {
        assertTrue(NotebookFilter.matchesQuery("dome", "kubbe", "DOM"))
        assertTrue(NotebookFilter.matchesQuery("dome", "kubbe", "kub"))
    }

    @Test
    fun query_handlesTurkishDottedAndDotlessI() {
        assertTrue(NotebookFilter.matchesQuery("Istanbul", "İstanbul", "istanbul"))
        assertTrue(NotebookFilter.matchesQuery("warm", "ılık", "ILIK"))
        assertTrue(NotebookFilter.matchesQuery("INSCRIPTION", "kitabe", "inscription"))
    }

    @Test
    fun query_withoutMatch_isRejected() {
        assertFalse(NotebookFilter.matchesQuery("dome", "kubbe", "tile"))
    }

    @Test
    fun placeFilter_all_acceptsEveryEntry() {
        assertTrue(NotebookFilter.matchesPlace(entryPlaceId = 5, selectedPlaceId = null))
        assertTrue(NotebookFilter.matchesPlace(entryPlaceId = null, selectedPlaceId = null))
    }

    @Test
    fun placeFilter_selected_acceptsOnlyThatPlace() {
        assertTrue(NotebookFilter.matchesPlace(entryPlaceId = 5, selectedPlaceId = 5))
        assertFalse(NotebookFilter.matchesPlace(entryPlaceId = 7, selectedPlaceId = 5))
        assertFalse(NotebookFilter.matchesPlace(entryPlaceId = null, selectedPlaceId = 5))
    }
}