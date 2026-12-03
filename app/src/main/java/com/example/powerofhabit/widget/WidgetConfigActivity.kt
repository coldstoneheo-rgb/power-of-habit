package com.example.powerofhabit.widget

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.os.Build
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.powerofhabit.data.DataRepository
import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.data.local.SettingsManager
import com.example.powerofhabit.ui.theme.HabitTheme
import com.example.powerofhabit.ui.theme.PowerOfHabitTheme
import com.example.powerofhabit.ui.theme.Space
import com.example.powerofhabit.ui.theme.habitAccent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import javax.inject.Inject

/**
 * «위젯 설정»(2026-12-03 · 설계 `docs/WIDGET-STYLE-SETTINGS-DESIGN-2026-12.md`): 위젯을 놓을 때와 길게 눌러 «설정»을 열 때 같은 화면.
 * 미리보기 → 습관(습관 위젯만) → 배경 켬/끔 → 배경 색상(휴대전화 설정 따름 · 라이트 · 다크) → 투명도 → 취소 / 저장.
 * «저장»은 이 위젯(appWidgetId) 하나의 Glance 상태에만 쓰고 이 위젯만 다시 그린다. 미리보기 뒤는 실제 배경화면이다
 * (테마 `windowShowWallpaper` — 그림을 읽지 않으므로 권한 0).
 */
@AndroidEntryPoint
class WidgetConfigActivity : ComponentActivity() {

    @Inject lateinit var repository: DataRepository
    @Inject lateinit var settingsManager: SettingsManager

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    private companion object { const val TAG = "WidgetConfig" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // 런처가 취소하면 위젯이 남지 않도록 기본은 CANCELED. (빈 위젯의 재설정 탭으로도 열린다 — 결과는 무시됨)
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        val provider = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)?.provider?.className
        // 오늘 목록은 습관을 고르지 않는다 — 꾸미기만
        val picksHabit = provider != TodayListWidgetReceiver::class.java.name
        val kind = HabitWidgets.statsKindOf(this, appWidgetId)

        lifecycleScope.launch {
            val saved: Preferences? = try {
                val glanceId = GlanceAppWidgetManager(this@WidgetConfigActivity).getGlanceIdBy(appWidgetId)
                getAppWidgetState(this@WidgetConfigActivity, PreferencesGlanceStateDefinition, glanceId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null // 방금 놓은 위젯은 Glance 매핑이 아직 없을 수 있다 — 빈 값에서 시작
            }
            val startHabit = saved?.get(HabitWidgets.HABIT_ID)
            val startStyle = saved?.let { WidgetStyle.from(it) } ?: WidgetStyle.DEFAULT
            setContent {
                val themeMode by settingsManager.themeMode.collectAsStateWithLifecycle()
                val darkTheme = when (themeMode) {
                    "LIGHT" -> false
                    "DARK" -> true
                    else -> androidx.compose.foundation.isSystemInDarkTheme()
                }
                val systemNight = androidx.compose.foundation.isSystemInDarkTheme()
                val global by settingsManager.widgetOpacity.collectAsStateWithLifecycle()
                // null = 아직 읽는 중(첫 실행은 몇 초 걸린다 — 그동안 «습관이 없습니다»를 띄우지 않는다 · 12-03 에뮬 실측)
                val all by repository.getAllHabits().collectAsStateWithLifecycle(initialValue = null)
                // 통계 위젯은 종마다 받는 습관 유형이 있다(연속 = 체크형만 · 목표 = 수치형만 — 레퍼런스와 같게).
                val habits = all?.let { list -> if (kind == null) list else list.filter { kind.accepts(it.habitType) } }
                // 상태바는 배경화면 위 · 내비게이션 바는 설정 시트 위 — 아이콘 색을 각각 그 바탕에 맞춘다(12-03 캡처 06: 밝은 배경화면에 흰 아이콘)
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = wallpaperWantsDarkText()
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                PowerOfHabitTheme(darkTheme = darkTheme) {
                    WidgetSettingsScreen(
                        habits = habits,
                        picksHabit = picksHabit,
                        emptyHint = kind?.emptyHint,
                        startHabitId = startHabit,
                        startStyle = startStyle,
                        globalOpacity = global,
                        systemNight = systemNight,
                        onCancel = { finish() },
                        onSave = ::save,
                    )
                }
            }
        }
    }

