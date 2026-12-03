package com.example.powerofhabit.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.powerofhabit.MainActivity
import com.example.powerofhabit.R
import com.example.powerofhabit.data.DataRepository
import com.example.powerofhabit.domain.RecordOutcome
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

/**
 * «오늘 목록» 4×2 위젯(2026-12-01): 오늘 할 습관을 위젯 하나에 줄로 보여 준다 — 1×1을 여러 개 놓는 대신.
 * - 오늘 할 습관 = 앱 메인 목록과 같은 전체 습관 · 같은 순서(앱 메인도 주기로 거르지 않는다). 설정 화면 없음.
 * - 체크형 줄 누름 = 앱을 열지 않고 완료/해제([ToggleCheckAction] · 1×1과 같은 규칙) · 수치형 줄 누름 = 투명 입력 창([ValueInputActivity]).
 * - 상태는 모양 + 색을 함께 쓴다: 완료 ✓(습관색) · 기준미달 작은 점(어두운 습관색) · 미완료 빈 고리(회색) · 건너뜀 «–». 줄은 모두 같은 높이.
 * - 줄이 칸보다 많으면 위젯 안에서 스크롤(LazyColumn). 색은 [HabitWidgets.Colors](시스템 낮/밤).
 */
class TodayListGlanceWidget : GlanceAppWidget() {

    /** DB는 provideContent 안에서 Flow로 읽는다 — 까닭은 [CheckGlanceWidget.provideGlance]. */
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = context.widgetRepository()
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        provideContent {
            ProvideWidgetStyle {
                val data by remember { todayData(repo) }.collectAsState(initial = null)
                val loaded = data
                if (loaded == null) {
                    Box(modifier = HabitWidgets.backgroundModifier(context, GlanceModifier.fillMaxSize())) {}
                } else {
                    TodayListContent(loaded, appWidgetId)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun todayData(repo: DataRepository): Flow<TodayListModel.Day> =
        HabitWidgets.todayFlow().flatMapLatest { day ->
            val date = day.toString()
            combine(repo.getAllHabits(), repo.getRecordsForDate(date)) { habits, records ->
                TodayListModel.build(date, habits, records)
            }
        }
}

class TodayListWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayListGlanceWidget()
}

/** 줄 높이(모든 줄 같음). */
private val RowHeight = 40.dp

@Composable
private fun TodayListContent(day: TodayListModel.Day, appWidgetId: Int) {
    val context = LocalContext.current
    val openApp = actionStartActivity(
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    )
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .then(HabitWidgets.backgroundModifier(context))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // 머리 줄: «오늘» + 완료 수. 누르면 앱.
        Row(
            modifier = GlanceModifier.fillMaxWidth().height(24.dp).clickable(openApp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "오늘",
                style = TextStyle(color = HabitWidgets.Colors.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            // n/m: 건너뜀은 분자 · 분모 모두에서 뺀다(TodayListModel.Day 주석). 모두 건너뜀이면 숫자를 쓰지 않는다.
            if (day.countedTotal > 0) {
                Text(
                    text = "${day.doneCount}/${day.countedTotal}",
                    style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    modifier = GlanceModifier.semantics { contentDescription = "${day.countedTotal}개 중 ${day.doneCount}개 완료" }
                )
            }
        }
        // 머리 줄과 목록 사이 경계 — 스크롤한 첫 줄이 머리 줄에 붙어 보이지 않게(2026-12-01 다크 캡처 16번)
        Spacer(modifier = GlanceModifier.height(4.dp))
        Box(modifier = GlanceModifier.fillMaxWidth().height(1.dp).background(HabitWidgets.Colors.inkDisabled)) {}
        Spacer(modifier = GlanceModifier.height(2.dp))
        if (day.rows.isEmpty()) {
            Box(modifier = GlanceModifier.fillMaxSize().clickable(openApp), contentAlignment = Alignment.Center) {
                Text(
                    text = "습관 없음",
                    style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(day.rows, itemId = { it.habit.habitId.toLong() }) { row ->
                    TodayRow(context, row, day.date, appWidgetId)
                }
            }
        }
    }
}

@Composable
private fun TodayRow(context: Context, row: TodayListModel.Row, renderedDate: String, appWidgetId: Int) {
    val habit = row.habit
    val accent = HabitWidgets.parseThemeColor(context, habit.themeColor, LocalWidgetStyle.current.mode)
    val action = if (row.isValue) {
        actionStartActivity(HabitWidgets.valueInputIntent(context, habit.habitId, renderedDate, appWidgetId))
    } else {
        actionRunCallback<ToggleCheckAction>(
            actionParametersOf(ToggleCheckAction.HabitIdKey to habit.habitId, ToggleCheckAction.DateKey to renderedDate)
        )
    }
    Row(
        modifier = GlanceModifier.fillMaxWidth().height(RowHeight).clickable(action),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 상태 표시(모양 + 색)
        Box(modifier = GlanceModifier.size(24.dp), contentAlignment = Alignment.Center) {
            when (row.outcome) {
                RecordOutcome.SUCCESS -> Image(
                    provider = ImageProvider(R.drawable.ic_widget_check),
                    contentDescription = "완료",
                    colorFilter = ColorFilter.tint(HabitWidgets.Colors.accent(accent)),
                    modifier = GlanceModifier.size(22.dp)
                )
                RecordOutcome.SKIPPED -> Text(
                    text = "–",
                    style = TextStyle(color = HabitWidgets.Colors.skip, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    maxLines = 1,
                    // 화면 읽기가 «줄표»가 아니라 뜻을 읽게(다른 표시의 contentDescription과 같은 낱말 무리)
                    modifier = GlanceModifier.semantics { contentDescription = "건너뜀" }
                )
                // 기준미달(수치형): 작은 채운 점 — 빈 고리(미완료)와 모양이 다르다
                RecordOutcome.PARTIAL -> Image(
                    provider = ImageProvider(R.drawable.widget_dot),
                    contentDescription = "기준미달",
                    colorFilter = ColorFilter.tint(HabitWidgets.Colors.partial(accent)),
                    modifier = GlanceModifier.size(10.dp)
                )
                else -> Image(
                    provider = ImageProvider(R.drawable.widget_ring),
                    contentDescription = "미완료",
                    colorFilter = ColorFilter.tint(HabitWidgets.Colors.inkDisabled),
                    modifier = GlanceModifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Text(
            text = habit.title,
            style = TextStyle(color = HabitWidgets.Colors.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
        val valueText = row.valueText
        if (valueText != null) {
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = valueText,
                style = TextStyle(
                    color = when (row.outcome) {
                        RecordOutcome.SUCCESS -> HabitWidgets.Colors.accent(accent)
                        RecordOutcome.PARTIAL -> HabitWidgets.Colors.partial(accent)
                        else -> HabitWidgets.Colors.inkMuted
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = row.valueSpoken?.let { spoken -> GlanceModifier.semantics { contentDescription = spoken } } ?: GlanceModifier
            )
        }
    }
}
