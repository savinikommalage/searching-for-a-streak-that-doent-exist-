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
import androidx.glance.LocalSize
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

class StreakWidget2x1 : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetDataLoader.refresh(context)
        provideContent {
            val latest by WidgetDataLoader.latest.collectAsState()
            Widget2x1Content(latest ?: initial)
        }
    }
}

class StreakWidget2x1Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakWidget2x1()
}

@Composable
private fun Widget2x1Content(snapshot: FullWidgetSnapshot) {
    val size = LocalSize.current
    val showBubble = size.height >= 120.dp
    val showBigMascot = size.height >= 130.dp
    val bgRes = WidgetStyleHelper.panelDrawable(snapshot.visualState, snapshot.darkTheme)
    val fgColor = WidgetStyleHelper.primaryTextColor(snapshot.darkTheme)
    val cardBg = WidgetStyleHelper.innerCardColor(snapshot.darkTheme)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(bgRes))
            .clickable(actionStartActivity<MainActivity>())
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!showBigMascot) {
                Image(
                    provider = ImageProvider(R.drawable.ic_mascot_main_head),
                    contentDescription = "mascot",
                    modifier = GlanceModifier.size(22.dp)
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
            }
            Text(
                text = snapshot.statusLabel,
                style = TextStyle(
                    color = ColorProvider(fgColor),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
            PixelStreakNumberGlance(
                count = snapshot.streakCount,
                darkTheme = snapshot.darkTheme
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        if (snapshot.topCourses.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ColorProvider(cardBg))
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "no courses yet • tap to craft",
                    style = TextStyle(color = ColorProvider(Color(0xFFEAEAEF)), fontSize = 10.sp),
                    maxLines = 1
                )
            }
        } else {
            snapshot.topCourses.forEachIndexed { idx, course ->
                WidgetCourseRow(course = course, cardBg = cardBg, modifier = GlanceModifier.defaultWeight())
                if (idx == 0 && snapshot.topCourses.size > 1) {
                    Spacer(modifier = GlanceModifier.height(3.dp))
                }
            }
        }

        if (showBubble) {
            Spacer(modifier = GlanceModifier.height(4.dp))
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ImageProvider(R.drawable.widget_bubble_oval))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = snapshot.bubbleLine.lowercase(),
                    style = TextStyle(color = ColorProvider(Color(0xFF5A5A60)), fontSize = 10.sp),
                    maxLines = 1
                )
            }
        }

        if (showBigMascot) {
            Spacer(modifier = GlanceModifier.height(4.dp))
            Image(
                provider = ImageProvider(R.drawable.ic_mascot_main_head),
                contentDescription = "mascot",
                modifier = GlanceModifier.fillMaxWidth().defaultWeight()
            )
        }
    }
}

@Composable
internal fun WidgetCourseRow(course: WidgetCourseItem, cardBg: Color, modifier: GlanceModifier) {
    val incAction = actionRunCallback<IncrementCourseWidgetAction>(
        actionParametersOf(IncrementCourseWidgetAction.KEY_COURSE_ID to course.id)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ColorProvider(cardBg))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = course.name,
            style = TextStyle(
                color = ColorProvider(Color(0xFFEAEAEF)),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
        Spacer(modifier = GlanceModifier.width(4.dp))
        Text(
            text = "${course.doneEpisodes}/${course.totalEpisodes}",
            style = TextStyle(
                color = ColorProvider(
                    if (course.isComplete) Color(0xFF80FF20) else Color(0xFFB76EFC)
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Spacer(modifier = GlanceModifier.width(5.dp))
        Box(
            modifier = GlanceModifier
                .background(
                    ImageProvider(
                        if (course.isComplete) R.drawable.widget_btn_done
                        else R.drawable.widget_btn_primary
                    )
                )
                .then(if (!course.isComplete) GlanceModifier.clickable(incAction) else GlanceModifier)
                .padding(
                    horizontal = 8.dp,
                    vertical = 2.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (course.isComplete) "OK" else "+1",
                style = TextStyle(
                    color = ColorProvider(
                        if (course.isComplete) Color(0xFF80FF20) else Color(0xFFFFFFFF)
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}
