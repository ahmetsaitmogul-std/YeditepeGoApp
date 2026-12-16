package com.yeditepe.go.data

import com.yeditepe.go.model.CampusPlant

object PlantMatcher {
    fun findInTagText(ocrText: String): CampusPlant? {
        val allText = clean(ocrText)

        val byLatin = DataSource.plants.sortedByDescending { it.latinName.length }
            .firstOrNull { allText.contains(clean(it.latinName)) }
        if (byLatin != null) return byLatin

        val byTurkish = DataSource.plants.filter { clean(it.turkishName).length >= 5 }
            .sortedByDescending { it.turkishName.length }
            .firstOrNull { allText.contains(clean(it.turkishName)) }
        if (byTurkish != null) return byTurkish

        var best: CampusPlant? = null
        var bestScore = 0.0
        for (plant in DataSource.plants) {
            val score = howWellFound(clean(plant.latinName), allText) + howWellFound(clean(plant.turkishName), allText)
            if (score > bestScore) {
                bestScore = score
                best = plant
            }
        }
        return if (bestScore >= 1.4) best else null
    }

    fun findByScientificName(name: String): CampusPlant? {
        val wanted = name.split(" ").take(2).joinToString("") { clean(it) }
        return DataSource.plants.firstOrNull { clean(it.latinName) == wanted }
    }

    private fun clean(text: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            val c = when (ch) {
                'ı', 'İ', 'i' -> 'I'
                'ş', 'Ş' -> 'S'
                'ğ', 'Ğ' -> 'G'
                'ü', 'Ü' -> 'U'
                'ö', 'Ö' -> 'O'
                'ç', 'Ç' -> 'C'
                else -> ch.uppercaseChar()
            }
            if (c in 'A'..'Z') sb.append(c)
        }
        return sb.toString()
    }

    private fun howWellFound(name: String, text: String): Double {
        if (name.length < 5 || text.isEmpty()) return 0.0

        var prev = IntArray(text.length + 1)
        for (i in 1..name.length) {
            val cur = IntArray(text.length + 1)
            cur[0] = i
            for (j in 1..text.length) {
                val cost = if (name[i - 1] == text[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        val changes = prev.min()
        return (1.0 - changes.toDouble() / name.length).coerceAtLeast(0.0)
    }
}
