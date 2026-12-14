package com.streaknotfound.app

import com.streaknotfound.app.domain.AppClock
import com.streaknotfound.app.domain.SystemAppClock

/**
 * Release clock provider: strictly system clock, zero debug tooling compiled in.
 */
object ClockProvider {
    val appClock: AppClock = SystemAppClock()
}
