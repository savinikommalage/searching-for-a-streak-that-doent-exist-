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
import androidx.glance.layout.fillMaxHeight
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

class StreakWidget4x2 : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetDataLoader.refresh(context)
        provideContent {
            val latest by WidgetDataLoader.latest.collectAsState()
            Widget4x2Content(latest ?: initial)
        }
    }
}

class StreakWidget4x2Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakWidget4x2()
}

@Composable
private fun Widget4x2Content(snapshot: FullWidgetSnapshot) {
    val bgRes = WidgetStyleHelper.panelDrawable(snapshot.visualState, snapshot.darkTheme)
    val cardBg = WidgetStyleHelper.innerCardColor(snapshot.darkTheme)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(bgRes))
            .clickable(actionStartActivity<MainActivity>())
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Top half: Left mascot + bubble | Right streak + KPI weighted % bar
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .background(ColorProvider(cardBg))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left column: Bubble + Mascot Head
            Column(
                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(ImageProvider(R.drawable.widget_bubble_oval))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = snapshot.bubbleLine.lowercase(),
                        style = TextStyle(color = ColorProvider(Color(0xFF5A5A60)), fontSize = 10.sp),
                        maxLines = 1
                    )
                }
                Spacer(modifier = GlanceModifier.height(4.dp))
                Image(
                    provider = ImageProvider(R.drawable.ic_mascot_main_head),
                    contentDescription = "mascot",
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight()
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Right column: Streak count + KPI weighted % bar
            Column(modifier = GlanceModifier.defaultWeight()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelStreakNumberGlance(
                        count = snapshot.streakCount,
                        darkTheme = true,
                        digitWidth = 10.dp,
                        digitHeight = 14.dp
                    )
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    Text(
                        text = snapshot.statusLabel,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF8E8E99)),
                            fontSize = 10.sp
                        ),
                        maxLines = 1
                    )
                }
                Spacer(modifier = GlanceModifier.height(4.dp))
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        text = "KPI",
                        style = TextStyle(color = ColorProvider(Color(0xFF8E8E99)), fontSize = 10.sp),
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Text(
                        text = "${snapshot.kpiWeightedPercent}%",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF80FF20)),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.height(3.dp))
                // 10-segment XP-lime KPI bar
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(ColorProvider(Color(0xFF141418)))
                        .padding(1.dp)
                ) {
                    for (seg in 1..10) {
                        // glance drops children past 10, so gaps are padding instead of spacers
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .padding(end = if (seg < 10) 1.dp else 0.dp)
                        ) {
                            Box(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(
                                        ColorProvider(
                                            if (seg <= snapshot.kpiFilledSegments) Color(0xFF80FF20)
                                            else Color(0xFF26262C)
                                        )
                                    )
                            ) {}
                        }
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(5.dp))

        // Middle: 9-slot interactive hotbar of today's check-ins
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(cardBg))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            snapshot.hotbarSlots.forEach { slot ->
                val slotAction = if (slot.streakId != null) {
                    actionRunCallback<CheckInHotbarStreakAction>(
                        actionParametersOf(CheckInHotbarStreakAction.KEY_STREAK_ID to slot.streakId)
                    )
                } else {
                    actionStartActivity<MainActivity>()
                }
                Box(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .padding(horizontal = 1.dp)
                ) {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .background(
                                ImageProvider(
                                    if (slot.isDoneToday) R.drawable.widget_btn_done
                                    else R.drawable.widget_slot_empty
                                )
                            )
                            .clickable(slotAction),
                        contentAlignment = Alignment.Center
                    ) {
                        if (slot.icon != null) {
                            Image(
                                provider = ImageProvider(WidgetStyleHelper.iconDrawable(slot.icon)),
                                contentDescription = slot.icon.label,
                                modifier = GlanceModifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(5.dp))

        // Bottom: Top 2 Courses (or Next-Up unfinished doc) with working +1 / +10% actions
        Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
            when {
                snapshot.topCourses.isNotEmpty() -> {
                    snapshot.topCourses.forEachIndexed { idx, course ->
                        WidgetCourseRow(course = course, cardBg = cardBg, modifier = GlanceModifier.defaultWeight())
                        if (idx == 0 && snapshot.topCourses.size > 1) {
                            Spacer(modifier = GlanceModifier.height(3.dp))
                        }
                    }
                }
                snapshot.nextUnfinishedDoc != null -> {
                    val doc = snapshot.nextUnfinishedDoc
                    val stepDocAction = actionRunCallback<StepDocWidgetAction>(
                        actionParametersOf(StepDocWidgetAction.KEY_DOC_ID to doc.id)
                    )
                    Row(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(cardBg))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${doc.title} (${doc.progressPercent}%)",
                            style = TextStyle(color = ColorProvider(Color(0xFFEAEAEF)), fontSize = 10.sp),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Box(
                            modifier = GlanceModifier
                                .background(ImageProvider(R.drawable.widget_btn_primary))
                                .clickable(stepDocAction)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+10%",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFFFFFFFF)),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(cardBg))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "next up: tap to craft a course or doc",
                            style = TextStyle(color = ColorProvider(Color(0xFF8E8E99)), fontSize = 10.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
