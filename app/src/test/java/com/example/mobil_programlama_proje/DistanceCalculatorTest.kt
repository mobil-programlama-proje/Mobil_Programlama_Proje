package com.example.mobil_programlama_proje

import com.example.mobil_programlama_proje.algorithm.DistanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceCalculatorTest {

    @Test
    fun samePoint_isZero() {
        assertEquals(0, DistanceCalculator.distanceMeters(39.9058, 41.2726, 39.9058, 41.2726))
    }

    @Test
    fun oneDegreeLatitude_isAbout111Km() {
        val d = DistanceCalculator.distanceMeters(39.0, 41.0, 40.0, 41.0)
        assertEquals(111_195.0, d.toDouble(), 100.0)
    }
}