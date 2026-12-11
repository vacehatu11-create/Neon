package com.example.managers

import kotlin.math.abs

data class ParsedChallenge(
    val seed: Long,
    val targetScore: Int,
    val challengerName: String
)

object ScoreManager {
    fun encodeChallengeCode(seed: Long, score: Int, callsign: String): String {
        val cleanTag = callsign
            .uppercase()
            .filter { it.isLetterOrDigit() || it == '_' }
            .take(8)
            .ifEmpty { "PLAYER" }
        val positiveSeed = abs(seed % 999999L).coerceAtLeast(1000L)
        val checksum = ((positiveSeed + score * 31L) % 97L).toInt()
        return "ND-$positiveSeed-$score-$cleanTag-$checksum"
    }

    fun decodeChallengeCode(raw: String): ParsedChallenge? {
        val trimmed = raw.trim().uppercase()
        val parts = trimmed.split("-")
        if (parts.size != 5 || parts[0] != "ND") return null
        val seed = parts[1].toLongOrNull() ?: return null
        val score = parts[2].toIntOrNull() ?: return null
        val tag = parts[3].ifEmpty { "RIVAL" }
        val checksum = parts[4].toIntOrNull() ?: return null
        val expected = ((seed + score * 31L) % 97L).toInt()
        if (checksum != expected || score < 0) return null
        return ParsedChallenge(seed = seed, targetScore = score, challengerName = tag)
    }
}
