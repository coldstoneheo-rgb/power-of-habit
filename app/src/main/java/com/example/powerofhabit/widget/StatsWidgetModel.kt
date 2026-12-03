package com.example.powerofhabit.widget

import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import com.example.powerofhabit.domain.RecordOutcomes
import com.example.powerofhabit.domain.stats.HabitStatsCalculator
import java.time.LocalDate

/**
 * 레퍼런스 6종 가운데 «습관 하나의 통계»를 보여 주는 홈 위젯들(이력 · 연속 · 목표 · 빈도 · 점수)의 공통 정의.
 * 계산은 앱 상세 화면과 같은 함수(HabitStatsCalculator · RecordOutcomes)를 쓰고, 여기에는 위젯 모양에 맞춘 순수 변환만 둔다.
 * 설계: docs/WIDGET-DESIGN-2026-12.md.
 */
enum class StatsKind(val label: String) {
    HISTORY("이력"),
    STREAK("연속"),
    TARGET("목표"),
    FREQUENCY("빈도"),
    SCORE("점수");

    /** 위젯 설정에서 고를 수 있는 습관 유형(레퍼런스와 같게: 연속 = 체크형만 · 목표 = 수치형만). */
    fun accepts(habitType: String): Boolean = when (this) {
        STREAK -> habitType != "VALUE"
        TARGET -> habitType == "VALUE"
        else -> true
    }

    /** 고를 습관이 없을 때 설정 화면 안내. */
    val emptyHint: String
        get() = when (this) {
            STREAK -> "체크형 습관이 없습니다. 연속 위젯은 체크형 습관만 보여 줍니다."
            TARGET -> "수치형 습관이 없습니다. 목표 위젯은 수치형 습관만 보여 줍니다."
            else -> "등록된 습관이 없습니다. 앱에서 먼저 습관을 추가하세요."
        }
}

object StatsWidgetModel {

    /**
     * 이력 격자: [weeks]개 주(열 · 왼쪽 = 오래됨) × 7일(행 · 일요일 = 0 — 앱 상세 «빈도 히트맵»과 같은 배치).
     * 칸 값 = RecordOutcome 이름(SUCCESS · PARTIAL · NONE · SKIPPED) · 기록 없음 = "" · 오늘 뒤 = null(그리지 않음).
     */
    fun historyGrid(habit: HabitEntity, records: List<HabitRecordEntity>, today: LocalDate, weeks: Int): List<List<String?>> {
        val byDate = records.associateBy { it.date }
        val thisWeekStart = today.minusDays((today.dayOfWeek.value % 7).toLong())
        val firstWeekStart = thisWeekStart.minusWeeks((weeks - 1).toLong())
        return List(weeks) { w ->
            List(7) { d ->
                val date = firstWeekStart.plusWeeks(w.toLong()).plusDays(d.toLong())
                if (date.isAfter(today)) null
                else byDate[date.toString()]?.let {
                    RecordOutcomes.of(habit.habitType, it.status, it.inputValue, habit.targetValue, habit.targetType).name
                } ?: ""
            }
        }
    }

    data class Streak(val current: Int, val best: Int, val unit: String) {
        /** 현재 막대 = 현재 / 최고(앱 상세 StreakBar와 같은 비율). */
        val currentFraction: Float get() = if (best > 0) current.toFloat() / best else 0f
    }

    /** 연속: 앱 상세와 같은 계산(빈도 인지 · 단위 = 일/주/달 등 HabitStats.streakUnit). */
    fun streak(habit: HabitEntity, records: List<HabitRecordEntity>, today: LocalDate): Streak {
        val st = HabitStatsCalculator.compute(habit, records, today)
        return Streak(st.currentStreak, st.maxStreak, st.streakUnit)
    }

    data class Target(
        val todayText: String,
        val todayFraction: Float,
        val periodLabel: String,
        val periodText: String,
        val periodFraction: Float,
        val monthFraction: Float
    )

