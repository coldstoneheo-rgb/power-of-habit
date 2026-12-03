package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.powerofhabit.widget.WidgetPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «빈도» 잔디맵 색 단계 규칙(설계 §4 · 덧붙임 1 완료 조건 8): 6단계(0 ~ 5) · 이웃 단계 L* 차 ≥ 12 · 0단계와 1단계 명암비 ≥ 1.5:1 ·
 * 모두 불투명 · 낮 / 밤 바탕 · 습관색을 바꿔도(밝은 · 어두운 · 무채 · 원색) 같은 규칙.
 */
class HeatmapRampTest {

    private val habitColors = listOf(
        Color(0xFFFF9800), // 기본 오렌지
        Color(0xFFC2B280), // 샴페인 골드
        Color(0xFF0D47A1), // 짙은 파랑(어두운 바탕에서 어려운 쪽)
        Color(0xFFFFEB3B), // 노랑(밝은 바탕에서 어려운 쪽)
        Color(0xFF4CAF50), Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFF795548),
        Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFF808080)
    )

    private val backgrounds = mapOf(
        "위젯 낮" to WidgetPalette.light.background,
        "위젯 밤" to WidgetPalette.dark.background,
        "앱 낮 카드" to LightTokens.bgLayer2,
        "앱 밤 카드" to DarkTokens.bgLayer2,
    )

    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance(); val lb = b.luminance()
        return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
    }

    @Test
    fun sixLevels_opaque_neighbourLightnessGapAtLeast12_everyHabitColor_dayAndNight() {
        for ((name, bg) in backgrounds) for (accent in habitColors) {
            val lv = HeatmapRamp.levels(accent, bg)
            assertEquals(6, lv.size)
            lv.forEach { assertEquals("$name 불투명", 1f, it.alpha, 0f) }
            val ls = lv.map { HeatmapRamp.lightness(it) }
            for (k in 1 until lv.size) {
                val gap = kotlin.math.abs(ls[k] - ls[k - 1])
                assertTrue("$name ${accent} 단계 ${k - 1}→$k L* 차 $gap", gap >= 12f)
            }
            // 진할수록 바탕에서 멀어진다(낮 = 어둡게 · 밤 = 밝게) — 단조
            val bgL = HeatmapRamp.lightness(bg)
            val dist = ls.map { kotlin.math.abs(it - bgL) }
            for (k in 1 until dist.size) assertTrue("$name 단조", dist[k] > dist[k - 1])
            val c01 = contrast(lv[0], lv[1])
            assertTrue("$name ${accent} 0↔1 명암비 $c01", c01 >= 1.5f)
            // 0단계(빈 칸)도 바탕과 구분되는 자리
            assertTrue("$name 0단계 자리", kotlin.math.abs(ls[0] - bgL) >= 4f)
        }
    }

    @Test
    fun levelOfValue_clampsTo0to5() {
        assertEquals(0, HeatmapRamp.level(0)); assertEquals(0, HeatmapRamp.level(-1))
        assertEquals(3, HeatmapRamp.level(3)); assertEquals(5, HeatmapRamp.level(5)); assertEquals(5, HeatmapRamp.level(9))
    }

    @Test
    fun hueFollowsHabitColor_atTopLevel() {
        // 가장 진한 칸은 습관색의 색 기운을 띤다: 오렌지 → 빨강 성분 > 파랑 성분, 파랑 → 반대
        val orange = HeatmapRamp.levels(Color(0xFFFF9800), WidgetPalette.dark.background)[5]
        val blue = HeatmapRamp.levels(Color(0xFF1E88E5), WidgetPalette.dark.background)[5]
        assertTrue(orange.red > orange.blue)
        assertTrue(blue.blue > blue.red)
    }
}
