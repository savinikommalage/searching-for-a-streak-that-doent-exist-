package com.streaknotfound.app.designsystem

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle

@Composable
fun FlipText(
    old: String,
    new: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    flip: () -> Float
) {
    val turned by remember(flip) { derivedStateOf { flip() >= 0.5f } }
    Text(
        text = if (turned) new else old,
        style = style,
        color = color,
        modifier = modifier.graphicsLayer {
            if (old != new) scaleY = flipScale(flip())
        }
    )
}
