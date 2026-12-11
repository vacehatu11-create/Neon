package com.example.model

enum class ObstaclePattern {
    BAR_GAP,
    DUAL_GATE,
    MOVING_SENTINEL,
    ZIG_ZAG,
    LASER_SHARD,
    SPLIT_VOLLEY
}

data class Obstacle(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val speed: Float,
    val horizontalVelocity: Float = 0f,
    val pattern: ObstaclePattern = ObstaclePattern.BAR_GAP,
    val accentPhase: Float = 0f,
    val passed: Boolean = false,
    val grazed: Boolean = false
)
