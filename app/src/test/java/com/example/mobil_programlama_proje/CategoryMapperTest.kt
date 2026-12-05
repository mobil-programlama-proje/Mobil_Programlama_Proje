package com.example.mobil_programlama_proje

import com.example.mobil_programlama_proje.algorithm.CategoryMapper
import com.example.mobil_programlama_proje.data.local.entity.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryMapperTest {

    @Test
    fun historicMosque_isHistoric() {
        val tags = mapOf("historic" to "yes", "amenity" to "place_of_worship")
        assertEquals(Category.HISTORIC, CategoryMapper.map(tags))
    }

    @Test
    fun cafe_isCafe() {
        assertEquals(Category.CAFE, CategoryMapper.map(mapOf("amenity" to "cafe")))
    }

    @Test
    fun museum_isMuseum() {
        assertEquals(Category.MUSEUM, CategoryMapper.map(mapOf("tourism" to "museum")))
    }

    @Test
    fun library_isCampus() {
        assertEquals(Category.CAMPUS, CategoryMapper.map(mapOf("amenity" to "library")))
    }

    @Test
    fun pharmacy_isIgnored() {
        assertNull(CategoryMapper.map(mapOf("amenity" to "pharmacy")))
    }
}