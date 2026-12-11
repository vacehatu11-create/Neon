package com.example.managers

import com.example.model.DailyChallengeInfo
import com.example.model.DailyMission
import com.example.model.MissionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object MissionManager {

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(nowMillis))
    }

    fun buildDailyChallenge(
        dayKey: String,
        bestScoreToday: Int,
        completed: Boolean
    ): DailyChallengeInfo {
        val hash = abs(dayKey.hashCode().toLong())
        val seed = 100_000L + (hash % 899_999L)
        val targetScore = 35 + ((hash % 4).toInt() * 10)
        return DailyChallengeInfo(
            dayKey = dayKey,
            seed = seed,
            targetScore = targetScore,
            bestScoreToday = bestScoreToday,
            completed = completed || bestScoreToday >= targetScore,
            bonusCoins = 120
        )
    }

    fun createMissionsForDay(
        dayKey: String,
        progressMap: Map<String, Int>,
        claimedSet: Set<String>
    ): List<DailyMission> {
        val variant = abs(dayKey.hashCode()) % 3
        val templates = when (variant) {
            0 -> listOf(
                Triple("m_dodge", "Laser Weaver", 25) to (MissionType.DODGE_OBSTACLES to 35),
                Triple("m_coins", "Volt Harvester", 12) to (MissionType.COLLECT_COINS to 45),
                Triple("m_graze", "Close Call", 5) to (MissionType.NEAR_MISSES to 55)
            )
            1 -> listOf(
                Triple("m_score", "Cyber Sprinter", 45) to (MissionType.SCORE_IN_RUN to 50),
                Triple("m_runs", "Grid Endurance", 3) to (MissionType.PLAY_RUNS to 30),
                Triple("m_dodge", "Beam Evader", 35) to (MissionType.DODGE_OBSTACLES to 45)
            )
            else -> listOf(
                Triple("m_graze", "Edge Walker", 7) to (MissionType.NEAR_MISSES to 60),
                Triple("m_coins", "Credit Hunter", 15) to (MissionType.COLLECT_COINS to 50),
                Triple("m_score", "Neon Legend", 60) to (MissionType.SCORE_IN_RUN to 65)
            )
        }

        return templates.map { (meta, spec) ->
            val (id, title, target) = meta
            val (type, reward) = spec
            val desc = when (type) {
                MissionType.DODGE_OBSTACLES -> "Dodge $target laser barriers today"
                MissionType.COLLECT_COINS -> "Collect $target cyber coins in runs"
                MissionType.SCORE_IN_RUN -> "Reach score $target in a single run"
                MissionType.NEAR_MISSES -> "Trigger $target near-miss grazes"
                MissionType.PLAY_RUNS -> "Complete $target arcade runs today"
            }
            DailyMission(
                id = id,
                title = title,
                description = desc,
                type = type,
                target = target,
                progress = (progressMap[id] ?: 0).coerceAtMost(target),
                rewardCoins = reward,
                claimed = id in claimedSet
            )
        }
    }
}
