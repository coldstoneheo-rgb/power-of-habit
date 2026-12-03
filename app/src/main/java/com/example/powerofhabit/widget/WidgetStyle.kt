package com.example.powerofhabit.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.currentState

/**
 * 위젯 하나의 꾸미기(2026-12-03 · 덧붙임 3 · 설계 `docs/WIDGET-STYLE-SETTINGS-DESIGN-2026-12.md`).
 *
 * 값은 appWidgetId별 Glance 상태(습관 선택 `HABIT_ID`와 같은 곳)에 저장된다 — 위젯마다 따로.
 * **키가 없으면 지금(업데이트 전)과 똑같이** 그린다: 색상 = 휴대전화 설정 따름 · 바탕 켬 · 투명도 = 앱 설정의 «위젯 기본 투명도».
 * 그래서 이미 홈에 놓인 위젯은 업데이트 뒤 모습이 바뀌지 않는다(시험 `WidgetStyleTest`가 고정).
 */
data class WidgetStyle(
    val mode: Mode = Mode.SYSTEM,
    /** null = 따로 정하지 않음 → 앱 설정의 전역 값([WidgetOpacity.read])을 따른다. */
    val opacity: Int? = null,
    val backgroundOn: Boolean = true,
) {
    enum class Mode(val label: String) { SYSTEM("휴대전화 설정 따름"), LIGHT("라이트"), DARK("다크") }

    /** 그릴 때 쓰는 불투명도 단계 — 따로 정한 값이 없으면 [globalOpacity]. */
    fun effectiveOpacity(globalOpacity: Int): Int = WidgetOpacity.normalize(opacity ?: globalOpacity)

    /** 지금(업데이트 전) 그리던 길과 같은가 — 같으면 바탕도 옛 drawable 경로를 그대로 쓴다. */
    fun isLegacy(globalOpacity: Int): Boolean =
        mode == Mode.SYSTEM && backgroundOn && effectiveOpacity(globalOpacity) == WidgetOpacity.DEFAULT

    companion object {
        val MODE = stringPreferencesKey("style_mode")
        val OPACITY = intPreferencesKey("style_opacity")
        val BG_ON = booleanPreferencesKey("style_bg_on")

        val DEFAULT = WidgetStyle()

        /** 저장된 상태 → 꾸미기. 손상 · 옛 값은 기본으로 본다. */
        fun from(prefs: Preferences): WidgetStyle = WidgetStyle(
            mode = prefs[MODE]?.let { m -> Mode.entries.firstOrNull { it.name == m } } ?: Mode.SYSTEM,
            opacity = prefs[OPACITY]?.let { WidgetOpacity.normalize(it) },
            backgroundOn = prefs[BG_ON] ?: true,
        )

        /** 설정 화면 «저장» — 세 키를 모두 쓴다(이 위젯만). */
        fun write(prefs: androidx.datastore.preferences.core.MutablePreferences, style: WidgetStyle) {
            prefs[MODE] = style.mode.name
            prefs[BG_ON] = style.backgroundOn
            val o = style.opacity
            if (o == null) prefs.remove(OPACITY) else prefs[OPACITY] = WidgetOpacity.normalize(o)
        }
    }
}

/** Glance 컴포지션 안에서 이 위젯의 꾸미기. 색 · 바탕 함수([HabitWidgets.Colors] · [HabitWidgets.backgroundModifier])가 읽는다. */
val LocalWidgetStyle = staticCompositionLocalOf { WidgetStyle.DEFAULT }

/** provideContent 안에서 이 위젯의 저장된 꾸미기를 내려 준다(상태가 바뀌면 다시 그린다). */
@Composable
fun ProvideWidgetStyle(content: @Composable () -> Unit) {
    val prefs = currentState<Preferences>()
    CompositionLocalProvider(LocalWidgetStyle provides WidgetStyle.from(prefs), content = content)
}
