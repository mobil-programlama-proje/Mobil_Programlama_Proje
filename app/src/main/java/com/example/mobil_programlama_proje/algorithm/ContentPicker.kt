package com.example.mobil_programlama_proje.algorithm

import java.util.Random

/** Havuzdan günün içeriğini seçer. Aynı gün aynı seçim çıkar, ertesi gün değişir. */
object ContentPicker {

    private const val DAY_MILLIS = 86_400_000L

    /** Yerel saate göre gün numarası. Gece yarısı değişir. */
    fun dayNumber(nowMillis: Long, utcOffsetMillis: Int): Long =
        Math.floorDiv(nowMillis + utcOffsetMillis, DAY_MILLIS)

    /**
     * Havuzdan count tane öğe seçer. Aynı seed her zaman aynı sonucu verir.
     * Seçilenler havuzdaki sırasıyla döner. Havuz count'tan küçükse hepsi döner.
     */
    fun <T> pick(pool: List<T>, count: Int, seed: Long): List<T> {
        if (count <= 0) return emptyList()
        if (count >= pool.size) return pool
        val indices = pool.indices.toMutableList()
        indices.shuffle(Random(seed))
        return indices.take(count).sorted().map { pool[it] }
    }
}