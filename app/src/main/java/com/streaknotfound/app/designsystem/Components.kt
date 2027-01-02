package com.streaknotfound.app.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.streaknotfound.app.domain.TotemCalculator
import com.streaknotfound.app.domain.model.AchievementId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose

enum class McButtonStyle {
    PRIMARY,
    STONE,
    SLOT,
    DARK,
    DANGER
}

@Composable
fun McButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: McButtonStyle = McButtonStyle.PRIMARY,
    enabled: Boolean = true,
    compact: Boolean = false,
    textStyle: TextStyle = if (compact) StreakType.pixelSm else StreakType.labelMd
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val (bg, fg) = when (style) {
        McButtonStyle.PRIMARY -> StreakPalette.Primary to StreakPalette.OnPrimary
        McButtonStyle.STONE -> StreakPalette.SurfaceStone to StreakPalette.OnSurfaceStone
        McButtonStyle.SLOT -> StreakPalette.SurfaceSlot to StreakPalette.OnSurfaceSlot
        McButtonStyle.DARK -> StreakPalette.SurfaceDark to StreakPalette.OnSurfaceDark
        McButtonStyle.DANGER -> StreakPalette.Error to StreakPalette.OnError
    }

    val effectiveBg = if (enabled) bg else StreakPalette.SurfaceSlot
    val effectiveFg = if (enabled) fg else StreakPalette.Outline
    val shift = if (pressed && enabled) 2.dp else 0.dp
    val shadow = if (pressed && enabled) 1.dp else 3.dp
    val light = if (pressed && enabled) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.35f)
    val dark = if (pressed && enabled) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .offset(x = shift, y = shift)
            .defaultMinSize(minHeight = if (compact) 38.dp else 48.dp)
            .mcPanel(
                backgroundColor = effectiveBg,
                borderColor = StreakPalette.Outline,
                lightBevel = light,
                darkBevel = dark,
                bevelWidth = if (compact) 2.dp else 3.dp,
                borderWidth = 2.dp,
                shadowOffset = shadow
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(
                horizontal = if (compact) 10.dp else 16.dp,
                vertical = if (compact) 6.dp else 12.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = textStyle,
            color = effectiveFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun McStonePanel(
    modifier: Modifier = Modifier,
    goldFrame: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val panelMod = if (goldFrame) {
        modifier.mcGoldFrame(StreakPalette.SurfaceStone)
    } else {
        modifier.mcPanel(StreakPalette.SurfaceStone)
    }
    Column(
        modifier = panelMod.padding(contentPadding),
        content = content
    )
}

@Composable
fun McInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = StreakType.pixelSm,
            color = StreakPalette.OnSurfaceStone
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp)
                .mcInputInset(backgroundColor = StreakPalette.SurfaceDark, focused = focused)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = StreakType.bodyMd,
                    color = StreakPalette.OutlineMuted
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                minLines = minLines,
                interactionSource = interactionSource,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                textStyle = StreakType.bodyMd.copy(color = StreakPalette.OnSurfaceDark),
                cursorBrush = SolidColor(StreakPalette.PrimaryGlow),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Renders streak numbers/headlines with the signature 1dp redstone/XP-lime RGB split.
 */
@Composable
fun RgbSplitText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    Box(modifier = modifier) {
        Text(
            text = text,
            style = style,
            color = StreakPalette.Redstone.copy(alpha = 0.85f),
            maxLines = maxLines,
            modifier = Modifier.offset(x = (-1).dp, y = 0.dp)
        )
        Text(
            text = text,
            style = style,
            color = StreakPalette.Xp.copy(alpha = 0.85f),
            maxLines = maxLines,
            modifier = Modifier.offset(x = 1.dp, y = 0.dp)
        )
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines
        )
    }
}

/**
 * 10-segment Minecraft pixel progress bar (used for XP bar, KPI weighted %, and tappable 10% Docs).
 */
