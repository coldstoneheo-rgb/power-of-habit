package com.example.powerofhabit.widget

import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import com.example.powerofhabit.domain.RecordOutcome
import com.example.powerofhabit.domain.RecordOutcomes

/** «오늘 목록» 위젯의 줄 모델(순수 · 단위 시험 대상). 판정은 다른 렌더러와 같은 [RecordOutcomes.of]. */
object TodayListModel {

    /**
     * [valueText] = 줄 오른쪽 값(수치형만 · 건너뜀 줄은 없음 — 머리 «–»와 값 «–»가 한 줄에 겹치지 않게).
     * [valueSpoken] = 값이 «–»(이하 목표 미기록)일 때 화면 읽기가 읽을 말. 그 밖에는 null(보이는 글자를 그대로 읽는다).
     */
    data class Row(
        val habit: HabitEntity,
        val outcome: RecordOutcome,
        val isValue: Boolean,
        val valueText: String?,
        val valueSpoken: String? = null
    )

    /**
     * 머리 줄 «n/m»: n = 완료 · m = 오늘 판정 대상. 건너뜀은 분자에도 분모에도 넣지 않는다 —
     * 앱 통계와 같은 규칙(`HabitStatsCalculator.evaluatePeriod`: 건너뜀만 있는 날은 성공도 실패도 아닌 NEUTRAL).
     * 앱 메인 화면에는 하루 완료 수 표시가 없어 이 규칙을 기준으로 삼는다.
     */
    data class Day(val date: String, val rows: List<Row>) {
        val doneCount: Int get() = rows.count { it.outcome == RecordOutcome.SUCCESS }
        val countedTotal: Int get() = rows.count { it.outcome != RecordOutcome.SKIPPED }
    }

    /** 줄 순서. 기본은 앱 메인과 같은 순서. [PENDING_FIRST] = 안 한 것 먼저(완료 · 건너뜀은 아래로, 같은 무리 안은 앱 순서). */
    enum class Order { APP, PENDING_FIRST }

    /** 위젯이 쓰는 줄 순서 — 바꾸려면 이 한 줄만 고친다(LC 가정: 앱 순서 · 사용자 확인 목록). */
    val DEFAULT_ORDER = Order.APP

    /** 기록은 [date] 것만 쓴다. 순서는 [order](기본 = 앱 메인 목록과 같은 순서). */
    fun build(date: String, habits: List<HabitEntity>, records: List<HabitRecordEntity>, order: Order = DEFAULT_ORDER): Day {
        val byHabit = records.filter { it.date == date }.associateBy { it.habitId }
        val rows = habits.map { h ->
            val r = byHabit[h.habitId]
            val isValue = h.habitType == "VALUE"
            val outcome = RecordOutcomes.of(h.habitType, r?.status, r?.inputValue, h.targetValue, h.targetType)
            val showValue = isValue && outcome != RecordOutcome.SKIPPED
            val missingDash = showValue && r?.inputValue == null && RecordOutcomes.isAtMost(h.targetType)
            Row(
                habit = h,
                outcome = outcome,
                isValue = isValue,
                valueText = if (showValue) valueText(h, r?.inputValue) else null,
                valueSpoken = if (missingDash) "아직 값 없음" else null
            )
        }
        val ordered = when (order) {
            Order.APP -> rows
            // sortedBy는 안정 정렬 — 같은 무리 안에서는 앱 순서가 남는다
            Order.PENDING_FIRST -> rows.sortedBy { it.outcome == RecordOutcome.SUCCESS || it.outcome == RecordOutcome.SKIPPED }
        }
        return Day(date, ordered)
    }

    /** 1×1과 같은 표기: 미기록은 이하 목표면 «–»(기록한 0과 구분), 아니면 «0». 단위가 있으면 뒤에 붙인다. */
    fun valueText(habit: HabitEntity, value: Float?): String {
        val v = when {
            value == null -> if (RecordOutcomes.isAtMost(habit.targetType)) "–" else "0"
            else -> RecordOutcomes.formatNumber(value)
        }
        return v + (habit.unit?.takeIf { it.isNotBlank() }?.let { " $it" } ?: "")
    }
}
