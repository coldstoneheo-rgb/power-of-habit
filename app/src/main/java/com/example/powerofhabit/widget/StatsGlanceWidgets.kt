package com.example.powerofhabit.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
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
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.color.ColorProvider as DayNight
import com.example.powerofhabit.ui.theme.HeatmapRamp
import com.example.powerofhabit.R
import com.example.powerofhabit.data.DataRepository
import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.HabitRecordEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

/** 통계 위젯이 그릴 재료: 습관 · 그 습관의 전체 기록 · 오늘. */
data class StatsData(val habit: HabitEntity?, val records: List<HabitRecordEntity>, val today: LocalDate)

/**
 * 레퍼런스 6종 가운데 습관 하나의 통계 위젯 공통 틀(이력 · 연속 · 목표 · 빈도 · 점수).
 * - 습관 선택(Glance 상태)과 DB는 provideContent **안에서** 읽는다(까닭은 [CheckGlanceWidget.provideGlance]).
 * - 바탕 = [HabitWidgets.backgroundModifier](시스템 낮/밤 · 불투명도 설정).
 * - 탭 = 그 습관 상세. 습관이 없거나 이 종이 받지 않는 유형이면 «습관 선택»(탭 = 다시 고르기).
 */
abstract class StatsGlanceWidget(val kind: StatsKind) : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = context.widgetRepository()
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        provideContent {
            ProvideWidgetStyle {
                val habitId = currentState(HabitWidgets.HABIT_ID)
                val data by remember(habitId) { statsData(repo, habitId) }.collectAsState(initial = null)
                val loaded = data
                if (loaded == null) {
                    Box(modifier = HabitWidgets.backgroundModifier(context, GlanceModifier.fillMaxSize())) {}
                } else {
                    StatsFrame(kind, loaded, appWidgetId) { habit, accent -> Body(loaded, habit, accent) }
                }
            }
        }
    }

    /** 머리 줄 아래 본문. [habit]은 이 종이 받는 유형으로 걸러진 뒤다. */
    @Composable
    abstract fun Body(data: StatsData, habit: HabitEntity, accent: Color)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun statsData(repo: DataRepository, habitId: Int?): Flow<StatsData> =
        HabitWidgets.todayFlow().flatMapLatest { today ->
            if (habitId == null) flowOf(StatsData(null, emptyList(), today))
            else combine(repo.getHabitById(habitId), repo.getRecordsForHabit(habitId)) { habit, records ->
                StatsData(habit, records, today)
            }
        }
}

@Composable
private fun StatsFrame(kind: StatsKind, data: StatsData, appWidgetId: Int, body: @Composable (HabitEntity, Color) -> Unit) {
    val context = LocalContext.current
    val base = HabitWidgets.backgroundModifier(context, GlanceModifier.fillMaxSize())
        .padding(horizontal = 10.dp, vertical = 8.dp)
    val habit = data.habit
    if (habit == null || !kind.accepts(habit.habitType)) {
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
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
            Text(text = kind.label, style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 10.sp), maxLines = 1)
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        body(habit, accent)
    }
}

/** 칸 색: 성공 = 습관색 · 기준미달 = 어두운 습관색 · 건너뜀 = 회색 · 미수행/기록 없음 = 희미. */
@Composable
private fun cellColor(status: String, accent: Color): ColorProvider = when (status) {
    "SUCCESS" -> HabitWidgets.Colors.face(accent) // 칸 = 면 → 밤 원색(밤 보정은 선 · 점 · 글자에만)
    "PARTIAL" -> HabitWidgets.Colors.partial(accent)
    "SKIPPED" -> HabitWidgets.Colors.skip
    else -> HabitWidgets.Colors.dotEmpty
}

// ───────────────────────── ② 이력 ─────────────────────────

/**
 * 레퍼런스 «이력»: 최근 주들을 열로, 요일을 행으로 놓은 칸 격자(앱 상세 «빈도 히트맵»의 위젯판).
 * 10주 = Glance Row/Column 자식 상한(10)과 같다 — 13주로 두었더니 앞(오래된) 10주만 그려졌다(2026-12-02 에뮬레이터).
 */
