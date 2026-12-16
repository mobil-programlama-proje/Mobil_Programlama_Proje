package com.example.mobil_programlama_proje.algorithm

/** Bir kelimenin söylenip söylenmediği (ekranda ✓ / ✗). */
data class WordResult(val word: String, val matched: Boolean)

/** Bir tahminin puanı ve kelime kelime sonucu. */
data class ScoreResult(
    val score: Int,
    val words: List<WordResult>,
    val spoken: String
)

/**
 * Telaffuz puanı: hedef cümle ile söylenen cümlenin en uzun ortak alt dizisine (LCS) bakar.
 * Android'e bağlı değildir, birim testi yazılabilir.
 */
object PronunciationScorer {

    private val contractions = mapOf(
        "i'm" to "i am",
        "don't" to "do not",
        "can't" to "cannot",
        "it's" to "it is"
    )

    /** Küçük harfe çevirir, kısaltmaları açar, noktalamayı siler, kelimelere böler. */
    fun normalize(text: String): List<String> {
        var result = text.lowercase().replace('’', '\'')
        contractions.forEach { (short, long) -> result = result.replace(short, long) }
        result = result.replace(Regex("[^a-z0-9\\s]"), " ")
        return result.split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    /** İki kelime dizisinin en uzun ortak alt dizisinin uzunluğu. */
    fun lcsLength(a: List<String>, b: List<String>): Int {
        val table = Array(a.size + 1) { IntArray(b.size + 1) }
        for (i in 1..a.size) {
            for (j in 1..b.size) {
                table[i][j] = if (a[i - 1] == b[j - 1]) {
                    table[i - 1][j - 1] + 1
                } else {
                    maxOf(table[i - 1][j], table[i][j - 1])
                }
            }
        }
        return table[a.size][b.size]
    }

    /** Hedefin hangi kelimeleri LCS içinde eşleşti (✓) ve hangileri eşleşmedi (✗). */
    private fun matchedFlags(target: List<String>, spoken: List<String>): BooleanArray {
        val table = Array(target.size + 1) { IntArray(spoken.size + 1) }
        for (i in 1..target.size) {
            for (j in 1..spoken.size) {
                table[i][j] = if (target[i - 1] == spoken[j - 1]) {
                    table[i - 1][j - 1] + 1
                } else {
                    maxOf(table[i - 1][j], table[i][j - 1])
                }
            }
        }
        val flags = BooleanArray(target.size)
        var i = target.size
        var j = spoken.size
        while (i > 0 && j > 0) {
            when {
                target[i - 1] == spoken[j - 1] -> { flags[i - 1] = true; i--; j-- }
                table[i - 1][j] >= table[i][j - 1] -> i--
                else -> j--
            }
        }
        return flags
    }

    /** Tek bir tahmini puanlar. */
    fun score(target: String, spoken: String): ScoreResult {
        val targetWords = normalize(target)
        val spokenWords = normalize(spoken)
        if (targetWords.isEmpty()) return ScoreResult(0, emptyList(), spoken)
        val lcs = lcsLength(targetWords, spokenWords)
        val points = Math.round(100.0 * lcs / targetWords.size).toInt()
        val flags = matchedFlags(targetWords, spokenWords)
        return ScoreResult(
            score = points,
            words = targetWords.mapIndexed { index, word -> WordResult(word, flags[index]) },
            spoken = spoken
        )
    }

    /** Birden çok tahmin varsa hepsini puanlar, en yüksek puanlıyı döndürür. */
    fun bestScore(target: String, candidates: List<String>): ScoreResult {
        if (candidates.isEmpty()) return score(target, "")
        return candidates.map { score(target, it) }.maxByOrNull { it.score }!!
    }
}