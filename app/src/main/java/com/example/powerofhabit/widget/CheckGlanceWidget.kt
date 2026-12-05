package com.example.powerofhabit.widget

import android.content.Context
import android.os.Build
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
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.powerofhabit.R
import com.example.powerofhabit.data.DataRepository
import com.example.powerofhabit.data.RecordSideEffects
import com.example.powerofhabit.domain.RecordOutcome
import com.example.powerofhabit.domain.RecordOutcomes
import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import com.example.powerofhabit.domain.stats.HabitStatsCalculator
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

/**
 * 1x1 체크 위젯 (PRD §4-1): 반투명 사각형(시스템 낮 = 옅음 · 밤 = 어두움, [WidgetPalette]) 위에 마크 하나.
 * 체크형은 탭으로 오늘 기록 토글(메인 화면 셀과 동일 규칙: 없음→완료, 완료→실패, 실패/건너뜀→완료),
 * 수치형은 값+단위를 보여주고 탭하면 투명 입력 액티비티([ValueInputActivity])에서 값만 넣는다. 습관이 없으면 탭으로 다시 고른다.
 * 성공한 날은 타일 전체를 습관색으로 채운다(API 31+).
 */
class CheckGlanceWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    /**
     * 습관 선택(Glance 상태)과 DB는 반드시 provideContent **안에서** 읽는다.
     * provideContent 앞의 코드는 세션마다 한 번만 돈다 — 위젯을 놓는 순간 시작된 세션이 살아 있는 동안
     * 설정 화면이 습관을 골라도 «습관 선택»이 남던 문제(2026-12-01 릴리스 빌드 에뮬레이터에서 확인)를 막는다.
     */
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = context.widgetRepository()
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        provideContent {
            ProvideWidgetStyle {
                val habitId = currentState(HabitWidgets.HABIT_ID)
                val data by remember(habitId) { checkData(repo, habitId) }.collectAsState(initial = null)
                val loaded = data
                if (loaded == null) {
                    // 첫 읽기 전 한 프레임 — 빈 타일(로딩 고리 아님)
                    Box(modifier = HabitWidgets.backgroundModifier(context, GlanceModifier.fillMaxSize())) {}
                } else {
                    CheckContent(loaded.habit, loaded.record, loaded.date, loaded.score, appWidgetId)
                }
            }
        }
    }

    /** [score] = 앱 상세 · 홈 고리와 같은 함수([HabitStatsCalculator.compute])의 오늘 점수(0..100). */
    private data class CheckData(val habit: HabitEntity?, val record: HabitRecordEntity?, val date: String, val score: Float = 0f)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun checkData(repo: DataRepository, habitId: Int?): Flow<CheckData> =
        HabitWidgets.todayFlow().flatMapLatest { day ->
            val date = day.toString()
            if (habitId == null) {
                flowOf(CheckData(null, null, date))
            } else {
                // 점수 고리(레퍼런스와 같은 «체크 둘레 점수»)는 전체 기록이 있어야 앱과 같은 값이 나온다.
                combine(repo.getHabitById(habitId), repo.getRecordsForHabit(habitId)) { habit, records ->
                    val score = habit?.let { HabitStatsCalculator.compute(it, records, day).latestScore } ?: 0f
                    CheckData(habit, records.firstOrNull { it.date == date }, date, score)
                }
            }
        }
}

class CheckWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CheckGlanceWidget()
}

