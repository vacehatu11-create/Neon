package com.example.managers

import androidx.compose.ui.graphics.Color
import com.example.model.NeonSkin
import com.example.model.SkinShapeStyle
import com.example.model.TrailStyle

object SkinManager {
    val allSkins: List<NeonSkin> = listOf(
        NeonSkin(
            id = "cyan_pulse",
            name = "Cyan Pulse",
            tagline = "Standard issue cyber-grid core",
            price = 0,
            primaryColor = Color(0xFF00F0FF),
            secondaryColor = Color(0xFF0077FF),
            glowColor = Color(0xFF00F0FF),
            coreColor = Color(0xFFE0FFFF),
            shapeStyle = SkinShapeStyle.ORB,
            trailStyle = TrailStyle.SMOOTH_BEAM
        ),
        NeonSkin(
            id = "plasma_halo",
            name = "Plasma Halo",
            tagline = "Violet reactor surrounded by a high-voltage ring",
            price = 40,
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF00F0FF),
            glowColor = Color(0xFFA855F7),
            coreColor = Color(0xFFF3E8FF),
            shapeStyle = SkinShapeStyle.HALO_RING,
            trailStyle = TrailStyle.RING_PULSE
        ),
        NeonSkin(
            id = "cyber_prism",
            name = "Cyber Prism",
            tagline = "Spinning magenta crystal slicing laser lanes",
            price = 75,
            primaryColor = Color(0xFFFF2A85),
            secondaryColor = Color(0xFFA855F7),
            glowColor = Color(0xFFFF2A85),
            coreColor = Color(0xFFFFE4F2),
            shapeStyle = SkinShapeStyle.CYBER_PRISM,
            trailStyle = TrailStyle.PRISM_SHARD
        ),
        NeonSkin(
            id = "nova_star",
            name = "Nova Star",
            tagline = "Four-point electric supernova shard",
            price = 110,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF818CF8),
            glowColor = Color(0xFF38BDF8),
            coreColor = Color(0xFFFFFFFF),
            shapeStyle = SkinShapeStyle.STAR_CORE,
            trailStyle = TrailStyle.SPARK_DUST
        ),
        NeonSkin(
            id = "dual_orbit",
            name = "Dual Orbit",
            tagline = "Twin binary satellites locked in neon gravity",
            price = 150,
            primaryColor = Color(0xFF10F5A0),
            secondaryColor = Color(0xFF00F0FF),
            glowColor = Color(0xFF10F5A0),
            coreColor = Color(0xFFE2FFF5),
            shapeStyle = SkinShapeStyle.ORBIT_SAT,
            trailStyle = TrailStyle.RING_PULSE
        ),
        NeonSkin(
            id = "void_vortex",
            name = "Void Vortex",
            tagline = "Dark singularity wrapped in ultraviolet flux",
            price = 200,
            primaryColor = Color(0xFF9333EA),
            secondaryColor = Color(0xFFFF2A85),
            glowColor = Color(0xFFA855F7),
            coreColor = Color(0xFF00F0FF),
            shapeStyle = SkinShapeStyle.VOID_VORTEX,
            trailStyle = TrailStyle.SMOOTH_BEAM
        ),
        NeonSkin(
            id = "glitch_cube",
            name = "Glitch Cube",
            tagline = "Chromatic offset data block from Sector 9",
            price = 260,
            primaryColor = Color(0xFF00F0FF),
            secondaryColor = Color(0xFFFF2A85),
            glowColor = Color(0xFF00F0FF),
            coreColor = Color(0xFFFFFFFF),
            shapeStyle = SkinShapeStyle.GLITCH_CUBE,
            trailStyle = TrailStyle.PIXEL_ECHO
        ),
        NeonSkin(
            id = "volt_spike",
            name = "Volt Spike",
            tagline = "Razor-edged arc turbine with spark wake",
            price = 320,
            primaryColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFF00F0FF),
            glowColor = Color(0xFFFDE047),
            coreColor = Color(0xFFFFFEF0),
            shapeStyle = SkinShapeStyle.VOLT_SPIKE,
            trailStyle = TrailStyle.SPARK_DUST
        ),
        NeonSkin(
            id = "solar_corona",
            name = "Solar Corona",
            tagline = "Superheated amber flare burning through void",
            price = 400,
            primaryColor = Color(0xFFFF8C00),
            secondaryColor = Color(0xFFFF2A85),
            glowColor = Color(0xFFFFAE00),
            coreColor = Color(0xFFFFF7D6),
            shapeStyle = SkinShapeStyle.SOLAR_CORONA,
            trailStyle = TrailStyle.SMOOTH_BEAM
        ),
        NeonSkin(
            id = "holo_lotus",
            name = "Holo Lotus",
            tagline = "Six-petal holographic bloom in synthwave pink",
            price = 480,
            primaryColor = Color(0xFFFF4DCA),
            secondaryColor = Color(0xFF00F0FF),
            glowColor = Color(0xFFFF4DCA),
            coreColor = Color(0xFFFFFFFF),
            shapeStyle = SkinShapeStyle.HOLO_LOTUS,
            trailStyle = TrailStyle.PRISM_SHARD
        ),
        NeonSkin(
            id = "quantum_hex",
            name = "Quantum Hex",
            tagline = "Armored hexagonal shield core",
            price = 560,
            primaryColor = Color(0xFF22D3EE),
            secondaryColor = Color(0xFF10F5A0),
            glowColor = Color(0xFF22D3EE),
            coreColor = Color(0xFFE0FFFF),
            shapeStyle = SkinShapeStyle.QUANTUM_HEX,
            trailStyle = TrailStyle.PIXEL_ECHO
        ),
        NeonSkin(
            id = "omega_crown",
            name = "Omega Crown",
            tagline = "Apex tri-orbital legend skin for elite dodgers",
            price = 750,
            primaryColor = Color(0xFFFFD60A),
            secondaryColor = Color(0xFFA855F7),
            glowColor = Color(0xFFFFD60A),
            coreColor = Color(0xFF00F0FF),
            shapeStyle = SkinShapeStyle.OMEGA_CROWN,
            trailStyle = TrailStyle.SPARK_DUST
        )
    )

    fun getSkinById(id: String): NeonSkin {
        return allSkins.firstOrNull { it.id == id } ?: allSkins.first()
    }
}