@Composable
fun SegmentedPixelBar(
    filledSegments: Int,
    modifier: Modifier = Modifier,
    totalSegments: Int = 10,
    filledColor: Color = StreakPalette.Xp,
    emptyColor: Color = StreakPalette.SurfaceDark,
    barHeight: Dp = 14.dp,
    onSegmentTap: ((Int) -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .background(StreakPalette.Surface)
            .border(2.dp, StreakPalette.Outline)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (idx in 1..totalSegments) {
            val isFilled = idx <= filledSegments
            val segMod = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(if (isFilled) filledColor else emptyColor)
                .let { base ->
                    if (onSegmentTap != null) {
                        base.clickable { onSegmentTap(idx) }
                    } else {
                        base
                    }
                }
            Box(modifier = segMod)
        }
    }
}

@Composable
fun McCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .background(if (checked) StreakPalette.Primary else StreakPalette.SurfaceDark)
            .border(2.dp, StreakPalette.Outline)
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Text(
                text = "X",
                style = StreakType.labelMd,
                color = StreakPalette.OnPrimary
            )
        }
    }
}

@Composable
fun CrewBanner(
    mascot: MascotId,
    pose: MascotPose,
    line: String,
    modifier: Modifier = Modifier
) {
    val colors = StreakThemeDefaults.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card)
            .border(2.dp, colors.outline)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MascotSprite(
            mascot = mascot,
            pose = pose,
            modifier = Modifier.size(width = 40.dp, height = 52.dp),
            shadowOffset = 2.dp
        )
        SpeechBubble(
            text = line,
            variant = SpeechBubbleVariant.MULTILINE,
            tail = SpeechTailPosition.NONE,
            modifier = Modifier.weight(1f)
        )
    }
}

sealed interface ToastContent {
    data class Advancement(val achievement: AchievementId) : ToastContent
    data class TotemEarned(val held: Int) : ToastContent
}

@Composable
fun AdvancementToast(
    content: ToastContent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = content != null,
        enter = slideInVertically(
            animationSpec = tween(StreakMotion.TOAST_SLIDE_MS),
            initialOffsetY = { -it }
        ) + fadeIn(animationSpec = tween(StreakMotion.TOAST_SLIDE_MS)),
        exit = slideOutVertically(
            animationSpec = tween(StreakMotion.TOAST_SLIDE_MS),
            targetOffsetY = { -it }
        ) + fadeOut(animationSpec = tween(StreakMotion.TOAST_SLIDE_MS)),
        modifier = modifier
    ) {
        if (content != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .mcToastFrame()
                    .clickable(onClick = onDismiss)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(StreakPalette.Primary)
                        .border(2.dp, StreakPalette.Outline),
                    contentAlignment = Alignment.Center
                ) {
                    when (content) {
                        is ToastContent.Advancement -> PixelItemIcon(
                            icon = content.achievement.icon,
                            modifier = Modifier.size(26.dp)
                        )
                        is ToastContent.TotemEarned -> PixelSpriteCanvas(
                            sprite = TotemSprite.sprite,
                            modifier = Modifier.size(32.dp),
                            shadowOffset = 0.dp
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (content is ToastContent.TotemEarned) "Totem Earned!" else "Advancement Made!",
                        style = StreakType.labelMd,
                        color = StreakPalette.Xp
                    )
                    Text(
                        text = when (content) {
                            is ToastContent.Advancement -> content.achievement.title
                            is ToastContent.TotemEarned -> "saves your streak if you miss a day"
                        },
                        style = StreakType.bodyMd,
                        color = StreakPalette.OnSurfaceDark
                    )
                }
                Text(
                    text = when (content) {
                        is ToastContent.Advancement -> "+${content.achievement.xpReward} XP"
                        is ToastContent.TotemEarned -> "${content.held}/${TotemCalculator.MAX_TOTEMS}"
                    },
                    style = StreakType.pixelSm,
                    color = StreakPalette.PrimaryGlow
                )
            }
        }
    }
}
