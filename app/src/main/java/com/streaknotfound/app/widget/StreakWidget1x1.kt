package com.streaknotfound.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import com.streaknotfound.app.MainActivity
import com.streaknotfound.app.R

class StreakWidget1x1 : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetDataLoader.refresh(context)
        provideContent {
            val latest by WidgetDataLoader.latest.collectAsState()
            Widget1x1Content(latest ?: initial)
        }
    }
}

class StreakWidget1x1Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakWidget1x1()
}

@Composable
private fun Widget1x1Content(snapshot: FullWidgetSnapshot) {
    val bgRes = WidgetStyleHelper.panelDrawable(snapshot.visualState, snapshot.darkTheme)
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(bgRes))
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_mascot_main_head),
            contentDescription = "mascot",
            modifier = GlanceModifier.fillMaxWidth().defaultWeight()
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        PixelStreakNumberGlance(
            count = snapshot.streakCount,
            darkTheme = snapshot.darkTheme,
            digitWidth = 10.dp,
            digitHeight = 14.dp
        )
    }
}
