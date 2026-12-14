package com.streaknotfound.app.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object StreakPalette {
    val Primary = Color(0xFF7B2FBE)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryGlow = Color(0xFFB76EFC)
    val PrimaryDeep = Color(0xFF4A007F)

    val Secondary = Color(0xFF3D6E23)
    val OnSecondary = Color(0xFFFFFFFF)
    val Grass = Color(0xFF5D9B3B)
    val Xp = Color(0xFF80FF20)
    val Dirt = Color(0xFF593D29)
    val DirtCrack = Color(0xFF3B281B)
    val OnDirt = Color(0xFFF5ECE6)

    val Redstone = Color(0xFFFF443A)
    val Error = Color(0xFFBA1A1A)
    val OnError = Color(0xFFFFFFFF)

    val GoldLight = Color(0xFFFFF3B0)
    val GoldBase = Color(0xFFD4AF37)
    val GoldDark = Color(0xFFB8860B)

    val Surface = Color(0xFF1B1B1F)
    val OnSurface = Color(0xFFF2F2F5)
    val SurfaceDark = Color(0xFF26262C)
    val OnSurfaceDark = Color(0xFFEAEAEF)

    val SurfaceLight = Color(0xFFE6E6E0)
    val OnSurfaceLight = Color(0xFF1B1B1F)
    val SurfacePaper = Color(0xFFF4F4EE)
    val OnSurfacePaper = Color(0xFF1B1B1F)

    val SurfaceStone = Color(0xFFC6C6C6)
    val OnSurfaceStone = Color(0xFF1B1B1F)
    val SurfaceSlot = Color(0xFF8B8B8B)
    val OnSurfaceSlot = Color(0xFF141418)

    val BevelLight = Color(0xFFFFFFFF)
    val BevelDark = Color(0xFF555555)
    val Outline = Color(0xFF373737)
    val OutlineMuted = Color(0xFF8E8E99)
    val ShadowHard = Color(0xFF000000)

    val Bubble = Color(0xFFFFFFFF)
    val OnBubble = Color(0xFF5A5A60)

    val SourceColors = listOf(
        Primary,
        Secondary,
        Color(0xFF2563EB),
        Color(0xFFD97706),
        Color(0xFF0D9488),
        Color(0xFFDB2777)
    )

    fun sourceColor(index: Int): Color =
        SourceColors[Math.floorMod(index, SourceColors.size)]
}

@Immutable
data class StreakColors(
    val isDark: Boolean,
    val background: Color,
    val onBackground: Color,
    val card: Color,
    val onCard: Color,
    val stonePanel: Color,
    val onStonePanel: Color,
    val slot: Color,
    val onSlot: Color,
    val primary: Color = StreakPalette.Primary,
    val onPrimary: Color = StreakPalette.OnPrimary,
    val primaryGlow: Color = StreakPalette.PrimaryGlow,
    val primaryDeep: Color = StreakPalette.PrimaryDeep,
    val secondary: Color = StreakPalette.Secondary,
    val grass: Color = StreakPalette.Grass,
    val xp: Color = StreakPalette.Xp,
    val dirt: Color = StreakPalette.Dirt,
    val dirtCrack: Color = StreakPalette.DirtCrack,
    val redstone: Color = StreakPalette.Redstone,
    val error: Color = StreakPalette.Error,
    val onError: Color = StreakPalette.OnError,
    val outline: Color = StreakPalette.Outline,
    val outlineMuted: Color = StreakPalette.OutlineMuted,
    val bubble: Color = StreakPalette.Bubble,
    val onBubble: Color = StreakPalette.OnBubble
)

val DarkStreakColors = StreakColors(
    isDark = true,
    background = StreakPalette.Surface,
    onBackground = StreakPalette.OnSurface,
    card = StreakPalette.SurfaceDark,
    onCard = StreakPalette.OnSurfaceDark,
    stonePanel = StreakPalette.SurfaceStone,
    onStonePanel = StreakPalette.OnSurfaceStone,
    slot = StreakPalette.SurfaceSlot,
    onSlot = StreakPalette.OnSurfaceSlot
)

val LightStreakColors = StreakColors(
    isDark = false,
    background = StreakPalette.SurfaceLight,
    onBackground = StreakPalette.OnSurfaceLight,
    card = StreakPalette.SurfacePaper,
    onCard = StreakPalette.OnSurfacePaper,
    stonePanel = StreakPalette.SurfaceStone,
    onStonePanel = StreakPalette.OnSurfaceStone,
    slot = StreakPalette.SurfaceSlot,
    onSlot = StreakPalette.OnSurfaceSlot
)

val LocalStreakColors = staticCompositionLocalOf { DarkStreakColors }

object StreakSpacing {
    val s1: Dp = 4.dp
    val s2: Dp = 8.dp
    val s3: Dp = 12.dp
    val s4: Dp = 16.dp
    val s5: Dp = 20.dp
    val s6: Dp = 24.dp
    val s8: Dp = 32.dp
}

object StreakMotion {
    const val SLOT_PRESS_MS = 80
    const val TOAST_SLIDE_MS = 240
}
