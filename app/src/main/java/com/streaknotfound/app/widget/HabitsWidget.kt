package com.streaknotfound.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.streaknotfound.app.MainActivity
import com.streaknotfound.app.R

class HabitsWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetDataLoader.refresh(context)
        provideContent {
            val latest by WidgetDataLoader.latest.collectAsState()
            HabitsWidgetContent(latest ?: initial)
        }
    }
}

class HabitsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitsWidget()
}

@Composable
private fun HabitsWidgetContent(snapshot: FullWidgetSnapshot) {
    val bgRes = WidgetStyleHelper.panelDrawable(snapshot.visualState, snapshot.darkTheme)
    val fgColor = WidgetStyleHelper.primaryTextColor(snapshot.darkTheme)
    val cardBg = WidgetStyleHelper.innerCardColor(snapshot.darkTheme)
    val doneCount = snapshot.habits.count { it.isDoneToday }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(bgRes))
            .clickable(actionStartActivity<MainActivity>())
            .padding(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_mascot_main_head),
                contentDescription = "habits",
                modifier = GlanceModifier.size(20.dp)
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(
                text = "HABITS ($doneCount/${snapshot.habits.size})",
                style = TextStyle(
                    color = ColorProvider(fgColor),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            PixelStreakNumberGlance(
                count = snapshot.streakCount,
                darkTheme = snapshot.darkTheme,
                digitWidth = 9.dp,
                digitHeight = 13.dp
            )
        }

        Spacer(modifier = GlanceModifier.height(6.dp))

        if (snapshot.habits.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ColorProvider(cardBg))
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "no habits yet • tap to craft",
                    style = TextStyle(color = ColorProvider(Color(0xFFEAEAEF)), fontSize = 10.sp),
                    maxLines = 1
                )
            }
        } else {
            snapshot.habits.forEachIndexed { idx, habit ->
                // glance drops children past 10, so gaps are padding instead of spacers
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .padding(top = if (idx == 0) 0.dp else 4.dp)
                ) {
                    WidgetHabitRow(habit = habit, cardBg = cardBg)
                }
            }
            // empty slots stop one or two rows from stretching over the whole widget
            repeat(3 - snapshot.habits.size) {
                Spacer(modifier = GlanceModifier.defaultWeight())
            }
        }
    }
}

@Composable
private fun WidgetHabitRow(habit: WidgetHabitItem, cardBg: Color) {
    val toggleAction = actionRunCallback<CheckInHotbarStreakAction>(
        actionParametersOf(CheckInHotbarStreakAction.KEY_STREAK_ID to habit.id)
    )
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(cardBg))
            .clickable(toggleAction)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(WidgetStyleHelper.iconDrawable(habit.icon)),
            contentDescription = habit.icon.label,
            modifier = GlanceModifier.size(18.dp)
        )
        Spacer(modifier = GlanceModifier.width(6.dp))
        Text(
            text = habit.name,
            style = TextStyle(
                color = ColorProvider(
                    if (habit.isDoneToday) Color(0xFF80FF20) else Color(0xFFEAEAEF)
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
        Spacer(modifier = GlanceModifier.width(6.dp))
        Box(
            modifier = GlanceModifier
                .background(
                    ImageProvider(
                        if (habit.isDoneToday) R.drawable.widget_btn_done
                        else R.drawable.widget_btn_primary
                    )
                )
                .clickable(toggleAction)
                .padding(
                    horizontal = 8.dp,
                    vertical = 2.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (habit.isDoneToday) "DONE" else "GO",
                style = TextStyle(
                    color = ColorProvider(
                        if (habit.isDoneToday) Color(0xFF80FF20) else Color(0xFFFFFFFF)
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}
