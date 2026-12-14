package com.streaknotfound.app.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Shared indexed 30-color palette for all pixel mascots and 16x16 item icons.
 */
object SpritePalette {
    val InkBlack = Color(0xFF141418)
    val PantsDark = Color(0xFF18181D)
    val HoodieSleeve = Color(0xFF282A30)
    val HoodieBody = Color(0xFF2E3036)
    val HairDark = Color(0xFF3B312B)
    val HairMid = Color(0xFF4A3D35)
    val SkinPeach = Color(0xFFE6C3A5)
    val StoneLight = Color(0xFFC6C6C6)
    val StoneMid = Color(0xFF8B8B8B)
    val StoneDark = Color(0xFF555555)

    val PurpleCore = Color(0xFF7B2FBE)
    val PurpleBright = Color(0xFF8B1FE0)
    val PurpleDeep = Color(0xFF6712AA)
    val PurpleGlow = Color(0xFFB76EFC)
    val MagentaGem = Color(0xFFFF00FF)

    val GoldCrown = Color(0xFFD4AF37)
    val GoldHighlight = Color(0xFFFFF3B0)
    val GoldShadow = Color(0xFFB86B14)

    val GrassBright = Color(0xFF5D9B3B)
    val GrassDark = Color(0xFF3D6E23)
    val XpLime = Color(0xFF80FF20)
    val WhitePure = Color(0xFFFFFFFF)

    val IronHead = Color(0xFF8B93A6)
    val IronHighlight = Color(0xFFCBD5E1)
    val IronDark = Color(0xFF555B6E)
    val SlateLimb = Color(0xFF3A3F4B)
    val SlateLegs = Color(0xFF2E3A59)

    val DirtWood = Color(0xFF593D29)
    val DiamondCyan = Color(0xFF38BDF8)
    val RedstoneBright = Color(0xFFFF443A)
}

@Immutable
data class PixelRect(
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int,
    val color: Color
)

@Immutable
data class PixelSprite(
    val width: Int,
    val height: Int,
    val rects: List<PixelRect>
)
