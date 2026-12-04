package com.example.powerofhabit.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.unit.ColorProvider
import androidx.glance.color.ColorProvider as DayNight
import com.example.powerofhabit.MainActivity
import com.example.powerofhabit.R
import com.example.powerofhabit.data.DataRepository
import com.example.powerofhabit.ui.theme.HabitFallbackAccent
import com.example.powerofhabit.ui.theme.parseHabitColorOr
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Glance 위젯은 Hilt 주입을 받지 못하므로 EntryPoint로 저장소를 꺼낸다. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun dataRepository(): DataRepository
}

internal fun Context.widgetRepository(): DataRepository =
    EntryPointAccessors.fromApplication(applicationContext, WidgetEntryPoint::class.java).dataRepository()

/**
 * 홈 화면 위젯 공통 진입점 (PRD §1.1.4 · §4-1).
 * - 위젯당 상태: `HABIT_ID` (Glance Preferences). 설정 액티비티가 기록한다.
 * - 갱신은 [WidgetRefreshObserver]가 DB 변화를 관찰해 자동으로 한다. 위젯 액션은 즉시성을 위해 [updateAll]을 직접 부른다.
 * - 위젯 색은 시스템 낮/밤을 따른다(앱 안 테마 설정과는 무관) — [Colors] · [WidgetPalette].
 */
object HabitWidgets {
    val HABIT_ID = intPreferencesKey("habit_id")
    const val EXTRA_HABIT_ID = "com.example.powerofhabit.extra.HABIT_ID"
    private const val TAG = "HabitWidgets"

    /**
     * 모든 위젯 인스턴스를 다시 그린다.
     * Glance의 `updateAll()`은 리시버→위젯 내부 매핑에 의존해 방금 추가된 위젯이나 프로세스 재시작 직후에는 빈 목록을 돌려주는 경우가 있어
     * (실기기 관찰: 설정 후 30분 주기까지 미반영), AppWidgetManager에서 provider별 appWidgetId를 직접 나열해 하나씩 갱신한다.
     */
    suspend fun updateAll(context: Context) {
        for ((receiver, make) in providers) updateProvider(context, receiver, make())
    }

    /** 위젯 종 등록 한 곳(receiver → 위젯). 새 종은 여기 · 매니페스트 · xml/widget_*_info에 함께 넣는다. */
    private val providers: List<Pair<Class<out GlanceAppWidgetReceiver>, () -> GlanceAppWidget>> = listOf(
        CheckWidgetReceiver::class.java to { CheckGlanceWidget() },
        CalendarWidgetReceiver::class.java to { CalendarGlanceWidget() },
        TodayListWidgetReceiver::class.java to { TodayListGlanceWidget() },
        HistoryWidgetReceiver::class.java to { HistoryGlanceWidget() },
        StreakWidgetReceiver::class.java to { StreakGlanceWidget() },
        TargetGoalWidgetReceiver::class.java to { TargetGoalGlanceWidget() },
        FrequencyWidgetReceiver::class.java to { FrequencyGlanceWidget() },
        ScoreWidgetReceiver::class.java to { ScoreGlanceWidget() },
    )

    /** appWidgetId의 provider가 통계 위젯이면 그 종(설정 화면의 습관 유형 거르기용). */
    fun statsKindOf(context: Context, appWidgetId: Int): StatsKind? {
        val cls = AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider?.className ?: return null
        val widget = providers.firstOrNull { it.first.name == cls }?.second?.invoke()
        return (widget as? StatsGlanceWidget)?.kind
    }

