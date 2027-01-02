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
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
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

class CoursesWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetDataLoader.refresh(context)
        provideContent {
            val latest by WidgetDataLoader.latest.collectAsState()
            CoursesWidgetContent(latest ?: initial)
        }
    }
}

class CoursesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CoursesWidget()
}

@Composable
private fun CoursesWidgetContent(snapshot: FullWidgetSnapshot) {
    val bgRes = WidgetStyleHelper.panelDrawable(snapshot.visualState, snapshot.darkTheme)
    val fgColor = WidgetStyleHelper.primaryTextColor(snapshot.darkTheme)
    val cardBg = WidgetStyleHelper.innerCardColor(snapshot.darkTheme)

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
                provider = ImageProvider(R.drawable.ic_item_book),
                contentDescription = "courses",
                modifier = GlanceModifier.size(18.dp)
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(
                text = "COURSES",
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

        if (snapshot.widgetCourses.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(ColorProvider(cardBg))
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "no courses yet • tap to craft",
                    style = TextStyle(color = ColorProvider(Color(0xFFEAEAEF)), fontSize = 10.sp),
                    maxLines = 1
                )
            }
        } else {
            snapshot.widgetCourses.forEachIndexed { idx, course ->
                WidgetCourseRow(course = course, cardBg = cardBg, modifier = GlanceModifier.defaultWeight())
                if (idx < snapshot.widgetCourses.lastIndex) {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                }
            }
            // empty slots stop one or two rows from stretching over the whole widget
            repeat(3 - snapshot.widgetCourses.size) {
                Spacer(modifier = GlanceModifier.defaultWeight())
            }
        }
    }
}
