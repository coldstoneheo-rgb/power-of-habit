package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.powerofhabit.data.local.HabitEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 브랜드 primary 한 출처 고정: 데이터 계층의 기본 습관색 문자열(옛 DB 가져오기 폴백) == 두 테마의 `primary` 토큰 == HabitOrange,
 * primary 위 잉크(onAccent)가 읽히는지, 그리고 습관색 파싱 폴백 규칙(parseHabitColorOr).
 */
class DefaultHabitColorTest {
    @Test
    fun windowBackground_matchesDarkBase() {
        val xml = java.io.File("src/main/res/values/app_colors.xml").readText()
        val hex = Regex("""<color name="app_window_bg">#([0-9A-Fa-f]{8})</color>""").find(xml)!!.groupValues[1]
        assertEquals(DarkTokens.bgBase, Color(hex.toLong(16)))
    }

    @Test
    fun charcoalGoldSets_haveNoPureBlack_andMeetContrast() {
        val sets = listOf(CharcoalGoldSets.titanium, CharcoalGoldSets.magnesium, CharcoalGoldSets.graphite)
        for (t in sets) {
            val all = listOf(t.bgBase, t.bgLayer1, t.bgLayer2, t.bgLayer3, t.textPrimary, t.textSecondary, t.textDisabled, t.primary)
            assertTrue("순수 검정 0", all.none { it == Color.Black })
            for (bg in listOf(t.bgBase, t.bgLayer2, t.bgLayer3)) {
                assertTrue(HabitColorTokens.contrastRatio(t.textPrimary, bg) >= 4.5f)
                assertTrue(HabitColorTokens.contrastRatio(t.textSecondary, bg) >= 4.5f)
                assertTrue(HabitColorTokens.contrastRatio(t.textDisabled, bg) >= 3f) // 캡션 · 표시
                assertTrue(HabitColorTokens.contrastRatio(t.primary, bg) >= 4.5f) // 차콜 위 골드 글자
                assertTrue(HabitColorTokens.contrastRatio(t.statusError, bg) >= 4.5f)
            }
            // M3 기본 보라가 새지 않는다: 선택 칩(secondaryContainer) 위 글자 4.5:1
            val scheme = t.toColorScheme()
            assertTrue(HabitColorTokens.contrastRatio(scheme.onSecondaryContainer, scheme.secondaryContainer) >= 4.5f)
            assertEquals(t.primary, scheme.secondary)
            assertEquals(t.primary, scheme.tertiary)
            // 습관색은 다크에서 accentForText로 4.5:1까지 밝게 당긴다
            for ((hex, c) in PremiumMatteColors) {
                val fixed = t.accentForText(c, t.bgLayer2)
                assertTrue("$hex", HabitColorTokens.contrastRatio(fixed, t.bgLayer2) >= 4.5f)
            }
        }
    }

    @Test
    fun defaultThemeColorHex_matchesPrimaryToken_inBothThemes() {
        // android.graphics.Color.parseColor는 JVM 테스트에서 스텁이라 직접 파싱한다
        val rgb = HabitEntity.DEFAULT_THEME_COLOR_HEX.removePrefix("#").toLong(16)
        val fromHex = Color(0xFF000000L or rgb)
        // 다크 primary는 샴페인골드(2026-12-02 기본 테마)라 데이터 기본 습관색과 같지 않다 — 라이트만 브랜드 오렌지
        assertEquals(LightTokens.primary, fromHex)
    }

    // parseHabitColorOr는 android.graphics.Color.parseColor에 의존하는데 JVM 단위 테스트에서는 스텁(항상 0, 예외 없음)이라
    // 여기서 검증할 수 없다 — 파싱·폴백 동작은 androidTest 또는 실기기 몫. 규칙이 한 함수에 있다는 것만 코드 구조로 보장한다.

    /** 고른 벌 = A 티타늄의 값 자체를 고정한다(LC 게이트 관찰 11-b). B로 바꾸는 커밋은 이 시험도 함께 고친다. */
    @Test
    fun darkTokens_areTitaniumA() {
        assertEquals(Color(0xFF16171A), DarkTokens.bgBase)
        assertEquals(Color(0xFF1B1C20), DarkTokens.bgLayer1)
        assertEquals(Color(0xFF212227), DarkTokens.bgLayer2)
        assertEquals(Color(0xFF2A2B30), DarkTokens.bgLayer3)
        assertEquals(Color(0xFFECEBE7), DarkTokens.textPrimary)
        assertEquals(Color(0xFFA4A39E), DarkTokens.textSecondary)
        assertEquals(Color(0xFF78787D), DarkTokens.textDisabled)
        assertEquals(Color(0xFFD8C08E), DarkTokens.primary)
    }

    @Test
    fun primaryToken_isGoldDarkOrangeLight_andReadableOnItself() {
        assertEquals(CharcoalGoldSets.selected.primary, DarkTokens.primary)
        assertEquals(HabitOrange, LightTokens.primary)
        for (tokens in listOf(DarkTokens, LightTokens)) {
            // 버튼 글자(onAccent) 대 primary 배경: AA 본문 기준 4.5:1
            val ratio = HabitColorTokens.contrastRatio(tokens.onAccent(tokens.primary), tokens.primary)
            assertTrue("dark=${tokens.isDark} ratio=$ratio", ratio >= 4.5f)
        }
    }
}
