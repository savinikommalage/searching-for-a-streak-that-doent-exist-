package com.streaknotfound.app.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Classic Minecraft raised 3D stone bevel panel with hard zero-blur pixel drop shadow.
 */
fun Modifier.mcPanel(
    backgroundColor: Color = StreakPalette.SurfaceStone,
    borderColor: Color = StreakPalette.Outline,
    lightBevel: Color = StreakPalette.BevelLight,
    darkBevel: Color = StreakPalette.BevelDark,
    bevelWidth: Dp = 3.dp,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp
): Modifier = this.drawBehind {
    val b = borderWidth.toPx()
    val bv = bevelWidth.toPx()
    val sh = shadowOffset.toPx()
    val w = size.width
    val h = size.height

    // Hard zero-blur drop shadow
    if (sh > 0f) {
        drawRect(
            color = StreakPalette.ShadowHard,
            topLeft = Offset(sh, sh),
            size = Size(w, h)
        )
    }
    // Outer outline
    drawRect(color = borderColor, topLeft = Offset.Zero, size = Size(w, h))
    // Fill inside outline
    drawRect(
        color = backgroundColor,
        topLeft = Offset(b, b),
        size = Size((w - 2 * b).coerceAtLeast(0f), (h - 2 * b).coerceAtLeast(0f))
    )
    // Inner top & left light bevel
    drawRect(color = lightBevel, topLeft = Offset(b, b), size = Size((w - 2 * b).coerceAtLeast(0f), bv))
    drawRect(color = lightBevel, topLeft = Offset(b, b), size = Size(bv, (h - 2 * b).coerceAtLeast(0f)))
    // Inner bottom & right dark bevel
    drawRect(
        color = darkBevel,
        topLeft = Offset(b, (h - b - bv).coerceAtLeast(0f)),
        size = Size((w - 2 * b).coerceAtLeast(0f), bv)
    )
    drawRect(
        color = darkBevel,
        topLeft = Offset((w - b - bv).coerceAtLeast(0f), b),
        size = Size(bv, (h - 2 * b).coerceAtLeast(0f))
    )
}

/**
 * Gold bevel frame used on completed 100% Documents and All-Done highlights.
 */
fun Modifier.mcGoldFrame(
    backgroundColor: Color = StreakPalette.SurfaceStone
): Modifier = this.mcPanel(
    backgroundColor = backgroundColor,
    borderColor = StreakPalette.GoldDark,
    lightBevel = StreakPalette.GoldLight,
    darkBevel = StreakPalette.GoldDark,
    bevelWidth = 3.dp,
    borderWidth = 2.dp,
    shadowOffset = 4.dp
)

/**
 * Recessed Minecraft inventory slot (dark top/left, bright bottom/right).
 */
fun Modifier.mcSlotInset(
    backgroundColor: Color = StreakPalette.SurfaceSlot,
    borderColor: Color = StreakPalette.Outline,
    bevelWidth: Dp = 2.dp,
    borderWidth: Dp = 2.dp
): Modifier = this.drawBehind {
    val b = borderWidth.toPx()
    val bv = bevelWidth.toPx()
    val w = size.width
    val h = size.height

    drawRect(color = borderColor, topLeft = Offset.Zero, size = Size(w, h))
    drawRect(
        color = backgroundColor,
        topLeft = Offset(b, b),
        size = Size((w - 2 * b).coerceAtLeast(0f), (h - 2 * b).coerceAtLeast(0f))
    )
    // Dark top/left
    drawRect(color = StreakPalette.Outline, topLeft = Offset(b, b), size = Size((w - 2 * b).coerceAtLeast(0f), bv))
    drawRect(color = StreakPalette.Outline, topLeft = Offset(b, b), size = Size(bv, (h - 2 * b).coerceAtLeast(0f)))
    // Light bottom/right
    drawRect(
        color = StreakPalette.BevelLight,
        topLeft = Offset(b, (h - b - bv).coerceAtLeast(0f)),
        size = Size((w - 2 * b).coerceAtLeast(0f), bv)
    )
    drawRect(
        color = StreakPalette.BevelLight,
        topLeft = Offset((w - b - bv).coerceAtLeast(0f), b),
        size = Size(bv, (h - 2 * b).coerceAtLeast(0f))
    )
}

/**
 * Recessed dark input field with optional purple focus outline.
 */
fun Modifier.mcInputInset(
    backgroundColor: Color = StreakPalette.SurfaceDark,
    focused: Boolean = false
): Modifier = this.drawBehind {
    val b = 2.dp.toPx()
    val bvTop = 3.dp.toPx()
    val bvBot = 2.dp.toPx()
    val w = size.width
    val h = size.height

    drawRect(
        color = if (focused) StreakPalette.Primary else StreakPalette.Outline,
        topLeft = Offset.Zero,
        size = Size(w, h)
    )
    drawRect(
        color = backgroundColor,
        topLeft = Offset(b, b),
        size = Size((w - 2 * b).coerceAtLeast(0f), (h - 2 * b).coerceAtLeast(0f))
    )
    drawRect(color = Color(0xFF141418), topLeft = Offset(b, b), size = Size((w - 2 * b).coerceAtLeast(0f), bvTop))
    drawRect(color = Color(0xFF141418), topLeft = Offset(b, b), size = Size(bvTop, (h - 2 * b).coerceAtLeast(0f)))
    drawRect(
        color = StreakPalette.BevelDark,
        topLeft = Offset(b, (h - b - bvBot).coerceAtLeast(0f)),
        size = Size((w - 2 * b).coerceAtLeast(0f), bvBot)
    )
    drawRect(
        color = StreakPalette.BevelDark,
        topLeft = Offset((w - b - bvBot).coerceAtLeast(0f), b),
        size = Size(bvBot, (h - 2 * b).coerceAtLeast(0f))
    )
}

/**
 * Advancement toast bevel box.
 */
fun Modifier.mcToastFrame(
    backgroundColor: Color = StreakPalette.SurfaceDark,
    borderColor: Color = StreakPalette.Primary
): Modifier = this.mcPanel(
    backgroundColor = backgroundColor,
    borderColor = borderColor,
    lightBevel = StreakPalette.BevelDark,
    darkBevel = Color(0xFF141418),
    bevelWidth = 2.dp,
    borderWidth = 2.dp,
    shadowOffset = 4.dp
)
