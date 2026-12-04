package com.example.powerofhabit.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.example.powerofhabit.ui.theme.DarkTokens
import com.example.powerofhabit.ui.theme.HabitColorTokens
import com.example.powerofhabit.ui.theme.LightTokens

/**
 * 홈 화면 위젯 색의 **한 곳**(2026-12-01 · 테마 A: 시스템 낮/밤을 따른다).
 *
 * - 밤 = 지금까지의 위젯 모습 그대로(85% 웜 블랙 바탕 · 다크 토큰 잉크 · 습관색 원색).
 * - 낮 = 옅은 바탕(92% bgBase) · 진한 잉크. 습관색 글자 · 표시는 옅은 바탕에서 4.5:1이 될 때까지 어둡게 당긴다
 *   ([HabitColorTokens.accentForText] — 앱 라이트 화면과 같은 규칙).
 * - 바탕은 반투명이라 뒤의 배경화면에 따라 실제 색이 바뀐다. 대비는 **가장 나쁜 배경화면**(낮 바탕 뒤 검정 · 밤 바탕 뒤 흰색)에
 *   합성한 색으로 잰다([worstBackdrop]).
 * - 위젯 바탕 drawable(`res/values` · `values-night`의 `widget_colors.xml` → `drawable/widget_bg.xml`)은 여기 [WidgetTones.background] 값을 옮겨 적은 것이다.
 *   두 값이 같은지는 단위 시험(WidgetPaletteTest)이 지킨다.
 *
 * Glance에서는 [HabitWidgets.Colors]가 낮/밤 두 값을 `ColorProvider(day, night)`로 묶어 넘긴다.
 * API 31+에서는 두 값이 RemoteViews에 함께 실려 런처가 시스템 테마에 맞춰 고른다(다시 그리기 없이).
 */
class WidgetTones internal constructor(
    val isDark: Boolean,
    /** 위젯 바탕(알파 포함). drawable `widget_bg`의 색. */
    val background: Color,
    val ink: Color,
    val inkMuted: Color,
    /** 미완료 ✕ · 기록 없는 수치(«0» · «–»). 표시(그래픽)라 3:1 기준. */
    val inkDisabled: Color,
    val skip: Color,
    val fail: Color,
    private val tokens: HabitColorTokens
) {
    /**
     * 빈 칸 · 빈 점. 반투명(45%)을 **바탕 위에 미리 섞은 불투명 색**으로 둔다 — Glance 낮/밤 tint에 알파가 있으면
     * 시스템 밤에서도 낮 색으로 그려졌다(2026-12-02 R8 에뮬레이터: 밤 빈 칸이 낮과 같은 밝은 회색 194).
     */
    val dotEmpty: Color get() = inkDisabled.copy(alpha = 0.45f).compositeOver(background.copy(alpha = 1f))

    /** 대비를 잴 때 쓰는 가장 나쁜 경우의 바탕(반투명 바탕을 반대색 배경화면 위에 합성). */
    val worstBackdrop: Color get() = background.compositeOver(if (isDark) Color.White else Color.Black)

    /**
     * 습관색 글자 · 완료 표시 · 달력 성공 점(선 · 점 · 글자 — 면 아님). 낮은 옅은 바탕에서 4.5:1로 보정.
     * 밤은 위젯 기본 바탕(다크 bgBase) 위 3.0:1 보정([HabitColorTokens.markColor] · 2026-12-04) — 실제로 바뀌는 색은 `#3F51B5` 하나.
     * 막대 · 이력 칸은 [HabitWidgets.Colors.face](밤 원색) · 체크 타일은 [HabitWidgets.Colors.fill](원색)을 쓴다.
     */
    fun accent(accent: Color): Color = if (isDark) tokens.markColor(accent, tokens.bgBase) else tokens.accentForText(accent, worstBackdrop)

    /** 기준미달 수행: 앱과 같은 함수. 밤은 지금과 같이 다크 토큰 기본 바탕 기준. */
    fun partial(accent: Color): Color =
        if (isDark) tokens.partialAccent(accent) else tokens.partialAccent(accent, worstBackdrop)

    /** 습관색으로 채운 타일 위의 잉크(성공 타일). 타일 색은 낮 · 밤 모두 원색. */
    fun onAccent(accent: Color): Color = tokens.onAccent(accent)
}

object WidgetPalette {
    val dark = WidgetTones(
        isDark = true,
        // 85% bgBase(다크 = 차콜 기본 벌). res 값(widget_colors · drawable-night 미리보기)과 같은지 WidgetPaletteTest가 확인
        background = Color((0xD9 shl 24) or (DarkTokens.bgBase.toArgb() and 0xFFFFFF)),
        ink = DarkTokens.textPrimary,
        inkMuted = DarkTokens.textSecondary,
        inkDisabled = DarkTokens.textDisabled,
        skip = DarkTokens.statusSkip,
        fail = DarkTokens.statusFail,
        tokens = DarkTokens
    )

    val light = WidgetTones(
        isDark = false,
        background = Color(0xEBF4F4F6), // 92% bgBase(라이트) — 사진 배경화면에서도 진한 글자가 읽히게 85%보다 조금 진하게
        ink = LightTokens.textPrimary,
        // 앱 라이트 토큰(6B6B75 · B5B5BD)은 흰 카드 기준이라 반투명 위젯 바탕(최악 E0E0E2)에서 4.0 · 1.6으로 모자란다 → 위젯 전용으로 한 단 진하게.
        inkMuted = Color(0xFF5E5E68),    // 글자 4.5:1 이상
        inkDisabled = Color(0xFF7A7A84), // 표시 3:1 이상
        skip = Color(0xFF5E5E68),
        fail = LightTokens.statusFail,
        tokens = LightTokens
    )
}