    /** 배경화면이 밝아 어두운 글자가 어울리는가(API 27+ · 못 읽으면 false = 지금처럼 흰 아이콘). */
    private fun wallpaperWantsDarkText(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return false
        val colors = try {
            WallpaperManager.getInstance(this).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        } catch (e: Exception) {
            null
        } ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
        } else {
            ColorUtils.calculateLuminance(colors.primaryColor.toArgb()) > 0.5
        }
    }

    private fun save(habitId: Int?, style: WidgetStyle) {
        lifecycleScope.launch {
            try {
                // getGlanceIdBy는 런처가 이미 지운 id면 IllegalArgumentException — 조용히 죽지 않고 안내 후 닫는다.
                val glanceId = GlanceAppWidgetManager(this@WidgetConfigActivity).getGlanceIdBy(appWidgetId)
                updateAppWidgetState(this@WidgetConfigActivity, glanceId) { prefs ->
                    if (habitId != null) prefs[HabitWidgets.HABIT_ID] = habitId
                    WidgetStyle.write(prefs, style)
                }
                // 방금 추가된 위젯은 Glance 내부 매핑에 아직 없을 수 있으므로 provider 기준으로 이 인스턴스만 즉시 그린다.
                HabitWidgets.updateOne(this@WidgetConfigActivity, appWidgetId)
                setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
            } catch (e: CancellationException) {
                throw e // 액티비티가 먼저 닫힌 것 — 실패가 아니다
            } catch (e: Exception) {
                Log.w(TAG, "widget configure failed id=$appWidgetId", e)
                Toast.makeText(this@WidgetConfigActivity, "위젯을 설정할 수 없습니다. 위젯을 지우고 다시 추가해 주세요.", Toast.LENGTH_LONG).show()
            }
            finish()
        }
    }
}

