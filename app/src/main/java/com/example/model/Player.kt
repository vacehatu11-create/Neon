package com.example.model

data class TrailPoint(
    val x: Float,
    val y: Float,
    val alpha: Float,
    val sizeScale: Float = 1f
)

data class Player(
    val x: Float = 0.5f,
    val y: Float = 0.80f,
    val radius: Float = 0.036f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val shieldPulse: Float = 0f,
    val trail: List<TrailPoint> = emptyList()
)
