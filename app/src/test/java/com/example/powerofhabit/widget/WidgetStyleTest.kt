package com.example.powerofhabit.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 위젯마다 꾸미기(설계 `docs/WIDGET-STYLE-SETTINGS-DESIGN-2026-12.md` · 덧붙임 3 완료 조건 14):
 * - 키 없음(업데이트 전 위젯) = 지금 모습 그대로(휴대전화 설정 따름 · 켬 · 전역 불투명도 · 옛 drawable 경로)
 * - 위젯 A에 저장해도 위젯 B 상태는 그대로
 * - 라이트 / 다크 강제면 글자 · 점도 그 한 색(바탕과 같은 모드) · 따름이면 지금처럼 낮/밤 둘
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35]) // Robolectric 최대 SDK(36) < targetSdk 37 — 다른 Robolectric 시험과 같게
class WidgetStyleTest {

    private val ctx: Context = ApplicationProvider.getApplicationContext()

    private fun withNight(night: Boolean): Context {
        val cfg = Configuration(ctx.resources.configuration)
        cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
            (if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO)
        return ctx.createConfigurationContext(cfg)
    }

    @Test
    fun noKeys_drawsExactlyAsBeforeUpdate() {
        val s = WidgetStyle.from(emptyPreferences())
        assertEquals(WidgetStyle.DEFAULT, s)
        assertEquals(WidgetStyle.Mode.SYSTEM, s.mode)
        assertTrue(s.backgroundOn)
        assertNull(s.opacity)
        // 투명도는 앱 설정의 전역 값을 그대로 따른다(테스터가 바꿔 둔 값 유지)
        for (g in WidgetOpacity.levels) assertEquals(g, s.effectiveOpacity(g))
        // 전역이 기본(100)이면 옛 drawable 경로 · 그 밖이면 옛 «불투명도» 경로와 같은 색
        assertTrue(s.isLegacy(WidgetOpacity.DEFAULT))
        assertFalse(s.isLegacy(50))
    }

    @Test
    fun saveOnOneWidget_leavesOtherWidgetUntouched() {
        val a = mutablePreferencesOf()
        val b = mutablePreferencesOf()
        WidgetStyle.write(a, WidgetStyle(mode = WidgetStyle.Mode.DARK, opacity = 50, backgroundOn = true))
        assertEquals(WidgetStyle(WidgetStyle.Mode.DARK, 50, true), WidgetStyle.from(a))
        assertEquals(WidgetStyle.DEFAULT, WidgetStyle.from(b))
        // 따로 정한 투명도는 전역이 바뀌어도 그대로
        assertEquals(50, WidgetStyle.from(a).effectiveOpacity(WidgetOpacity.OPAQUE))
    }

    @Test
    fun corruptValues_fallBackToDefaults() {
        val p = mutablePreferencesOf()
        p[WidgetStyle.MODE] = "NEON"
        p[WidgetStyle.OPACITY] = 33
        val s = WidgetStyle.from(p)
        assertEquals(WidgetStyle.Mode.SYSTEM, s.mode)
        assertEquals(WidgetOpacity.DEFAULT, s.opacity)
    }

    @Test
    fun backgroundOff_isNotLegacy_andKeepsOpacityChoice() {
        val s = WidgetStyle(backgroundOn = false)
        assertFalse(s.isLegacy(WidgetOpacity.DEFAULT))
    }

    @Test
    fun forcedModes_useOneColorForInkRegardlessOfSystemNight_systemFollowsNight() {
        val day = WidgetPalette.light.ink
        val night = WidgetPalette.dark.ink
        for (sysNight in listOf(false, true)) {
            val c = withNight(sysNight)
            assertEquals(day, HabitWidgets.Colors.pick(WidgetStyle.Mode.LIGHT, day, night).getColor(c))
            assertEquals(night, HabitWidgets.Colors.pick(WidgetStyle.Mode.DARK, day, night).getColor(c))
            assertEquals(if (sysNight) night else day, HabitWidgets.Colors.pick(WidgetStyle.Mode.SYSTEM, day, night).getColor(c))
        }
        assertEquals(WidgetPalette.light, HabitWidgets.forcedTones(WidgetStyle.Mode.LIGHT))
        assertEquals(WidgetPalette.dark, HabitWidgets.forcedTones(WidgetStyle.Mode.DARK))
        assertNull(HabitWidgets.forcedTones(WidgetStyle.Mode.SYSTEM))
    }

    @Test
    fun darkForcedOnDaySystem_inkContrastsWithDarkBackground() {
        // 다크 강제 + 시스템 낮: 바탕과 글자가 같은 다크 팔레트라 대비가 지켜진다(12-01 테마 어긋남 재발 방지)
        val bg = WidgetPalette.dark.background.copy(alpha = 1f)
        val ink = HabitWidgets.Colors.pick(WidgetStyle.Mode.DARK, WidgetPalette.light.ink, WidgetPalette.dark.ink).getColor(withNight(false))
        assertTrue(contrast(ink, bg) >= 4.5f)
    }

    private fun contrast(a: Color, b: Color): Float {
        fun lum(c: Color) = androidx.compose.ui.graphics.Color(c.red, c.green, c.blue).let {
            androidx.core.graphics.ColorUtils.calculateLuminance(android.graphics.Color.rgb((it.red * 255).toInt(), (it.green * 255).toInt(), (it.blue * 255).toInt())).toFloat()
        }
        val la = lum(a); val lb = lum(b)
        return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
    }
}
