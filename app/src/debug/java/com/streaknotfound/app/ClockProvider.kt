package com.streaknotfound.app

import com.streaknotfound.app.domain.AppClock
import com.streaknotfound.app.domain.ShiftableAppClock

/**
 * Debug-only clock holder. Only compiled into debug builds (0 bytes in release APK).
 */
object ClockProvider {
    val shiftableClock: ShiftableAppClock = ShiftableAppClock()
    val appClock: AppClock get() = shiftableClock
}
