package com.example.powerofhabit.widget

import android.content.Context
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import com.example.powerofhabit.R
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 빈도 잔디맵 «배경 끔»일 때 값 0 칸(12-03 LC 판정 · 캡처 08에서 12월 열이 통째로 사라짐):
 * - 배경 끔 + 값 0 칸만 따로 그린다(값 1 ~ 5와 배경 켬은 그대로 단계 색)
 * - 그 칸은 밝은 · 중간 · 어두운 배경화면 어디서든 테두리나 면 중 하나가 배경화면과 갈린다(대비 ≥ 1.5)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35]) // Robolectric 최대 SDK(36) < targetSdk 37 — 다른 Robolectric 시험과 같게
class WidgetHeatEmptyCellTest {

    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun onlyZeroCellsWithBackgroundOff_useOutline() {
        assertTrue(FrequencyGlanceWidget.emptyOutline(0, backgroundOn = false))
        assertTrue(FrequencyGlanceWidget.emptyOutline(-1, backgroundOn = false)) // 단계 0으로 접힘
        for (v in 1..5) assertFalse(FrequencyGlanceWidget.emptyOutline(v, backgroundOn = false))
        for (v in 0..5) assertFalse(FrequencyGlanceWidget.emptyOutline(v, backgroundOn = true))
    }

    @Test
    fun zeroCell_staysVisibleOnLightMidAndDarkWallpapers() {
        val fill = ctx.getColor(R.color.widget_heat_empty_fill)
        val stroke = ctx.getColor(R.color.widget_heat_empty_stroke)
        // 흰 · 에뮬 기본(밝은 베이지 #EBEBE6) · 중간 회색 · 짙은 남색 · 검정
        val wallpapers = listOf(0xFFFFFFFF, 0xFFEBEBE6, 0xFF808080, 0xFF1A2340, 0xFF000000).map { it.toInt() }
        for (wp in wallpapers) {
            val onFill = ColorUtils.compositeColors(fill, wp)
            val onStroke = ColorUtils.compositeColors(stroke, wp)
            val best = maxOf(ColorUtils.calculateContrast(onFill, wp), ColorUtils.calculateContrast(onStroke, wp))
            assertTrue("wallpaper #${Integer.toHexString(wp)} contrast $best", best >= 1.5)
        }
    }
}
