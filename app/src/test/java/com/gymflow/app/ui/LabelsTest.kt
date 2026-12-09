package com.gymflow.app.ui

import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutEntity
import com.gymflow.app.data.WorkoutStatus
import com.gymflow.app.ui.viewmodel.computeStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class LabelsTest {

    @Test
    fun convertsKilogramsToPounds() {
        assertEquals(220.46, convertWeight(100.0, WeightUnit.KG, WeightUnit.LB), 0.01)
        assertEquals(100.0, convertWeight(220.46226218, WeightUnit.LB, WeightUnit.KG), 0.01)
        assertEquals(42.0, convertWeight(42.0, WeightUnit.KG, WeightUnit.KG), 0.0)
    }

    @Test
    fun formatsWeightWithHalfKiloPrecision() {
        assertEquals("2.5", formatWeight(2.46, WeightUnit.KG))
        assertEquals("100", formatWeight(100.0, WeightUnit.KG))
        assertEquals("225", formatWeight(224.9, WeightUnit.LB))
    }

    @Test
    fun formatsVolumeAndClock() {
        assertEquals("12k", formatVolume(12_400.0, WeightUnit.KG))
        assertEquals("1.5M", formatVolume(1_500_000.0, WeightUnit.KG))
        assertEquals("02:05", formatClock(125))
        assertEquals("00:09", formatClock(9))
    }

    @Test
    fun weekdayLabelsAreLocalised() {
        assertEquals("Pzt", dayShortLabel(1, AppLanguage.TR))
        assertEquals("Mon", dayShortLabel(1, AppLanguage.EN))
        assertEquals("Paz", dayShortLabel(7, AppLanguage.TR))
        assertEquals("Sunday", dayLabel(7, AppLanguage.EN))
    }

    @Test
    fun streakCountsTodayAndYesterday() {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val day = 24 * 60 * 60 * 1000L

        fun workout(endTime: Long, id: Long) = WorkoutEntity(
            id = id,
            name = "Test",
            endTime = endTime,
            status = WorkoutStatus.COMPLETED
        )

        assertEquals(0, computeStreak(emptyList()))
        assertEquals(1, computeStreak(listOf(workout(today, 1))))
        assertEquals(2, computeStreak(listOf(workout(today, 1), workout(today - day, 2))))
        assertTrue(computeStreak(listOf(workout(today - 2 * day, 1))) == 0)
    }
}
