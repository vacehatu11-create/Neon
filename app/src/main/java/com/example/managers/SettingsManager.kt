package com.example.managers

import com.example.model.LeaderboardEntry

object SettingsManager {
    val benchmarkRivals: List<LeaderboardEntry> = listOf(
        LeaderboardEntry("rv_1", "VORTEX_99", 180, "omega_crown", isPlayer = false),
        LeaderboardEntry("rv_2", "NYX_BLADE", 135, "holo_lotus", isPlayer = false),
        LeaderboardEntry("rv_3", "KAI_PULSE", 95, "solar_corona", isPlayer = false),
        LeaderboardEntry("rv_4", "ZERO_SYNC", 64, "void_vortex", isPlayer = false),
        LeaderboardEntry("rv_5", "BYTE_FOX", 38, "cyber_prism", isPlayer = false),
        LeaderboardEntry("rv_6", "ECHO_7", 18, "plasma_halo", isPlayer = false)
    )

    fun buildCombinedLeaderboard(
        playerRuns: List<LeaderboardEntry>,
        playerBest: Int,
        callsign: String,
        equippedSkinId: String
    ): List<LeaderboardEntry> {
        val personalTop = if (playerRuns.isNotEmpty()) {
            playerRuns.take(5)
        } else if (playerBest > 0) {
            listOf(
                LeaderboardEntry(
                    id = "player_best",
                    callsign = callsign,
                    score = playerBest,
                    skinId = equippedSkinId,
                    isPlayer = true
                )
            )
        } else {
            emptyList()
        }
        return (personalTop + benchmarkRivals)
            .sortedByDescending { it.score }
    }
}
