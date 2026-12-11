package com.example.model

enum class GameMode {
    ARCADE,
    DAILY_CHALLENGE,
    FRIEND_CHALLENGE
}

enum class MissionType {
    DODGE_OBSTACLES,
    COLLECT_COINS,
    SCORE_IN_RUN,
    NEAR_MISSES,
    PLAY_RUNS
}

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val type: MissionType,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
    val claimed: Boolean
) {
    val isCompleted: Boolean get() = progress >= target
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
    val unlocked: Boolean,
    val claimed: Boolean
)

data class LeaderboardEntry(
    val id: String,
    val callsign: String,
    val score: Int,
    val skinId: String,
    val isPlayer: Boolean,
    val isDailyChallenge: Boolean = false,
    val timestampMillis: Long = 0L
)

data class DailyChallengeInfo(
    val dayKey: String,
    val seed: Long,
    val targetScore: Int,
    val bestScoreToday: Int,
    val completed: Boolean,
    val bonusCoins: Int = 120
)

data class RunSummary(
    val score: Int,
    val previousBest: Int,
    val isNewRecord: Boolean,
    val coinsEarned: Int,
    val obstaclesDodged: Int,
    val nearMisses: Int,
    val maxSpeedMultiplier: Float,
    val mode: GameMode,
    val runSeed: Long,
    val challengeCode: String,
    val friendTargetScore: Int? = null
)

data class GameSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val sensitivity: Float = 1.15f,
    val playerCallsign: String = "CYBER_01"
)
