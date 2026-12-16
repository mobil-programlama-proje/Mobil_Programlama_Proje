package com.example.mobil_programlama_proje

import com.example.mobil_programlama_proje.algorithm.LeitnerScheduler
import com.example.mobil_programlama_proje.algorithm.ReviewDate
import org.junit.Assert.assertEquals
import org.junit.Test

class LeitnerSchedulerTest {

    @Test
    fun known_movesUpOneBox() {
        assertEquals(2, LeitnerScheduler.nextBox(currentBox = 1, known = true))
        assertEquals(4, LeitnerScheduler.nextBox(currentBox = 3, known = true))
    }

    @Test
    fun known_staysInLastBox() {
        assertEquals(5, LeitnerScheduler.nextBox(currentBox = 5, known = true))
    }

    @Test
    fun unknown_returnsToFirstBox() {
        assertEquals(1, LeitnerScheduler.nextBox(currentBox = 4, known = false))
        assertEquals(1, LeitnerScheduler.nextBox(currentBox = 1, known = false))
    }

    @Test
    fun intervals_doubleWithEachBox() {
        assertEquals(1, LeitnerScheduler.intervalDays(1))
        assertEquals(2, LeitnerScheduler.intervalDays(2))
        assertEquals(4, LeitnerScheduler.intervalDays(3))
        assertEquals(8, LeitnerScheduler.intervalDays(4))
        assertEquals(16, LeitnerScheduler.intervalDays(5))
    }

    @Test
    fun intervals_outOfRangeBoxes_areClamped() {
        assertEquals(1, LeitnerScheduler.intervalDays(0))
        assertEquals(16, LeitnerScheduler.intervalDays(9))
    }

    @Test
    fun nextReviewAt_addsIntervalToNow() {
        val now = 1_000L
        assertEquals(now + 4 * ReviewDate.ONE_DAY_MS, LeitnerScheduler.nextReviewAt(now, box = 3))
    }

    @Test
    fun designExample_box3Known_goesToBox4In8Days() {
        val newBox = LeitnerScheduler.nextBox(currentBox = 3, known = true)
        assertEquals(4, newBox)
        assertEquals(8, LeitnerScheduler.intervalDays(newBox))
    }
}