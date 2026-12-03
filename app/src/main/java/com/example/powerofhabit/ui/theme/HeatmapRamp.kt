package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces

/**
 * «빈도» 잔디맵(앱 상세 «연간 빈도» · 홈 위젯 «빈도»)의 칸 색 단계 — 두 곳이 이 함수 하나를 쓴다.
 *
 * 값 = 그 달 그 요일에 해낸 날 수(0 ~ 5). 단계 = 값 그대로 6단계(0 = 빈 칸 자리 · 5 = 가장 진함).
 * - 색상(hue)은 습관색에서 가져오고, 단계는 **밝기(CIE L\*)로만** 가른다 → 적록 · 청황 색약에서도 읽힌다(설계 §4).
 * - 0단계 = 바탕보다 [EMPTY_DL]만큼 다른 무채색(자리만 보이게) · 1 ~ 5단계 = 바탕에서 [FIRST_DL] · 그다음 [STEP_DL]씩 멀어진다.
 *   낮(밝은 바탕)은 진할수록 어둡게 · 밤(어두운 바탕)은 진할수록 밝게.
 * - 바탕이 반투명이어도 불투명으로 보고 계산하고, 결과도 **불투명**이다(위젯 tint에 알파가 있으면 밤에도 낮 색이 되는 12-02 함정).
 * - 습관색이 너무 어둡거나 밝아 목표 밝기에 닿지 않으면 L\*만 옮기고 a\* · b\*(색 기운)는 유지한다 — 그래서 어떤 습관색이든 같은 규칙.
 *
 * 기준(시험 `HeatmapRampTest`가 고정): 이웃 단계 L\* 차 ≥ 12 · 0단계와 1단계 명암비 ≥ 1.5:1 · 낮/밤 · 습관색 여러 개.
 */
object HeatmapRamp {
    const val LEVELS = 6
    const val MAX_VALUE = LEVELS - 1

    private const val EMPTY_DL = 5f
    private const val FIRST_DL = 24f
    private const val STEP_DL = 12.5f

    /** [accent] 습관색 · [background] 칸이 놓이는 바탕 → 0 ~ 5 단계 색 6개(불투명). */
    fun levels(accent: Color, background: Color): List<Color> {
        val bg = background.copy(alpha = 1f).convert(ColorSpaces.CieLab)
        val acc = accent.copy(alpha = 1f).convert(ColorSpaces.CieLab)
        val bgL = bg.component1()
        val dark = bgL < 50f           // 어두운 바탕이면 진할수록 밝게
        val dir = if (dark) 1f else -1f
        return List(LEVELS) { k ->
            if (k == 0) {
                lab(bgL + dir * EMPTY_DL, 0f, 0f)
            } else {
                val dl = FIRST_DL + STEP_DL * (k - 1)
                val t = k / MAX_VALUE.toFloat()          // 색 기운은 단계가 오를수록 습관색에 가깝게
                lab(bgL + dir * dl, acc.component2() * t, acc.component3() * t)
            }
        }
    }

    /** 값(그 달 그 요일에 해낸 날 수) → 단계 0 ~ 5. 한 달의 한 요일은 많아야 5번이라 값이 곧 단계다. */
    fun level(value: Int): Int = value.coerceIn(0, MAX_VALUE)

    /** L\*는 그대로 두고 sRGB 밖이면 a\* · b\*를 줄여 안으로 넣는다(밝기 차를 지키는 쪽). */
    private fun lab(l: Float, a: Float, b: Float): Color {
        val lc = l.coerceIn(0f, 100f)
        var scale = 1f
        repeat(12) {
            val c = Color(lc, a * scale, b * scale, 1f, ColorSpaces.CieLab).convert(ColorSpaces.Srgb)
            if (c.red in 0f..1f && c.green in 0f..1f && c.blue in 0f..1f && inGamut(lc, a * scale, b * scale)) return c
            scale *= 0.8f
        }
        return Color(lc, 0f, 0f, 1f, ColorSpaces.CieLab).convert(ColorSpaces.Srgb)
    }

    /** Compose의 convert는 결과를 0 ~ 1로 자르므로, 잘렸는지는 되돌려 L\*가 같은지로 본다. */
    private fun inGamut(l: Float, a: Float, b: Float): Boolean {
        val s = Color(l, a, b, 1f, ColorSpaces.CieLab).convert(ColorSpaces.Srgb)
        val back = s.convert(ColorSpaces.CieLab)
        return kotlin.math.abs(back.component1() - l) < 0.8f &&
            kotlin.math.abs(back.component2() - a) < 1.5f &&
            kotlin.math.abs(back.component3() - b) < 1.5f
    }

    /** CIE L\*(시험 · 문서용). */
    fun lightness(c: Color): Float = c.copy(alpha = 1f).convert(ColorSpaces.CieLab).component1()
}
