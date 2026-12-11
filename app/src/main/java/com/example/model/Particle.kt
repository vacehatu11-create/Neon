package com.example.model

import androidx.compose.ui.graphics.Color

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val alpha: Float = 1f,
    val life: Float = 1f,
    val maxLife: Float = 1f
)

data class FloatingText(
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float = 0.85f,
    val maxLife: Float = 0.85f
)
