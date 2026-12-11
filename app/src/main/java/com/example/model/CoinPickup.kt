package com.example.model

data class CoinPickup(
    val id: Long,
    val x: Float,
    val y: Float,
    val radius: Float = 0.025f,
    val speed: Float,
    val pulsePhase: Float = 0f,
    val collected: Boolean = false
)