class HistoryGlanceWidget : StatsGlanceWidget(StatsKind.HISTORY) {
    @Composable
    override fun Body(data: StatsData, habit: HabitEntity, accent: Color) {
        val grid = StatsWidgetModel.historyGrid(habit, data.records, data.today, HISTORY_WEEKS)
        Row(modifier = GlanceModifier.fillMaxSize()) {
            grid.forEach { week ->
                Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
                    week.forEach { status ->
                        if (status == null) {
                            Spacer(modifier = GlanceModifier.defaultWeight().fillMaxWidth())
                        } else {
                            Image(
                                provider = ImageProvider(R.drawable.widget_cell),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                colorFilter = ColorFilter.tint(cellColor(status, accent)),
                                modifier = GlanceModifier.defaultWeight().fillMaxWidth().padding(1.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    companion object { const val HISTORY_WEEKS = 10 }
}

class HistoryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HistoryGlanceWidget()
}

/** 이름 · 값 한 줄 + 진행 막대(앱 상세 «연속» · «목표» 카드의 위젯판). */
@Composable
private fun StatBar(label: String, value: String, fraction: Float, color: ColorProvider) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 10.sp), maxLines = 1, modifier = GlanceModifier.defaultWeight())
            Text(text = value, style = TextStyle(color = HabitWidgets.Colors.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold), maxLines = 1)
        }
        Spacer(modifier = GlanceModifier.height(3.dp))
        LinearProgressIndicator(
            progress = fraction.coerceIn(0f, 1f),
            modifier = GlanceModifier.fillMaxWidth().height(6.dp),
            color = color,
            backgroundColor = HabitWidgets.Colors.dotEmpty
        )
    }
}

// ───────────────────────── ③ 연속 ─────────────────────────

/** 레퍼런스 «연속»(체크형만): 현재 연속 · 최고 연속 막대 — 앱 상세 «연속» 카드와 같은 값(HabitStatsCalculator). */
class StreakGlanceWidget : StatsGlanceWidget(StatsKind.STREAK) {
    @Composable
    override fun Body(data: StatsData, habit: HabitEntity, accent: Color) {
        val s = StatsWidgetModel.streak(habit, data.records, data.today)
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            StatBar("현재 연속", "${s.current}${s.unit}", s.currentFraction, HabitWidgets.Colors.partial(accent))
            Spacer(modifier = GlanceModifier.height(8.dp))
            StatBar("최고 연속", "${s.best}${s.unit}", if (s.best > 0) 1f else 0f, HabitWidgets.Colors.face(accent))
        }
    }
}

class StreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakGlanceWidget()
}

// ───────────────────────── ④ 목표 ─────────────────────────

/**
 * 레퍼런스 «목표»(수치형만): 오늘 값 / 목표와 기간 진행 막대 — 앱 상세 «목표 달성» 카드와 같은 값
 * (이번 달 달성률 = HabitStats.monthProgress · 이번 기간 = HabitStats.currentPeriod).
 */
class TargetGoalGlanceWidget : StatsGlanceWidget(StatsKind.TARGET) {
    @Composable
    override fun Body(data: StatsData, habit: HabitEntity, accent: Color) {
        val t = StatsWidgetModel.target(habit, data.records, data.today)
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            StatBar("오늘", t.todayText, t.todayFraction, HabitWidgets.Colors.face(accent))
            Spacer(modifier = GlanceModifier.height(6.dp))
            // 매일 습관은 «이번 기간» = 오늘이라 첫 줄과 겹친다 — 그때는 빼고 이번 달만.
            if (t.periodLabel != "오늘") {
                StatBar(t.periodLabel, t.periodText, t.periodFraction, HabitWidgets.Colors.face(accent))
                Spacer(modifier = GlanceModifier.height(6.dp))
            }
            StatBar("이번 달", "${(t.monthFraction * 100).toInt()}%", t.monthFraction, HabitWidgets.Colors.partial(accent))
        }
    }
}

class TargetGoalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TargetGoalGlanceWidget()
}

// ───────────────────────── ⑤ 빈도 ─────────────────────────

