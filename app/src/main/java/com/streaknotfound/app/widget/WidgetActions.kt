package com.streaknotfound.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.streaknotfound.app.StreakApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object WidgetUpdater {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun requestUpdate(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            updateAllNow(appContext)
        }
    }

    suspend fun updateAllNow(context: Context) {
        val appContext = context.applicationContext
        runCatching { WidgetDataLoader.refresh(appContext) }
        runCatching { StreakWidget1x1().updateAll(appContext) }
        runCatching { StreakWidget2x1().updateAll(appContext) }
        runCatching { StreakWidget4x2().updateAll(appContext) }
        runCatching { CoursesWidget().updateAll(appContext) }
        runCatching { HabitsWidget().updateAll(appContext) }
    }
}

class CheckInHotbarStreakAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? StreakApplication ?: return
        val streakId = parameters[KEY_STREAK_ID] ?: 0L
        app.repository.toggleStreakCheckInToday(streakId)
        WidgetUpdater.updateAllNow(context)
    }

    companion object {
        val KEY_STREAK_ID = ActionParameters.Key<Long>("streak_id")
    }
}

class IncrementCourseWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? StreakApplication ?: return
        val courseId = parameters[KEY_COURSE_ID] ?: return
        app.repository.incrementCourseEpisode(courseId)
        WidgetUpdater.updateAllNow(context)
    }

    companion object {
        val KEY_COURSE_ID = ActionParameters.Key<Long>("course_id")
    }
}

class StepDocWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val app = context.applicationContext as? StreakApplication ?: return
        val docId = parameters[KEY_DOC_ID] ?: return
        app.repository.stepDocumentPercent(docId, deltaSteps = 1)
        WidgetUpdater.updateAllNow(context)
    }

    companion object {
        val KEY_DOC_ID = ActionParameters.Key<Long>("doc_id")
    }
}
