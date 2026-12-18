package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.remote.ContentEntry

/** Günlük ders için gereken en az kelime ve cümle sayısı, ve bunun kontrolü. */
object ContentRules {
    const val WORDS_PER_DAY = 10
    const val PHRASES_PER_DAY = 5

    /** Her kategoride günlük ders için yeterli kelime ve cümle var mı? */
    fun isComplete(items: List<ContentEntry>): Boolean =
        Category.entries.all { category ->
            val inCategory = items.filter { it.category == category }
            inCategory.count { it.type == ContentType.WORD } >= WORDS_PER_DAY &&
                    inCategory.count { it.type == ContentType.PHRASE } >= PHRASES_PER_DAY
        }
}