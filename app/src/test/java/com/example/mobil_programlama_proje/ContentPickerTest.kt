package com.example.mobil_programlama_proje.algorithm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPickerTest {

    private val pool = (1..20).toList()

    @Test
    fun sameSeed_givesSameResult() {
        assertEquals(ContentPicker.pick(pool, 10, 42L), ContentPicker.pick(pool, 10, 42L))
    }

    @Test
    fun differentDays_giveDifferentSelections() {
        val results = (1L..30L).map { ContentPicker.pick(pool, 10, it) }.toSet()
        assertTrue(results.size > 1)
    }

    @Test
    fun picksRequestedCount_withoutDuplicates() {
        val picked = ContentPicker.pick(pool, 10, 7L)
        assertEquals(10, picked.size)
        assertEquals(10, picked.toSet().size)
    }

    @Test
    fun keepsPoolOrder() {
        val picked = ContentPicker.pick(pool, 10, 7L)
        assertEquals(picked.sorted(), picked)
    }

    @Test
    fun smallPool_returnsAll() {
        val small = listOf(1, 2, 3)
        assertEquals(small, ContentPicker.pick(small, 10, 5L))
    }

    @Test
    fun zeroCount_returnsEmpty() {
        assertEquals(emptyList<Int>(), ContentPicker.pick(pool, 0, 5L))
    }

    @Test
    fun dayNumber_changesAtLocalMidnight() {
        val threeHours = 3 * 60 * 60 * 1000
        val dayMillis = 86_400_000L
        // 20:59 UTC, Türkiye saatiyle (UTC+3) 23:59: hâlâ aynı gün
        val beforeMidnight = ContentPicker.dayNumber(dayMillis * 10 + 20 * 3_600_000L + 59 * 60_000L, threeHours)
        // 21:00 UTC, Türkiye saatiyle 00:00: yeni gün
        val afterMidnight = ContentPicker.dayNumber(dayMillis * 10 + 21 * 3_600_000L, threeHours)
        assertEquals(beforeMidnight + 1, afterMidnight)
    }
}