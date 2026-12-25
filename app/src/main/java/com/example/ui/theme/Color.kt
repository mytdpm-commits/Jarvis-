package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian / Deep Navy Canvas
val ObsidianBlack = Color(0xFF03050D)
val DeepSpaceNavy = Color(0xFF070E22)
val MidnightPanel = Color(0xFF0C152B)
val GlassSurface = Color(0xCC0E1830)
val GlassSurfaceElevated = Color(0xE0132140)
val GlassBorder = Color(0x3300E5FF)
val GlassBorderSubtle = Color(0x1FFFFFFF)

// Neon Holographic Accents
val ElectricCyan = Color(0xFF00E5FF)
val ArcBlue = Color(0xFF2979FF)
val DeepArcBlue = Color(0xFF0B3D91)
val PlasmaPurple = Color(0xFFA855F7)
val DeepViolet = Color(0xFF5B21B6)
val NeonPink = Color(0xFFFF2E93)
val SolarGold = Color(0xFFFFD166)
val AmberGlow = Color(0xFFFF9F1C)

// Semantic Status
val OnlineEmerald = Color(0xFF00F5A0)
val AlertCoral = Color(0xFFFF4D6D)
val WarningAmber = Color(0xFFFFB703)

// Text Hierarchy
val TextPrimary = Color(0xFFF1F5FF)
val TextSecondary = Color(0xFF9FB2D9)
val TextTertiary = Color(0xFF6B7FA8)

enum class AccentPreset(
    val displayName: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color
) {
    ARC_CYAN("Arc Cyan", ElectricCyan, ArcBlue, PlasmaPurple),
    PLASMA_VIOLET("Plasma Violet", PlasmaPurple, ElectricCyan, NeonPink),
    SOLAR_GOLD("Solar Gold", SolarGold, ArcBlue, ElectricCyan),
    CYBER_ROSE("Cyber Rose", NeonPink, PlasmaPurple, ElectricCyan)
}
