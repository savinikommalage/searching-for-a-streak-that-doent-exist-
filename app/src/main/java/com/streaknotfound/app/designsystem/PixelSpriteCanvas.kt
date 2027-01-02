package com.streaknotfound.app.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

/**
 * Renders any [PixelSprite] with crisp nearest-neighbor scaling (zero blur, zero PNGs)
 * plus an optional hard zero-blur pixel shadow.
 */
@Composable
fun PixelSpriteCanvas(
    sprite: PixelSprite,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = 3.dp
) {
    Canvas(modifier = modifier) {
        drawPixelSprite(sprite, shadowOffset.toPx())
    }
}

fun DrawScope.drawPixelSprite(sprite: PixelSprite, shadow: Float) {
    if (sprite.width <= 0 || sprite.height <= 0) return
    val scale = min(size.width / sprite.width.toFloat(), size.height / sprite.height.toFloat())
    val drawW = sprite.width * scale
    val drawH = sprite.height * scale
    val originX = (size.width - drawW) / 2f
    val originY = (size.height - drawH) / 2f

    if (shadow > 0f) {
        for (r in sprite.rects) {
            val left = floor(originX + r.x * scale + shadow)
            val top = floor(originY + r.y * scale + shadow)
            val right = ceil(originX + (r.x + r.w) * scale + shadow)
            val bottom = ceil(originY + (r.y + r.h) * scale + shadow)
            drawRect(
                color = StreakPalette.ShadowHard,
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top)
            )
        }
    }

    for (r in sprite.rects) {
        val left = floor(originX + r.x * scale)
        val top = floor(originY + r.y * scale)
        val right = ceil(originX + (r.x + r.w) * scale)
        val bottom = ceil(originY + (r.y + r.h) * scale)
        drawRect(
            color = r.color,
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top)
        )
    }
}

@Composable
fun MascotSprite(
    mascot: MascotId,
    pose: MascotPose,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = 3.dp
) {
    PixelSpriteCanvas(
        sprite = MascotSprites.get(mascot, pose),
        modifier = modifier,
        shadowOffset = shadowOffset
    )
}

@Composable
fun PixelItemIcon(
    icon: IconId,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = 0.dp
) {
    PixelSpriteCanvas(
        sprite = ItemIconSprites.get(icon),
        modifier = modifier,
        shadowOffset = shadowOffset
    )
}
