package com.example.model

import androidx.compose.ui.graphics.Color

enum class SkinShapeStyle {
    ORB,
    HALO_RING,
    CYBER_PRISM,
    STAR_CORE,
    ORBIT_SAT,
    VOID_VORTEX,
    GLITCH_CUBE,
    VOLT_SPIKE,
    SOLAR_CORONA,
    HOLO_LOTUS,
    QUANTUM_HEX,
    OMEGA_CROWN
}

enum class TrailStyle {
    SMOOTH_BEAM,
    SPARK_DUST,
    PIXEL_ECHO,
    RING_PULSE,
    PRISM_SHARD
}

data class NeonSkin(
    val id: String,
    val name: String,
    val tagline: String,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val coreColor: Color,
    val shapeStyle: SkinShapeStyle,
    val trailStyle: TrailStyle
)
