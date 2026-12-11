package com.example.managers

import com.example.model.Achievement

data class AchievementStats(
    val bestScore: Int,
    val totalDodged: Int,
    val totalNearMisses: Int,
    val totalRuns: Int,
    val unlockedSkinsCount: Int
)

object AchievementManager {
    fun buildAchievements(
        stats: AchievementStats,
        claimedIds: Set<String>
    ): List<Achievement> {
        val specs = listOf(
            Triple("ach_first_run", "Grid Initiate", "Complete your first Neon Dodge run") to Triple(1, stats.totalRuns, 25),
            Triple("ach_score_50", "Neon Surge", "Score 50+ points in a single run") to Triple(50, stats.bestScore, 60),
            Triple("ach_score_120", "Cyber Phantom", "Score 120+ points in a single run") to Triple(120, stats.bestScore, 140),
            Triple("ach_dodge_100", "Laser Dancer", "Dodge 100 total laser obstacles") to Triple(100, stats.totalDodged, 75),
            Triple("ach_dodge_500", "Matrix Master", "Dodge 500 total laser obstacles") to Triple(500, stats.totalDodged, 200),
            Triple("ach_graze_25", "Adrenaline Junkie", "Perform 25 total near-miss grazes") to Triple(25, stats.totalNearMisses, 90),
            Triple("ach_skins_4", "Neon Stylist", "Unlock 4 unique neon orb skins") to Triple(4, stats.unlockedSkinsCount, 100),
            Triple("ach_skins_10", "Prism Collector", "Unlock 10 unique neon orb skins") to Triple(10, stats.unlockedSkinsCount, 250)
        )
        return specs.map { (meta, metrics) ->
            val (id, title, desc) = meta
            val (target, current, reward) = metrics
            Achievement(
                id = id,
                title = title,
                description = desc,
                target = target,
                progress = current.coerceAtMost(target),
                rewardCoins = reward,
                unlocked = current >= target,
                claimed = id in claimedIds
            )
        }
    }
}
