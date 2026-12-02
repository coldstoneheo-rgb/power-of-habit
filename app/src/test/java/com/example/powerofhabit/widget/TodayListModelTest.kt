package com.example.powerofhabit.widget

import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import com.example.powerofhabit.domain.RecordOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TodayListModelTest {

    private fun habit(id: Int, type: String = "CHECK", target: Float? = null, targetType: String = "AT_LEAST", unit: String? = null) =
        HabitEntity(
            habitId = id, title = "습관$id", question = "", frequencyType = "DAILY", frequencyValue = "",
            reminderTime = null, themeColor = "#4DB6AC", habitType = type, unit = unit,
            targetValue = target, targetType = targetType
        )

    private fun rec(id: Int, date: String, status: String, value: Float? = null) =
        HabitRecordEntity(habitId = id, date = date, status = status, inputValue = value)

    @Test
    fun empty_hasNoRows() {
        val day = TodayListModel.build("2026-12-01", emptyList(), emptyList())
        assertEquals(0, day.rows.size)
        assertEquals(0, day.doneCount)
    }

    @Test
    fun keepsHabitOrder_andUsesOnlyToday() {
        val habits = listOf(habit(3), habit(1), habit(2))
        val records = listOf(rec(1, "2026-12-01", "COMPLETED"), rec(2, "2026-11-30", "COMPLETED"))
        val day = TodayListModel.build("2026-12-01", habits, records)
        assertEquals(listOf(3, 1, 2), day.rows.map { it.habit.habitId })
        assertEquals(listOf(RecordOutcome.NONE, RecordOutcome.SUCCESS, RecordOutcome.NONE), day.rows.map { it.outcome })
        assertEquals(1, day.doneCount)
    }

    @Test
    fun pendingFirst_movesDoneAndSkippedDown_keepingAppOrder() {
        val habits = listOf(habit(1), habit(2), habit(3), habit(4))
        val records = listOf(rec(1, "2026-12-01", "COMPLETED"), rec(3, "2026-12-01", "SKIPPED"))
        val day = TodayListModel.build("2026-12-01", habits, records, TodayListModel.Order.PENDING_FIRST)
        assertEquals(listOf(2, 4, 1, 3), day.rows.map { it.habit.habitId })
        assertEquals(TodayListModel.Order.APP, TodayListModel.DEFAULT_ORDER)
    }

    @Test
    fun singleHabit_oneRow() {
        val day = TodayListModel.build("2026-12-01", listOf(habit(7)), emptyList())
        assertEquals(1, day.rows.size)
        assertNull(day.rows[0].valueText)
    }

    @Test
    fun valueHabit_textMatches1x1Rule() {
        val atLeast = habit(1, "VALUE", target = 30f, unit = "분")
        val atMost = habit(2, "VALUE", target = 2f, targetType = "AT_MOST", unit = "잔")
        val day = TodayListModel.build("2026-12-01", listOf(atLeast, atMost), listOf(rec(1, "2026-12-01", "COMPLETED", 12.5f)))
        assertEquals("12.5 분", day.rows[0].valueText)
        assertEquals(RecordOutcome.PARTIAL, day.rows[0].outcome)
        assertEquals("– 잔", day.rows[1].valueText) // 이하 목표 미기록은 «–»(기록한 0과 구분)
    }

    @Test
    fun skipped_isNotDone() {
        val day = TodayListModel.build("2026-12-01", listOf(habit(1)), listOf(rec(1, "2026-12-01", "SKIPPED")))
        assertEquals(RecordOutcome.SKIPPED, day.rows[0].outcome)
        assertEquals(0, day.doneCount)
    }

    /** 머리 줄 n/m — 건너뜀은 분모에서도 빠진다(앱 통계 NEUTRAL 규칙). */
    @Test
    fun headerCount_excludesSkippedFromBothSides() {
        val habits = listOf(habit(1), habit(2), habit(3), habit(4))
        val records = listOf(rec(1, "2026-12-01", "COMPLETED"), rec(2, "2026-12-01", "SKIPPED"), rec(3, "2026-12-01", "FAILED"))
        val day = TodayListModel.build("2026-12-01", habits, records)
        assertEquals(1, day.doneCount)
        assertEquals(3, day.countedTotal)
    }

    @Test
    fun headerCount_allSkipped_isZeroOverZero() {
        val day = TodayListModel.build("2026-12-01", listOf(habit(1)), listOf(rec(1, "2026-12-01", "SKIPPED")))
        assertEquals(0, day.countedTotal)
    }

    /** 건너뜀 수치형 줄은 값을 비운다 — 머리 «–»와 값 «–»가 한 줄에 두 번 나오지 않게. */
    @Test
    fun skippedValueRow_hasNoValueText() {
        val atMost = habit(2, "VALUE", target = 2f, targetType = "AT_MOST", unit = "잔")
        val day = TodayListModel.build("2026-12-01", listOf(atMost), listOf(rec(2, "2026-12-01", "SKIPPED")))
        assertEquals(RecordOutcome.SKIPPED, day.rows[0].outcome)
        assertNull(day.rows[0].valueText)
        assertNull(day.rows[0].valueSpoken)
    }

    /** 이하 목표 미기록 «–»에는 화면 읽기 말이 붙는다. 기록한 값은 글자 그대로 읽는다. */
    @Test
    fun missingAtMostValue_hasSpokenText() {
        val atMost = habit(2, "VALUE", target = 2f, targetType = "AT_MOST", unit = "잔")
        val atLeast = habit(1, "VALUE", target = 30f, unit = "분")
        val day = TodayListModel.build("2026-12-01", listOf(atMost, atLeast), listOf(rec(1, "2026-12-01", "COMPLETED", 40f)))
        assertEquals("아직 값 없음", day.rows[0].valueSpoken)
        assertNull(day.rows[1].valueSpoken)
    }
}
