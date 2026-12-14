package com.fitnotesbetter.core.rest

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RestTimerTest {
    @Test
    fun countsDownAndStopsAtZero() {
        val timer = RestTimer(90)
        assertEquals(90, timer.remainingSeconds(0L))
        timer.start(1_000L)
        assertEquals(90, timer.remainingSeconds(1_000L))
        assertEquals(60, timer.remainingSeconds(31_000L))
        assertTrue(timer.isRunning(60_000L))
        assertEquals(0, timer.remainingSeconds(200_000L))
        assertFalse(timer.isRunning(200_000L))
    }

    @Test
    fun stopResetsToFullDuration() {
        val timer = RestTimer(60)
        timer.start(0L)
        timer.stop()
        assertEquals(60, timer.remainingSeconds(30_000L))
    }

    @Test
    fun rejectsOutOfRangeDurations() {
        assertFailsWith<IllegalArgumentException> { RestTimer(0) }
        assertFailsWith<IllegalArgumentException> { RestTimer(1801) }
    }
}
