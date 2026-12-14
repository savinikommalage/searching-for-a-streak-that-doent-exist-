package com.streaknotfound.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.unit.ColorProvider
import com.streaknotfound.app.R
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.WidgetVisualState

object WidgetStyleHelper {

    fun panelDrawable(state: WidgetVisualState, darkTheme: Boolean): Int =
        if (darkTheme) {
            when (state) {
                WidgetVisualState.NOT_DONE -> R.drawable.widget_panel_dark
                WidgetVisualState.EVENING_AT_RISK -> R.drawable.widget_panel_dark_risk
                WidgetVisualState.DONE -> R.drawable.widget_panel_dark_done
                WidgetVisualState.ALL_DONE -> R.drawable.widget_panel_dark_gold
            }
        } else {
            when (state) {
                WidgetVisualState.NOT_DONE -> R.drawable.widget_panel_stone
                WidgetVisualState.EVENING_AT_RISK -> R.drawable.widget_panel_risk
                WidgetVisualState.DONE -> R.drawable.widget_panel_done
                WidgetVisualState.ALL_DONE -> R.drawable.widget_panel_gold
            }
        }

    fun primaryTextColor(darkTheme: Boolean): Color =
        if (darkTheme) Color(0xFFF2F2F5) else Color(0xFF1B1B1F)

    fun mutedTextColor(darkTheme: Boolean): Color =
        if (darkTheme) Color(0xFF8E8E99) else Color(0xFF373737)

    fun innerCardColor(darkTheme: Boolean): Color =
        if (darkTheme) Color(0xFF1B1B1F) else Color(0xFF26262C)

    fun iconDrawable(icon: IconId): Int = when (icon) {
        IconId.MACE -> R.drawable.ic_item_mace
        IconId.SPYGLASS -> R.drawable.ic_item_spyglass
        IconId.TOTEM -> R.drawable.ic_item_totem
        IconId.BOOK -> R.drawable.ic_item_book
        IconId.DIAMOND -> R.drawable.ic_item_diamond
        IconId.REDSTONE -> R.drawable.ic_item_redstone
        IconId.PICKAXE -> R.drawable.ic_item_pickaxe
        IconId.COMPASS -> R.drawable.ic_item_compass
        IconId.POTION -> R.drawable.ic_item_potion
        IconId.SWORD -> R.drawable.ic_item_sword
    }
}

@Composable
fun PixelStreakNumberGlance(
    count: Int,
    darkTheme: Boolean,
    digitWidth: Dp = 9.dp,
    digitHeight: Dp = 13.dp
) {
    val digits = count.coerceAtLeast(0).toString()
    val tint = ColorFilter.tint(ColorProvider(WidgetStyleHelper.primaryTextColor(darkTheme)))
    Row(verticalAlignment = Alignment.CenterVertically) {
        digits.forEachIndexed { idx, ch ->
            val resId = when (ch) {
                '0' -> R.drawable.ic_digit_0
                '1' -> R.drawable.ic_digit_1
                '2' -> R.drawable.ic_digit_2
                '3' -> R.drawable.ic_digit_3
                '4' -> R.drawable.ic_digit_4
                '5' -> R.drawable.ic_digit_5
                '6' -> R.drawable.ic_digit_6
                '7' -> R.drawable.ic_digit_7
                '8' -> R.drawable.ic_digit_8
                else -> R.drawable.ic_digit_9
            }
            Image(
                provider = ImageProvider(resId),
                contentDescription = ch.toString(),
                colorFilter = tint,
                modifier = GlanceModifier.size(width = digitWidth, height = digitHeight)
            )
            if (idx < digits.lastIndex) {
                Spacer(modifier = GlanceModifier.width(2.dp))
            }
        }
    }
}
