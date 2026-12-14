package com.streaknotfound.app.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

enum class SpeechBubbleVariant {
    SHORT,
    MULTILINE
}

enum class SpeechTailPosition {
    BOTTOM_CENTER,
    BOTTOM_LEFT,
    NONE
}

/**
 * The sole rounded shape in the entire app: soft white oval speech bubble
 * with lowercase deadpan grey text and optional downward tail.
 */
@Composable
fun SpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    variant: SpeechBubbleVariant = SpeechBubbleVariant.SHORT,
    tail: SpeechTailPosition = SpeechTailPosition.BOTTOM_CENTER
) {
    val shape = if (variant == SpeechBubbleVariant.SHORT) {
        RoundedCornerShape(percent = 50)
    } else {
        RoundedCornerShape(24.dp)
    }
    val horizontalPad = if (variant == SpeechBubbleVariant.SHORT) 12.dp else 16.dp
    val verticalPad = if (variant == SpeechBubbleVariant.SHORT) 6.dp else 10.dp

    Column(
        modifier = modifier,
        horizontalAlignment = when (tail) {
            SpeechTailPosition.BOTTOM_LEFT -> Alignment.Start
            else -> Alignment.CenterHorizontally
        }
    ) {
        Box(
            modifier = Modifier
                .background(StreakPalette.Bubble, shape)
                .border(2.dp, StreakPalette.OutlineMuted, shape)
                .padding(horizontal = horizontalPad, vertical = verticalPad),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.lowercase(),
                style = if (variant == SpeechBubbleVariant.SHORT) StreakType.bubbleSm else StreakType.bubbleMd,
                color = StreakPalette.OnBubble,
                textAlign = TextAlign.Center,
                maxLines = if (variant == SpeechBubbleVariant.SHORT) 2 else 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alpha(0.9f)
            )
        }

        if (tail != SpeechTailPosition.NONE) {
            Canvas(
                modifier = Modifier
                    .padding(start = if (tail == SpeechTailPosition.BOTTOM_LEFT) 18.dp else 0.dp)
                    .size(width = 14.dp, height = 10.dp)
            ) {
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width * 0.25f, size.height)
                    close()
                }
                drawPath(path, color = StreakPalette.Bubble)
            }
        }
    }
}