/**
 * 레퍼런스 «빈도»: 요일(행) × 달(열) 격자 — 칸 = 그 달 그 요일에 해낸 날 수(0 ~ 5).
 * 표시(12-03 사용자 지시 · 잔디맵): 크기가 같은 둥근 모서리 칸 + 습관색 진하기 6단계([HeatmapRamp] · 앱 상세와 같은 함수).
 * 가로 폭에 따라 6 / 12 / 18달(가장 오른쪽 = 이번 달 · 해는 달 이름 아래 따로 한 줄, 1월 열마다) — [StatsWidgetModel.frequencyMonthsFor].
 * Glance Row/Column 자식 상한 10: 달을 6개씩 묶은 안쪽 Row(자식 6) × 묶음 1 ~ 3 + 요일 글자 1 = 바깥 Row 자식 ≤ 4 · Column 자식 = 요일 7 + 달 이름 1 + 해 1 = 9 · 해 Row 자식 ≤ 3.
 */
class FrequencyGlanceWidget : StatsGlanceWidget(StatsKind.FREQUENCY) {
    override val sizeMode: SizeMode = SizeMode.Exact

    @Composable
    override fun Body(data: StatsData, habit: HabitEntity, accent: Color) {
        val size = LocalSize.current
        val months = StatsWidgetModel.frequencyMonthsFor(size.width.value)
        val f = StatsWidgetModel.frequency(habit, data.records, data.today, months)
        val chunks = months / CHUNK
        val hasYear = f.years.any { it != null }
        // 칸 크기: 본문 폭 · 높이에서 한 칸 간격을 구해 정사각으로(가로 · 세로 중 작은 쪽) — 세 크기 모두 같은 규칙.
        val bodyW = size.width.value - 20f - LABEL_W
        val bodyH = size.height.value - 16f - 22f - (if (hasYear) 22f else 12f)
        val cell = (minOf(bodyW / months, bodyH / 7f) - GAP).coerceIn(4f, 22f)
        val day = HeatmapRamp.levels(accent, WidgetPalette.light.background)
        val night = HeatmapRamp.levels(accent, WidgetPalette.dark.background)
        val mode = LocalWidgetStyle.current.mode // 라이트 / 다크 강제면 그 바탕의 단계 · 따름이면 낮/밤 둘
        val tints = List(HeatmapRamp.LEVELS) { HabitWidgets.Colors.pick(mode, day[it], night[it]) }
        val bgOn = LocalWidgetStyle.current.backgroundOn
        Column(modifier = GlanceModifier.fillMaxSize()) {
            f.counts.forEachIndexed { dow, row ->
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                    for (c in 0 until chunks) {
                        Row(modifier = GlanceModifier.defaultWeight().fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
                            for (m in c * CHUNK until (c + 1) * CHUNK) {
                                Box(modifier = GlanceModifier.defaultWeight().fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    if (emptyOutline(row[m], bgOn)) {
                                        Image(
                                            provider = ImageProvider(R.drawable.widget_heat_cell_empty),
                                            contentDescription = null,
                                            modifier = GlanceModifier.size(cell.dp)
                                        )
                                    } else {
                                        Image(
                                            provider = ImageProvider(R.drawable.widget_heat_cell),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(tints[HeatmapRamp.level(row[m])]),
                                            modifier = GlanceModifier.size(cell.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = WEEKDAY_LABELS[dow],
                        style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 9.sp, textAlign = TextAlign.End),
                        modifier = GlanceModifier.width(LABEL_W.dp)
                    )
                }
            }
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                for (c in 0 until chunks) {
                    Row(modifier = GlanceModifier.defaultWeight()) {
                        for (m in c * CHUNK until (c + 1) * CHUNK) {
                            Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = f.monthLabels[m].removeSuffix("월"),
                                    style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 9.sp, textAlign = TextAlign.Center),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = GlanceModifier.width(LABEL_W.dp))
            }
            // 해 표시: 달 한 칸 폭에 넣으면 «202…»로 잘린다(12-03 에뮬 실측) → 따로 한 줄, 1월 열 왼쪽 끝에서 시작해 옆 칸으로 넘쳐 쓴다.
            // 18달 보기는 오늘이 1 ~ 6월이면 1월이 두 번 — 해마다 쓴다(앞 해 글자 폭 = 다음 1월 열까지 · 자식 ≤ 3).
            val yearCols = f.years.indices.filter { f.years[it] != null }
            if (yearCols.isNotEmpty()) {
                val colW = bodyW / months
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    if (yearCols[0] > 0) Spacer(modifier = GlanceModifier.width((colW * yearCols[0]).dp))
                    yearCols.forEachIndexed { i, col ->
                        val next = yearCols.getOrNull(i + 1)
                        Text(
                            text = f.years[col].orEmpty(),
                            style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 8.sp),
                            maxLines = 1,
                            modifier = if (next != null) GlanceModifier.width((colW * (next - col)).dp) else GlanceModifier
                        )
                    }
                }
            }
        }
    }

    companion object {
        /** 달 묶음 크기(안쪽 Row 자식 수) — 6 / 12 / 18달이 모두 이 배수. */
        const val CHUNK = 6
        const val LABEL_W = 14f
        const val GAP = 3f

        /**
         * 배경을 끄면 값 0 칸의 단계 색(위젯 바탕 기준 · 바탕과 L* 5 차이)이 배경화면에 묻힌다(12-03 캡처 08 · 12월 열이 통째로 사라짐)
         * → 그 칸만 tint 없는 «옅은 면 + 옅은 테두리»로. 값 1 ~ 5는 그대로 바탕 기준 단계.
         */
        fun emptyOutline(value: Int, backgroundOn: Boolean): Boolean = !backgroundOn && HeatmapRamp.level(value) == 0
        private val WEEKDAY_LABELS = listOf("일", "월", "화", "수", "목", "금", "토")
    }
}

class FrequencyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FrequencyGlanceWidget()
}

// ───────────────────────── ⑥ 점수 ─────────────────────────

/**
 * 레퍼런스 «점수»: 최근 점수 꺾은선 + 지금 점수. 점수 = 앱 상세 «점수 추이»와 같은 HabitStats.dailyScores(EMA 0 ~ 100).
 * Glance는 선을 못 그리므로 흰색 비트맵([WidgetBitmaps.line])에 습관색 tint — 낮/밤은 tint가 따라간다.
 */
class ScoreGlanceWidget : StatsGlanceWidget(StatsKind.SCORE) {
    @Composable
    override fun Body(data: StatsData, habit: HabitEntity, accent: Color) {
        val context = LocalContext.current
        val sc = StatsWidgetModel.score(habit, data.records, data.today, SCORE_DAYS)
        // 비트맵은 RemoteViews로 넘어가므로 px 상한(480 × 200 · WidgetBitmaps 주석)을 둔다 — 밀도가 높으면 비율을 지켜 줄인다.
        val density = context.resources.displayMetrics.density
        val scale = minOf(density, MAX_W_PX.toFloat() / CHART_W_DP, MAX_H_PX.toFloat() / CHART_H_DP)
        val w = (CHART_W_DP * scale).toInt()
        val h = (CHART_H_DP * scale).toInt()
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${sc.latest}점",
                    style = TextStyle(color = HabitWidgets.Colors.accent(accent), fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(text = "최근 ${SCORE_DAYS}일", style = TextStyle(color = HabitWidgets.Colors.inkMuted, fontSize = 9.sp), maxLines = 1)
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                Image(
                    provider = ImageProvider(WidgetBitmaps.gridLines(w, h, 1f * scale, listOf(0f, 50f, 100f))),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    colorFilter = ColorFilter.tint(HabitWidgets.Colors.dotEmpty),
                    modifier = GlanceModifier.fillMaxSize()
                )
                Image(
                    provider = ImageProvider(WidgetBitmaps.line(w, h, 2.5f * scale, sc.values)),
                    contentDescription = "점수 추이 · 지금 ${sc.latest}점",
                    contentScale = ContentScale.FillBounds,
                    colorFilter = ColorFilter.tint(HabitWidgets.Colors.accent(accent)),
                    modifier = GlanceModifier.fillMaxSize()
                )
            }
        }
    }

    companion object {
        const val SCORE_DAYS = 30
        /** 비트맵 크기(2x2 본문 크기 근처 · FillBounds로 늘린다). RemoteViews로 넘어가므로 작게. */
        private const val CHART_W_DP = 150
        private const val CHART_H_DP = 80
        const val MAX_W_PX = 480
        const val MAX_H_PX = 200
    }
}

class ScoreWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ScoreGlanceWidget()
}
