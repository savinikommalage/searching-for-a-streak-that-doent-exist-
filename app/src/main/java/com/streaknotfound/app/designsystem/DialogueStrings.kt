package com.streaknotfound.app.designsystem

import android.content.Context
import com.streaknotfound.app.R
import com.streaknotfound.app.domain.MascotDialoguePicker
import com.streaknotfound.app.domain.model.DialogueState
import java.time.LocalDate

object DialogueStrings {

    fun pick(context: Context, date: LocalDate, state: DialogueState): String {
        val arrayRes = when (state) {
            DialogueState.CHECK_IN -> R.array.mascot_check_in
            DialogueState.IDLE -> R.array.mascot_idle
            DialogueState.EVENING_RISK -> R.array.mascot_evening_risk
            DialogueState.BROKEN -> R.array.mascot_broken
            DialogueState.KPI_DONE -> R.array.mascot_kpi_done
            DialogueState.DOC_100 -> R.array.mascot_doc_100
            DialogueState.COURSE_FINISHED -> R.array.mascot_course_finished
            DialogueState.WELCOME -> R.array.mascot_welcome
            DialogueState.EMPTY -> R.array.mascot_empty
            DialogueState.WIDGET_SHORT -> R.array.mascot_widget_short
        }
        val lines = context.resources.getStringArray(arrayRes).toList()
        return MascotDialoguePicker.pickLine(date, state, lines)
    }
}