@Composable
private fun WidgetSettingsScreen(
    habits: List<HabitEntity>?,
    picksHabit: Boolean,
    emptyHint: String?,
    startHabitId: Int?,
    startStyle: WidgetStyle,
    globalOpacity: Int,
    systemNight: Boolean,
    onCancel: () -> Unit,
    onSave: (Int?, WidgetStyle) -> Unit,
) {
    var habitId by remember { mutableStateOf(startHabitId) }
    var style by remember { mutableStateOf(startStyle) }
    val picked = habits?.firstOrNull { it.habitId == habitId }
    val canSave = !picksHabit || picked != null
    val c = HabitTheme.colors

    // 위쪽만 상태바 인셋 · 아래 시트는 바탕을 내비게이션 바 아래까지 깔고 그 안에서 인셋(배경화면이 아래 띠로 새지 않게)
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        // 1. 미리보기 — 창 바탕이 비어 있어 뒤에 실제 배경화면이 보인다
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp).padding(Space.s4),
            contentAlignment = Alignment.Center
        ) {
            WidgetPreview(style = style, globalOpacity = globalOpacity, systemNight = systemNight, habit = picked)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(c.bgBase)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.screenH, vertical = Space.s4)
        ) {
            Text("위젯 설정", color = c.textPrimary, style = MaterialTheme.typography.headlineSmall)
            if (picksHabit) {
                SectionLabel("위젯에 표시할 습관")
                if (habits == null) {
                    Text("불러오는 중…", color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
                } else if (habits.isEmpty()) {
                    Text(
                        text = emptyHint ?: "등록된 습관이 없습니다. 앱에서 먼저 습관을 추가하세요.",
                        color = c.textSecondary, style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Card {
                        habits.forEachIndexed { i, habit ->
                            HabitRow(habit, selected = habit.habitId == habitId) { habitId = habit.habitId }
                            if (i < habits.lastIndex) HorizontalDivider(color = c.lineHair, thickness = 0.5.dp)
                        }
                    }
                }
            }
            SectionLabel("배경")
            Card {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Space.s4, vertical = Space.s2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("배경", color = c.textPrimary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = style.backgroundOn,
                        onCheckedChange = { style = style.copy(backgroundOn = it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = c.primary)
                    )
                }
            }
            SectionLabel("배경 색상")
            Card {
                WidgetStyle.Mode.entries.forEachIndexed { i, m ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = style.mode == m, role = Role.RadioButton) { style = style.copy(mode = m) }
                            .padding(horizontal = Space.s4, vertical = Space.s2),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = style.mode == m, onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = c.primary)
                        )
                        Spacer(Modifier.width(Space.s3))
                        Text(m.label, color = c.textPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (i < WidgetStyle.Mode.entries.lastIndex) HorizontalDivider(color = c.lineHair, thickness = 0.5.dp)
                }
            }
            SectionLabel("투명도")
            Card {
                val levels = WidgetOpacity.levels
                val shown = style.effectiveOpacity(globalOpacity)
                Column(modifier = Modifier.padding(horizontal = Space.s4, vertical = Space.s2)) {
                    Text(
                        if (style.backgroundOn) WidgetOpacity.label(shown) else "배경 꺼짐",
                        color = c.textSecondary, style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = levels.indexOf(shown).toFloat(),
                        onValueChange = { v -> style = style.copy(opacity = levels[v.roundToInt().coerceIn(0, levels.lastIndex)]) },
                        valueRange = 0f..levels.lastIndex.toFloat(),
                        steps = levels.size - 2,
                        enabled = style.backgroundOn,
                        colors = SliderDefaults.colors(thumbColor = c.primary, activeTrackColor = c.primary)
                    )
                }
            }
            Text(
                "앱 설정의 «위젯 기본 투명도»는 따로 정하지 않은 위젯에 쓰입니다.",
                color = c.textSecondary, style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = Space.s2)
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = Space.s4), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = onCancel) { Text("취소", color = c.textPrimary, fontWeight = FontWeight.SemiBold) }
                TextButton(onClick = { onSave(if (picksHabit) habitId else null, style) }, enabled = canSave) {
                    Text("저장", color = if (canSave) c.primary else c.textSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** 위젯 축소 그림 — 바탕 · 글자 색은 위젯과 같은 값([WidgetPalette] · [WidgetOpacity])에서 온다. */
@Composable
private fun WidgetPreview(style: WidgetStyle, globalOpacity: Int, systemNight: Boolean, habit: HabitEntity?) {
    val tones = HabitWidgets.forcedTones(style.mode) ?: if (systemNight) WidgetPalette.dark else WidgetPalette.light
    val bg = if (style.backgroundOn) WidgetOpacity.apply(tones.background, style.effectiveOpacity(globalOpacity)) else Color.Transparent
    val accent = habitAccent(habit?.themeColor)
    Column(
        modifier = Modifier
            .size(width = 200.dp, height = 140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(Space.s3)
    ) {
        Text(habit?.title ?: "습관의 힘", color = tones.ink, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        Text("오늘 · 3일 연속", color = tones.inkMuted, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(true, true, false, true, true, true, false).forEach { done ->
                Box(
                    Modifier.size(16.dp).clip(CircleShape)
                        .background(if (done) tones.accent(accent) else tones.dotEmpty)
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text, color = HabitTheme.colors.textSecondary, style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(top = Space.s4, bottom = Space.s2)
    )
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(HabitTheme.colors.bgLayer2)
    ) { content() }
}

@Composable
private fun HabitRow(habit: HabitEntity, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Space.s4, vertical = Space.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.s3)
    ) {
        RadioButton(selected = selected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = HabitTheme.colors.primary))
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(habitAccent(habit.themeColor)))
        Text(
            text = habit.title,
            color = HabitTheme.colors.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(0.dp).weight(1f)
        )
        Text(
            text = if (habit.habitType == "VALUE") "수치" else "체크",
            color = HabitTheme.colors.textSecondary,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
