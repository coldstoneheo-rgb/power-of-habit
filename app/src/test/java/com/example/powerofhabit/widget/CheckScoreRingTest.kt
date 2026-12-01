package com.example.powerofhabit.widget

import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import com.example.powerofhabit.domain.stats.HabitStatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** 1×1 체크 위젯의 점수 고리 = 앱 상세 «EMA 점수»와 같은 함수 · 같은 반올림(조건 9). */
class CheckScoreRingTest {
    private val today = LocalDate.of(2026, 12, 2)
    private val habit = HabitEntity(
        habitId = 1, title = "Run", question = "", frequencyType = "DAILY", frequencyValue = "",
        reminderTime = null, themeColor = "#C2B280", habitType = "CHECK", unit = null,
        createdAt = 0L
    )

    @Test
    fun ringFraction_andLabel_followDetailScore() {
        val records = (0 until 20).filter { it % 3 != 0 }.map {
            HabitRecordEntity(habitId = 1, date = today.minusDays(it.toLong()).toString(), status = "COMPLETED", inputValue = null)
        }
        val stats = HabitStatsCalculator.compute(habit, records, today)
        // 앱 상세: groupScores(…, "주")의 마지막 값을 toInt()로 «N점»
        val detail = HabitStatsCalculator.groupScores(stats.dailyScores, "주").first.last().toInt()
        assertEquals(detail, scoreLabel(stats.latestScore))
        assertEquals(stats.latestScore / 100f, scoreToFraction(stats.latestScore), 1e-6f)
    }

    @Test
    fun ring_edges() {
        assertEquals(0f, scoreToFraction(Float.NaN), 0f)
        assertEquals(0f, scoreToFraction(-5f), 0f)
        assertEquals(1f, scoreToFraction(140f), 0f)
        assertEquals(0, scoreLabel(Float.NaN))
        assertEquals(99, scoreLabel(99.9f))
    }
}