@Composable
private fun CheckContent(habit: HabitEntity?, record: HabitRecordEntity?, renderedDate: String, score: Float, appWidgetId: Int) {
    val context = LocalContext.current
    val base = GlanceModifier
        .fillMaxSize()
        .then(HabitWidgets.backgroundModifier(context))
        .padding(6.dp)

    if (habit == null) {
        Box(
            modifier = base.clickable(actionStartActivity(HabitWidgets.reconfigureIntent(context, appWidgetId))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "습관 선택",
                style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 11.sp, textAlign = TextAlign.Center)
            )
        }
        return
    }

    val accent = HabitWidgets.parseThemeColor(context, habit.themeColor, LocalWidgetStyle.current.mode)
    // 표시 상태는 값·목표로 판정(결정 기록 2026-09-05 결정 1). status는 캐시.
    val outcome = RecordOutcomes.of(habit.habitType, record?.status, record?.inputValue, habit.targetValue, habit.targetType)
    val completed = outcome == RecordOutcome.SUCCESS
    val isValue = habit.habitType == "VALUE"
    val action = if (isValue) {
        // 수치형: 앱을 열지 않고 투명 입력 액티비티에서 값만 넣는다 (결정 기록 2026-09-05 결정 2)
        actionStartActivity(HabitWidgets.valueInputIntent(context, habit.habitId, renderedDate, appWidgetId))
    } else {
        actionRunCallback<ToggleCheckAction>(
            actionParametersOf(ToggleCheckAction.HabitIdKey to habit.habitId, ToggleCheckAction.DateKey to renderedDate)
        )
    }

    // 레퍼런스 앱처럼 성공한 날은 타일 전체를 습관색으로 채운다(API 31+에서 둥근 모서리 배경 가능). 그 위 잉크는 onAccent.
    val fillTile = completed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val onTile = HabitWidgets.Colors.onAccent(accent)
    val accentInk = HabitWidgets.Colors.accent(accent) // 낮: 옅은 바탕 대비 보정 · 밤: 원색
    val tileModifier = if (fillTile) {
        GlanceModifier.fillMaxSize().background(HabitWidgets.Colors.fill(accent)).cornerRadius(20.dp).padding(6.dp)
    } else base

    Box(modifier = tileModifier.clickable(action), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          ScoreRing(score = score, ringColor = if (fillTile) onTile else accentInk, trackColor = if (fillTile) HabitWidgets.Colors.onAccentTrack(accent) else HabitWidgets.Colors.dotEmpty) {
            if (isValue) {
                val value = record?.inputValue
                val valueText = when {
                    // 이하 목표는 "기록한 0(성공)"과 "안 적음(미수행)"이 달라야 하므로 미기록은 대시
                    value == null -> if (RecordOutcomes.isAtMost(habit.targetType)) "–" else "0"
                    else -> RecordOutcomes.formatNumber(value)
                }
                // 3상태: 성공 = 습관색(채운 타일에서는 onAccent) / 기준미달 = 어두운 습관색 / 미수행(0·없음) = 비활성
                val color = when (outcome) {
                    RecordOutcome.SUCCESS -> if (fillTile) onTile else accentInk
                    RecordOutcome.PARTIAL -> HabitWidgets.Colors.partial(accent)
                    else -> HabitWidgets.Colors.inkDisabled
                }
                // 고리 안은 좁아 숫자만 — 단위는 읽기 이름에 남긴다.
                Text(
                    text = valueText,
                    style = TextStyle(color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    maxLines = 1,
                    modifier = GlanceModifier.semantics { contentDescription = valueText + (habit.unit?.let { " $it" } ?: "") }
                )
            } else if (outcome == RecordOutcome.SKIPPED) {
                Text(
                    text = "–",
                    style = TextStyle(color = HabitWidgets.Colors.skip, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                    maxLines = 1
                )
            } else {
                Image(
                    provider = ImageProvider(if (completed) R.drawable.ic_widget_check else R.drawable.ic_widget_close),
                    contentDescription = if (completed) "완료" else "미완료",
                    colorFilter = ColorFilter.tint(if (completed) (if (fillTile) onTile else accentInk) else HabitWidgets.Colors.inkDisabled),
                    modifier = GlanceModifier.size(22.dp)
                )
            }
          }
            Spacer(modifier = GlanceModifier.height(3.dp))
            Text(
                text = habit.title,
                style = TextStyle(
                    color = when (outcome) {
                        RecordOutcome.SUCCESS -> if (fillTile) onTile else accentInk
                        RecordOutcome.PARTIAL -> HabitWidgets.Colors.partial(accent)
                        else -> HabitWidgets.Colors.inkMuted
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * 오늘 기록 토글. DAO 트랜잭션으로 처리해 연타해도 같은 날 행이 두 개 생기지 않는다.
 * 위젯이 그려진 날짜와 오늘이 다르면(자정 넘김) 기록하지 않고 다시 그리기만 한다 — 어제 상태를 보고 오늘을 잘못 찍는 것을 막는다.
 */
class ToggleCheckAction : ActionCallback {

    companion object {
        val HabitIdKey = ActionParameters.Key<Int>("habit_id")
        val DateKey = ActionParameters.Key<String>("rendered_date")
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val habitId = parameters[HabitIdKey] ?: return
        val today = LocalDate.now().toString()
        if (parameters[DateKey] != today) {
            HabitWidgets.updateAll(context)
            return
        }
        val repo = context.widgetRepository()
        repo.toggleCompletion(habitId, today)
        RecordSideEffects.afterRecordChange(context, repo, habitId)
        HabitWidgets.updateAll(context)
    }
}

/** 점수 고리 크기 · 굵기. 고리 비트맵은 흰색이고 색은 tint로 입힌다([WidgetBitmaps]). */
private const val RING_DP = 42
private const val RING_STROKE_DP = 3.5f

/**
 * 레퍼런스 1×1 체크처럼 표시 둘레에 습관 점수 고리를 두른다. 점수는 앱 상세 «점수»(도넛)와 같은 값(조건 9).
 * 읽기 이름 «점수 N점»으로 화면 읽기 · 자동 대조(uiautomator)가 값을 본다.
 */
@Composable
private fun ScoreRing(score: Float, ringColor: ColorProvider, trackColor: ColorProvider, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val sizePx = (RING_DP * density).toInt()
    val strokePx = RING_STROKE_DP * density
    val fraction = scoreToFraction(score)
    val points = scoreLabel(score)
    Box(modifier = GlanceModifier.size(RING_DP.dp), contentAlignment = Alignment.Center) {
        Image(
            provider = ImageProvider(WidgetBitmaps.ring(sizePx, strokePx, 1f)),
            contentDescription = null,
            colorFilter = ColorFilter.tint(trackColor),
            modifier = GlanceModifier.size(RING_DP.dp)
        )
        if (fraction > 0f) {
            Image(
                provider = ImageProvider(WidgetBitmaps.ring(sizePx, strokePx, fraction)),
                contentDescription = "점수 ${points}점",
                colorFilter = ColorFilter.tint(ringColor),
                modifier = GlanceModifier.size(RING_DP.dp)
            )
        } else {
            Box(modifier = GlanceModifier.size(1.dp).semantics { contentDescription = "점수 ${points}점" }) {}
        }
        content()
    }
}

/** 고리 채움(0..1). 홈 목록 고리(`scoreToRingProgress`)와 같은 규칙. */
internal fun scoreToFraction(score: Float): Float = if (score.isNaN()) 0f else (score / 100f).coerceIn(0f, 1f)

/** 앱 상세 도넛의 «N점»과 같은 정수(소수 버림 · `Float.toInt()`). */
internal fun scoreLabel(score: Float): Int = if (score.isNaN()) 0 else score.toInt()
