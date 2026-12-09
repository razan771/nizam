package com.nizam.app.domain.engine

enum class AspectScoreBand(val colorHex: Long) {
    LOW(0xFFB3261E),
    NEEDS_CARE(0xFFA34B00),
    IMPROVING(0xFF806000),
    BALANCED(0xFF257343)
}

object AspectScorePalette {
    fun band(score: Int): AspectScoreBand = when (score.coerceIn(1, 10)) {
        in 1..3 -> AspectScoreBand.LOW
        in 4..5 -> AspectScoreBand.NEEDS_CARE
        in 6..7 -> AspectScoreBand.IMPROVING
        else -> AspectScoreBand.BALANCED
    }
}
