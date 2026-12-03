package com.example.powerofhabit.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.powerofhabit.R
import com.example.powerofhabit.data.DataRepository
import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.domain.RecordOutcomes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import java.time.YearMonth

/**
 * 2x2 캘린더 글랜스 위젯 (PRD §1.1.4): 텍스트 없이 이번 달 격자와 테마 컬러 점만.
 * 완료 = 액센트 큰 점, 실패 = 작은 적색 점, 건너뜀 = 작은 회색 점, 기록 없음 = 희미한 점, 오늘 = 링. 탭하면 상세 화면.
 */
class CalendarGlanceWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    /** 상태 · DB는 provideContent 안에서 읽는다 — 까닭은 [CheckGlanceWidget.provideGlance]. */
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = context.widgetRepository()
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        provideContent {
            ProvideWidgetStyle {
                val habitId = currentState(HabitWidgets.HABIT_ID)
                val data by remember(habitId) { calendarData(repo, habitId) }.collectAsState(initial = null)
                val loaded = data
                if (loaded == null) {
                    Box(modifier = HabitWidgets.backgroundModifier(context, GlanceModifier.fillMaxSize())) {}
                } else {
                    CalendarContent(loaded.habit, loaded.month, loaded.grid, loaded.today, appWidgetId)
                }
            }
        }
    }

    private data class CalendarData(val habit: HabitEntity?, val month: YearMonth, val grid: List<List<CalendarCell?>>, val today: LocalDate)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun calendarData(repo: DataRepository, habitId: Int?): Flow<CalendarData> =
        HabitWidgets.todayFlow().flatMapLatest { today ->
            val month = YearMonth.from(today)
            if (habitId == null) {
                flowOf(CalendarData(null, month, WidgetCalendarModel.monthGrid(month, emptyMap()), today))
            } else {
                // 이번 달 범위만 읽는다(전체 이력 파싱 방지).
                combine(
                    repo.getHabitById(habitId),
                    repo.getRecordsForHabitBetween(habitId, month.atDay(1).toString(), month.atEndOfMonth().toString())
                ) { habit, records ->
                    val statusByDate = habit?.let { h ->
                        WidgetCalendarModel.statusByDate(
                            records.map { it.date to RecordOutcomes.of(h.habitType, it.status, it.inputValue, h.targetValue, h.targetType).name }
                        )
                    }.orEmpty()
                    CalendarData(habit, month, WidgetCalendarModel.monthGrid(month, statusByDate), today)
                }
            }
        }
}

class CalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarGlanceWidget()
}

@Composable
private fun CalendarContent(habit: HabitEntity?, month: YearMonth, grid: List<List<CalendarCell?>>, today: LocalDate, appWidgetId: Int) {
    val context = LocalContext.current
    val base = GlanceModifier
        .fillMaxSize()
        .then(HabitWidgets.backgroundModifier(context))
        .padding(horizontal = 10.dp, vertical = 8.dp)

    if (habit == null) {
        Box(
            modifier = base.clickable(actionStartActivity(HabitWidgets.reconfigureIntent(context, appWidgetId))),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "습관 선택", style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 12.sp))
        }
        return
    }

    val accent = HabitWidgets.parseThemeColor(context, habit.themeColor, LocalWidgetStyle.current.mode)
    Column(modifier = base.clickable(actionStartActivity(HabitWidgets.openHabitIntent(context, habit.habitId)))) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = habit.title,
                style = TextStyle(color = HabitWidgets.Colors.accent(accent), fontSize = 11.sp, fontWeight = FontWeight.Medium),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(
                text = "${month.monthValue}월",
                style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 10.sp),
                maxLines = 1
            )
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        grid.forEach { week ->
            Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                week.forEach { cell ->
                    Box(
                        modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (cell != null) {
                            val isToday = month.atDay(cell.day) == today
                            val (color, dotSize) = dotStyle(cell.status, accent)
                            val ring = isToday && cell.status != "SUCCESS"
                            Image(
                                provider = ImageProvider(if (ring) R.drawable.widget_ring else R.drawable.widget_dot),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(if (ring) HabitWidgets.Colors.accent(accent) else color),
                                modifier = GlanceModifier.size(if (isToday) 9.dp else dotSize)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** status = RecordOutcome 이름. 성공 큰 습관색 / 기준미달 중간 어두운 습관색 / 미수행(기록 있음) 작은 적색 / 건너뜀 작은 회색 / 기록 없음 희미 */
@Composable
private fun dotStyle(status: String?, accent: Color): Pair<ColorProvider, Dp> = when (status) {
    "SUCCESS" -> HabitWidgets.Colors.accent(accent) to 9.dp
    "PARTIAL" -> HabitWidgets.Colors.partial(accent) to 7.dp
    "NONE" -> HabitWidgets.Colors.fail to 5.dp
    "SKIPPED" -> HabitWidgets.Colors.skip to 5.dp
    else -> HabitWidgets.Colors.dotEmpty to 3.dp
}
