package com.example.mobil_programlama_proje

import com.example.mobil_programlama_proje.algorithm.ReviewDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewDateTest {

    @Test
    fun tomorrow_from_epoch_zero_is_exactly_one_day() {
        assertEquals(86_400_000L, ReviewDate.tomorrow(0L))
    }

    @Test
    fun tomorrow_adds_exactly_24_hours_to_any_time() {
        val now = 1_797_000_000_000L
        val expected = now + 24 * 60 * 60 * 1000L
        assertEquals(expected, ReviewDate.tomorrow(now))
    }

    @Test
    fun tomorrow_is_always_after_now() {
        val now = System.currentTimeMillis()
        assertTrue(ReviewDate.tomorrow(now) > now)
    }
}