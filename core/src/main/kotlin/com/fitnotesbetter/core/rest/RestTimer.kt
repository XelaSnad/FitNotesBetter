package com.fitnotesbetter.core.rest

/**
 * Countdown for rest between sets. Time is passed in as milliseconds, so the logic is testable without a clock.
 * The app ticks the display itself and calls [remainingSeconds] with the current time.
 */
class RestTimer(val durationSeconds: Int) {
    init {
        require(durationSeconds in 1..1800) { "Rest must be between 1 second and 30 minutes" }
    }

    private var startedAtMillis: Long? = null

    fun start(nowMillis: Long) {
        startedAtMillis = nowMillis
    }

    fun stop() {
        startedAtMillis = null
    }

    /** Seconds left. Equals the full duration when the timer is not running. Never negative. */
    fun remainingSeconds(nowMillis: Long): Int {
        val started = startedAtMillis ?: return durationSeconds
        val elapsed = ((nowMillis - started) / 1000).toInt()
        return (durationSeconds - elapsed).coerceAtLeast(0)
    }

    fun isRunning(nowMillis: Long): Boolean = startedAtMillis != null && remainingSeconds(nowMillis) > 0
}
