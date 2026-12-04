package com.example.powerofhabit.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // 처음 설치 값 = 다크(«딥 다크 차콜»이 기본 테마 · 2026-12-02 · 강조는 습관색 · 12-04). 고른 적이 없는 기존 사용자도 이 값을 따른다.
    // 위젯은 이 설정과 따로 시스템 낮/밤을 따른다.
    private val _themeMode = MutableStateFlow(prefs.getString("key_theme_mode", DEFAULT_THEME_MODE) ?: DEFAULT_THEME_MODE)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _widgetOpacity = MutableStateFlow(prefs.getInt(KEY_WIDGET_OPACITY, WIDGET_OPACITY_DEFAULT))
    /** 홈 위젯 바탕 불투명도(지금 바탕 알파에 곱하는 %) — 값 목록 · 뜻은 widget/WidgetOpacity. */
    val widgetOpacity: StateFlow<Int> = _widgetOpacity.asStateFlow()

    private val _isDateDescending = MutableStateFlow(prefs.getBoolean("key_date_descending", true))
    val isDateDescending: StateFlow<Boolean> = _isDateDescending.asStateFlow()

    companion object {
        const val DEFAULT_THEME_MODE = "DARK"
        private const val PREFS = "settings_prefs"
        private const val KEY_WIDGET_OPACITY = "key_widget_opacity"
        private const val WIDGET_OPACITY_DEFAULT = 100

        /** 위젯(Glance)처럼 Hilt 밖에서 읽을 때. */
        fun readWidgetOpacity(context: Context): Int =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_WIDGET_OPACITY, WIDGET_OPACITY_DEFAULT)

        /**
         * 위젯 불투명도의 변화를 흘려보낸다(지금 값부터). Glance 세션이 살아 있는 동안 [GlanceAppWidget.update]만으로는
         * 상태가 바뀌지 않은 컴포지션이 다시 그려지지 않으므로(2026-12-02 에뮬레이터 실측 — 값 0을 저장해도 바탕 그대로),
         * 위젯 컴포지션이 이 흐름을 구독해 값이 바뀌면 스스로 다시 그린다.
         */
        fun widgetOpacityFlow(context: Context): Flow<Int> = callbackFlow {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
                if (key == KEY_WIDGET_OPACITY) trySend(p.getInt(KEY_WIDGET_OPACITY, WIDGET_OPACITY_DEFAULT))
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            trySend(prefs.getInt(KEY_WIDGET_OPACITY, WIDGET_OPACITY_DEFAULT))
            awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }.distinctUntilChanged()

        /** 저장된 테마 설정을 실제 테마로. SYSTEM이면 시스템 테마를 따른다. */
        fun usesDarkTheme(themeMode: String, systemInDark: Boolean): Boolean = when (themeMode) {
            "LIGHT" -> false
            "DARK" -> true
            else -> systemInDark
        }
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString("key_theme_mode", mode).apply()
        _themeMode.value = mode
    }

    fun setDarkMode(enabled: Boolean) {
        setThemeMode(if (enabled) "DARK" else "LIGHT")
    }

    /** commit(동기) — 바로 뒤에 위젯을 다시 그릴 때 새 값을 읽게. */
    fun setWidgetOpacity(level: Int) {
        prefs.edit().putInt(KEY_WIDGET_OPACITY, level).commit()
        _widgetOpacity.value = level
    }

    fun setDateDescending(enabled: Boolean) {
        prefs.edit().putBoolean("key_date_descending", enabled).apply()
        _isDateDescending.value = enabled
    }
}