    /** 특정 appWidgetId 하나만 갱신(설정 액티비티에서 즉시 반영용). provider를 보고 어떤 위젯인지 결정한다. */
    suspend fun updateOne(context: Context, appWidgetId: Int) {
        val info = AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)
        val cls = info?.provider?.className
        val widget: GlanceAppWidget = providers.firstOrNull { it.first.name == cls }?.second?.invoke()
            ?: run { updateAll(context); return }
        try {
            widget.update(context, GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId))
        } catch (e: Exception) {
            Log.w(TAG, "widget update failed for id=$appWidgetId", e)
        }
    }

    private suspend fun updateProvider(context: Context, receiver: Class<*>, widget: GlanceAppWidget) {
        val ids = try {
            AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, receiver)) ?: IntArray(0)
        } catch (e: Exception) {
            Log.w(TAG, "getAppWidgetIds failed", e); return
        }
        if (ids.isEmpty()) return
        val manager = GlanceAppWidgetManager(context)
        for (id in ids) {
            try {
                widget.update(context, manager.getGlanceIdBy(id))
            } catch (e: Exception) {
                Log.w(TAG, "widget update failed for id=$id", e)
            }
        }
    }

    /** 오늘 날짜를 내보내고 자정 1초 뒤에 다음 날을 다시 내보낸다(세션이 살아 있는 동안 위젯의 «오늘» 갱신). */
    fun todayFlow(): Flow<LocalDate> = flow {
        while (true) {
            val today = LocalDate.now()
            emit(today)
            val nextMidnight = LocalDateTime.of(today.plusDays(1), LocalTime.MIDNIGHT)
            delay(Duration.between(LocalDateTime.now(), nextMidnight).toMillis().coerceAtLeast(0) + 1_000)
        }
    }

    /** 위젯 탭 → 앱의 해당 습관 상세로. */
    fun openHabitIntent(context: Context, habitId: Int): Intent =
        Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("powerofhabit://habit/$habitId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_HABIT_ID, habitId)
        }

    /** 수치형 습관 1x1 탭 → 앱을 열지 않고 값만 입력하는 투명 액티비티. 렌더 날짜를 함께 보내 자정 가드를 적용한다. */
    fun valueInputIntent(context: Context, habitId: Int, renderedDate: String, appWidgetId: Int): Intent =
        Intent(context, ValueInputActivity::class.java).apply {
            action = Intent.ACTION_EDIT
            data = Uri.parse("powerofhabit://value/$habitId/$appWidgetId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(ValueInputActivity.EXTRA_HABIT_ID, habitId)
            putExtra(ValueInputActivity.EXTRA_RENDERED_DATE, renderedDate)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }

    /** 습관이 없거나 삭제된 위젯의 빈 상태 탭 → 습관 다시 고르기. */
    fun reconfigureIntent(context: Context, appWidgetId: Int): Intent =
        Intent(context, WidgetConfigActivity::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
            data = Uri.parse("powerofhabit://widget/$appWidgetId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }

    /**
     * 위젯 바탕. API 31+는 낮/밤을 런처가 고르는 `widget_bg`(글자색도 DayNight라 둘이 함께 바뀐다).
     * API 31 미만은 글자색이 «그릴 때의 앱 설정»으로 정해지므로, 바탕도 같은 순간에 같은 기준으로 고른다 —
     * 그렇지 않으면 테마를 바꾼 뒤 다음 갱신까지 진한 바탕 위 진한 글자처럼 어긋난다(critic 지적 2026-12-01).
     */
    private fun isNight(context: Context) =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    fun background(context: Context): ImageProvider = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> ImageProvider(R.drawable.widget_bg)
        isNight(context) -> ImageProvider(R.drawable.widget_bg_night)
        else -> ImageProvider(R.drawable.widget_bg_day)
    }

    /**
     * 위젯 바탕 + 불투명도 설정([WidgetOpacity]). 모든 위젯은 이것으로 바탕을 깐다.
     * - 기본(100)이면 지금까지와 같은 drawable 경로 — 모습 변화 0.
     * - 다른 값: API 31+는 낮/밤 두 색 + 둥근 모서리(cornerRadius는 31+에서만 먹는다).
     *   31 미만은 [background]와 같은 기준(그릴 때의 시스템 낮/밤)으로 한 색을 고르고, 모서리는 각지다(Glance 한계 · 인계 문서에 기록).
     */
    @Composable
    fun backgroundModifier(context: Context, modifier: GlanceModifier = GlanceModifier): GlanceModifier {
        val style = LocalWidgetStyle.current
        val global = WidgetOpacity.current(context)
        if (!style.backgroundOn) return modifier
        // 꾸미기를 따로 정하지 않은 위젯(업데이트 전 위젯 포함)은 지금까지와 같은 경로 — 모습 변화 0
        if (style.isLegacy(global)) return modifier.background(background(context))
        val level = style.effectiveOpacity(global)
        val day = WidgetOpacity.apply(WidgetPalette.light.background, level)
        val night = WidgetOpacity.apply(WidgetPalette.dark.background, level)
        val rounded = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val color: ColorProvider = when (style.mode) {
            WidgetStyle.Mode.LIGHT -> ColorProvider(day)
            WidgetStyle.Mode.DARK -> ColorProvider(night)
            WidgetStyle.Mode.SYSTEM -> if (rounded) DayNight(day = day, night = night) else ColorProvider(if (isNight(context)) night else day)
        }
        val m = modifier.background(color)
        return if (rounded) m.cornerRadius(20.dp) else m
    }

    /** 이 위젯이 쓰는 팔레트(라이트 · 다크 강제면 그 하나 · 휴대전화 설정 따름이면 null = 낮/밤 둘). */
    fun forcedTones(mode: WidgetStyle.Mode): WidgetTones? = when (mode) {
        WidgetStyle.Mode.LIGHT -> WidgetPalette.light
        WidgetStyle.Mode.DARK -> WidgetPalette.dark
        WidgetStyle.Mode.SYSTEM -> null
    }

    /**
     * Glance(컴포지션 밖) 전용 습관색 — 앱 화면은 habitAccent. 위젯의 막대 · 점 · 달력 칸 · 연속 기록 · 고리는 모두 이 색 하나를 테마색으로 쓴다.
     * 습관색 hex를 못 읽을 때만 [HabitFallbackAccent](습관 기본색)로 간다 — 낮/밤 테마 강조색으로 폴백하지 않는다(2026-12-04 «색은 습관에서만»).
     * [context] · [mode]는 호출 자리를 바꾸지 않으려고 남겨 둔 인자다(대체 색이 낮/밤에 따라 갈리지 않는다).
     */
    @Suppress("UNUSED_PARAMETER")
    fun parseThemeColor(context: Context, hex: String?, mode: WidgetStyle.Mode = WidgetStyle.Mode.SYSTEM): Color =
        parseHabitColorOr(hex, HabitFallbackAccent)

    /**
     * 위젯 색: 낮/밤 두 값을 묶은 Glance ColorProvider(시스템 테마를 따른다 · 2026-12-01 테마 A).
     * 값의 정의는 [WidgetPalette] 한 곳. 바탕은 drawable `widget_bg`(values · values-night).
     */
    object Colors {
        /**
         * 낮 / 밤 두 값 → 이 위젯의 색. 휴대전화 설정 따름 = 지금처럼 DayNight(런처가 고름) · 라이트 / 다크 강제 = 그 한 색.
         * 글자 · 점도 바탕과 **같은 모드**를 따른다(다크 강제 + 시스템 낮에서 진한 바탕 위 진한 글자가 되지 않게 · 설계 §4).
         */
        fun pick(mode: WidgetStyle.Mode, day: Color, night: Color): ColorProvider = when (mode) {
            WidgetStyle.Mode.SYSTEM -> DayNight(day = day, night = night)
            WidgetStyle.Mode.LIGHT -> ColorProvider(day)
            WidgetStyle.Mode.DARK -> ColorProvider(night)
        }

        @Composable private fun pick(day: Color, night: Color): ColorProvider = pick(LocalWidgetStyle.current.mode, day, night)

        val ink: ColorProvider @Composable get() = pick(WidgetPalette.light.ink, WidgetPalette.dark.ink)
        val inkMuted: ColorProvider @Composable get() = pick(WidgetPalette.light.inkMuted, WidgetPalette.dark.inkMuted)
        val inkDisabled: ColorProvider @Composable get() = pick(WidgetPalette.light.inkDisabled, WidgetPalette.dark.inkDisabled)
        val skip: ColorProvider @Composable get() = pick(WidgetPalette.light.skip, WidgetPalette.dark.skip)
        val fail: ColorProvider @Composable get() = pick(WidgetPalette.light.fail, WidgetPalette.dark.fail)
        val dotEmpty: ColorProvider @Composable get() = pick(WidgetPalette.light.dotEmpty, WidgetPalette.dark.dotEmpty)

        /** 습관색 글자 · 완료 표시 · 성공 점 · 고리(낮 = 옅은 바탕 4.5:1 보정 · 밤 = 3.0:1 보정 — [WidgetPalette.accent]). */
        @Composable
        fun accent(accent: Color): ColorProvider = pick(WidgetPalette.light.accent(accent), WidgetPalette.dark.accent(accent))

        /** 습관색 «면»(진행 막대 · 이력 칸): 낮은 지금처럼 보정색, 밤은 원색 — 밤 보정은 면에 걸지 않는다(2026-12-04 LC 결정). */
        @Composable
        fun face(accent: Color): ColorProvider = pick(WidgetPalette.light.accent(accent), accent)

        /** 기준미달 수행: 앱과 완전히 같은 함수(테마별 토큰). */
        @Composable
        fun partial(accent: Color): ColorProvider = pick(WidgetPalette.light.partial(accent), WidgetPalette.dark.partial(accent))

        /** 습관색으로 채운 타일(낮 · 밤 같은 원색)과 그 위의 잉크. */
        fun fill(accent: Color): ColorProvider = ColorProvider(accent)
        fun onAccent(accent: Color): ColorProvider = ColorProvider(WidgetPalette.dark.onAccent(accent))

        /** 습관색 타일 위 점수 고리의 트랙(onAccent 28%). */
        fun onAccentTrack(accent: Color): ColorProvider = ColorProvider(WidgetPalette.dark.onAccent(accent).copy(alpha = 0.28f))
    }
}