    /**
     * 목표: 오늘 값/목표(이하 목표는 «값 ≤ 목표»면 가득) · 이번 기간 n/m회 · 이번 달 달성률 — 앱 상세 «목표 달성» 카드와 같은 계산.
     */
    fun target(habit: HabitEntity, records: List<HabitRecordEntity>, today: LocalDate): Target {
        val st = HabitStatsCalculator.compute(habit, records, today)
        val rec = records.firstOrNull { it.date == today.toString() }
        val value = rec?.inputValue
        val goal = habit.targetValue
        val unit = habit.unit?.let { " $it" } ?: ""
        val v = value?.let { RecordOutcomes.formatNumber(it) } ?: "–"
        val todayText = if (goal != null) "$v / ${RecordOutcomes.formatNumber(goal)}$unit" else "$v$unit"
        val todayFraction = when {
            value == null || goal == null -> 0f
            RecordOutcomes.isAtMost(habit.targetType) -> if (value <= goal) 1f else (goal / value).coerceIn(0f, 1f)
            goal <= 0f -> 1f
            else -> (value / goal).coerceIn(0f, 1f)
        }
        val p = st.currentPeriod
        return Target(todayText, todayFraction, p.label, "${p.completed}/${p.required}회", p.fraction, st.monthProgress.coerceIn(0f, 1f))
    }

    /**
     * 빈도 격자: 요일(행 · 일요일 = 0) × 달(열 · 왼쪽 = 오래됨)의 «해낸 날»(RecordOutcome SUCCESS) 수.
     * [years]: 그 열 아래에 적을 해(1월 열만 «2026년» · 나머지는 null) — 레퍼런스처럼 해가 바뀌는 곳만 표시.
     */
    data class Frequency(val counts: List<List<Int>>, val monthLabels: List<String>, val years: List<String?>)

    /** 빈도: [today]가 든 달을 마지막 열로 [months]개 달(홈 위젯 · 6 / 12 / 18달). */
    fun frequency(habit: HabitEntity, records: List<HabitRecordEntity>, today: LocalDate, months: Int): Frequency =
        frequencyFrom(habit, records, java.time.YearMonth.from(today).minusMonths((months - 1).toLong()), months, today)

    /** 빈도: [year]의 1 ~ 12월(앱 상세 «연간 빈도» · 오지 않은 달은 0). */
    fun frequencyYear(habit: HabitEntity, records: List<HabitRecordEntity>, year: Int, today: LocalDate): Frequency =
        frequencyFrom(habit, records, java.time.YearMonth.of(year, 1), 12, today)

    /** 두 화면이 같이 쓰는 집계 — [first] 달부터 [months]개 달, [today] 뒤 기록은 세지 않는다. */
    fun frequencyFrom(habit: HabitEntity, records: List<HabitRecordEntity>, first: java.time.YearMonth, months: Int, today: LocalDate): Frequency {
        val counts = List(7) { IntArray(months) }
        for (r in records) {
            val d = runCatching { LocalDate.parse(r.date) }.getOrNull() ?: continue
            if (d.isAfter(today)) continue
            val m = java.time.temporal.ChronoUnit.MONTHS.between(first, java.time.YearMonth.from(d)).toInt()
            if (m !in 0 until months) continue
            if (RecordOutcomes.of(habit.habitType, r.status, r.inputValue, habit.targetValue, habit.targetType) == com.example.powerofhabit.domain.RecordOutcome.SUCCESS) {
                counts[d.dayOfWeek.value % 7][m]++
            }
        }
        val ms = List(months) { first.plusMonths(it.toLong()) }
        return Frequency(
            counts.map { it.toList() },
            ms.map { "${it.monthValue}월" },
            ms.map { if (it.monthValue == 1) "${it.year}년" else null }
        )
    }

    /**
     * 위젯 가로 폭(dp) → 보여 줄 달 수. 레퍼런스: 2칸 폭 = 6달 · 한 칸 넓히면 12달 · 더 넓히면 18달(높이와 무관).
     * 경계는 런처 칸 폭 어림(Pixel 8 2칸 ≈ 172dp · 3칸 ≈ 260dp · 4칸 ≈ 350dp)의 중간값.
     */
    fun frequencyMonthsFor(widthDp: Float): Int = when {
        widthDp < 215f -> 6
        widthDp < 305f -> 12
        else -> 18
    }

    data class Score(val values: List<Float>, val latest: Int)

    /** 점수: 최근 [days]일의 일별 점수(앱 «점수 추이»와 같은 dailyScores)와 지금 점수(상세 도넛 «N점»과 같은 toInt). */
    fun score(habit: HabitEntity, records: List<HabitRecordEntity>, today: LocalDate, days: Int): Score {
        val st = HabitStatsCalculator.compute(habit, records, today)
        val values = st.dailyScores.sortedBy { it.first }.takeLast(days).map { it.second }
        return Score(values, scoreLabel(st.latestScore))
    }
}
