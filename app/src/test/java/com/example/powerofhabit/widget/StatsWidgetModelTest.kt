package com.example.powerofhabit.widget

import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class StatsWidgetModelTest {
    private val today = LocalDate.of(2026, 12, 2) // 수요일
    private fun habit(type: String = "CHECK", target: Float? = null) = HabitEntity(
        habitId = 1, title = "Run", question = "", frequencyType = "DAILY", frequencyValue = "",
        reminderTime = null, themeColor = "#C2B280", habitType = type, unit = null, targetValue = target, createdAt = 0L
    )
    private fun rec(date: LocalDate, status: String = "COMPLETED", value: Float? = null) =
        HabitRecordEntity(habitId = 1, date = date.toString(), status = status, inputValue = value)

    @Test
    fun kinds_filterHabitTypes_likeReference() {
        assertTrue(StatsKind.STREAK.accepts("CHECK"))
        assertFalse(StatsKind.STREAK.accepts("VALUE"))
        assertTrue(StatsKind.TARGET.accepts("VALUE"))
        assertFalse(StatsKind.TARGET.accepts("CHECK"))
        for (k in listOf(StatsKind.HISTORY, StatsKind.FREQUENCY, StatsKind.SCORE)) {
            assertTrue(k.accepts("CHECK")); assertTrue(k.accepts("VALUE"))
        }
    }

    @Test
    fun historyGrid_weeksAsColumns_sundayFirst_futureNull() {
        val g = StatsWidgetModel.historyGrid(habit(), listOf(rec(today), rec(today.minusDays(1), "FAILED")), today, HistoryGlanceWidget.HISTORY_WEEKS)
        assertTrue("Glance Row 자식 상한 10", HistoryGlanceWidget.HISTORY_WEEKS <= 10)
        assertEquals(HistoryGlanceWidget.HISTORY_WEEKS, g.size)
        assertTrue(g.all { it.size == 7 })
        val last = g.last() // 이번 주(일 11-29 … 토 12-05)
        assertEquals("SUCCESS", last[3])  // 수 12-02
        assertEquals("NONE", last[2])     // 화 12-01 실패
        assertEquals("", last[0])         // 일 기록 없음
        assertNull(last[4])               // 목 = 오늘 뒤
        assertEquals("", g.first()[0])
    }

    @Test
    fun everyStatsReceiver_isInManifest_withInfoXml() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        val src = File("src/main/java/com/example/powerofhabit/widget/HabitWidgets.kt").readText()
        val registered = Regex("""(\w+WidgetReceiver)::class\.java to""").findAll(src).map { it.groupValues[1] }.toList()
        assertTrue(registered.size >= 4)
        for (r in registered) assertTrue("$r 매니페스트", ".widget.$r\"" in manifest)
        // 매니페스트의 위젯 receiver는 모두 갱신 목록에도 있다(놓였는데 다시 안 그려지는 종 0)
        val inManifest = Regex("""\.widget\.(\w+WidgetReceiver)""").findAll(manifest).map { it.groupValues[1] }.toSet()
        assertEquals(inManifest, registered.toSet())
    }

    @Test
    fun streak_matchesDetailCalculator() {
        val recs = listOf(0L, 1L, 2L, 4L, 5L, 6L, 7L).map { rec(today.minusDays(it)) }
        val s = StatsWidgetModel.streak(habit(), recs, today)
        val st = com.example.powerofhabit.domain.stats.HabitStatsCalculator.compute(habit(), recs, today)
        assertEquals(st.currentStreak, s.current)
        assertEquals(st.maxStreak, s.best)
        assertEquals("일", s.unit)
        assertEquals(3, s.current)
        assertEquals(4, s.best)
        assertEquals(0.75f, s.currentFraction, 1e-6f)
    }

    @Test
    fun target_todayValue_period_month_likeDetail() {
        val h = habit("VALUE", 8f).copy(unit = "cup")
        val recs = listOf(rec(today, "COMPLETED", 6f), rec(today.minusDays(1), "COMPLETED", 9f))
        val t = StatsWidgetModel.target(h, recs, today)
        val st = com.example.powerofhabit.domain.stats.HabitStatsCalculator.compute(h, recs, today)
        assertEquals("6 / 8 cup", t.todayText)
        assertEquals(0.75f, t.todayFraction, 1e-6f)
        assertEquals(st.currentPeriod.fraction, t.periodFraction, 1e-6f)
        assertEquals(st.monthProgress, t.monthFraction, 1e-6f)
        // 이하 목표: 값 ≤ 목표면 가득
        val atMost = StatsWidgetModel.target(h.copy(targetType = "AT_MOST"), recs, today)
        assertEquals(1f, atMost.todayFraction, 0f)
        // 기록 없음
        assertEquals("– / 8 cup", StatsWidgetModel.target(h, emptyList(), today).todayText)
    }

    @Test
    fun frequency_countsSuccessByWeekdayAndMonth() {
        // 12-02(수) 성공 · 11-25(수) 성공 · 11-18(수) 성공 · 11-11(수) 실패 · 5월(범위 밖)
        val recs = listOf(rec(today), rec(LocalDate.of(2026, 11, 25)), rec(LocalDate.of(2026, 11, 18)),
            rec(LocalDate.of(2026, 11, 11), "FAILED"), rec(LocalDate.of(2026, 5, 5)))
        val f = StatsWidgetModel.frequency(habit(), recs, today, FrequencyGlanceWidget.FREQUENCY_MONTHS)
        assertEquals(listOf("7월", "8월", "9월", "10월", "11월", "12월"), f.monthLabels)
        assertEquals(2, f.counts[3][4]) // 수 · 11월(실패는 세지 않음)
        assertEquals(1, f.counts[3][5]) // 수 · 12월
        assertEquals(3, f.counts.sumOf { it.sum() })
        assertTrue(f.counts.size + 1 <= 10 && f.monthLabels.size + 1 <= 10) // Glance 자식 상한
        assertEquals(3f, StatsWidgetModel.frequencyDotDp(0), 0f)
        assertEquals(11.5f, StatsWidgetModel.frequencyDotDp(9), 0f)
    }

    @Test
    fun score_lastDays_andLatestLikeDetail() {
        val recs = (0 until 50).filter { it % 2 == 0 }.map { rec(today.minusDays(it.toLong())) }
        val sc = StatsWidgetModel.score(habit(), recs, today, ScoreGlanceWidget.SCORE_DAYS)
        val st = com.example.powerofhabit.domain.stats.HabitStatsCalculator.compute(habit(), recs, today)
        assertTrue(sc.values.size <= ScoreGlanceWidget.SCORE_DAYS)
        assertEquals(st.dailyScores.last().second, sc.values.last(), 1e-6f)
        val detail = com.example.powerofhabit.domain.stats.HabitStatsCalculator.groupScores(st.dailyScores, "주").first.last().toInt()
        assertEquals(detail, sc.latest)
    }
}
