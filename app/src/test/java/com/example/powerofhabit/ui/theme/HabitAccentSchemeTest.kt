package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * 2026-12-04 «색은 습관에서만»: 습관 맥락 화면은 [HabitColorTokens.accentScheme]로 M3 primary 계열을 그 습관의 색으로 덮고,
 * 샴페인골드는 앱 강조색이 아니라 습관 색 팔레트의 한 색이다.
 */
class HabitAccentSchemeTest {
    private val themes = listOf(DarkTokens, LightTokens)

    @Test
    fun accentScheme_replacesPrimaryFamily_withHabitColor_inBothThemes() {
        for (t in themes) {
            val base = t.toColorScheme()
            for ((hex, c) in PremiumMatteColors) {
                val s = t.accentScheme(base, c)
                // primary 계열 셋이 같은 습관색 하나이고, 앱 강조색(t.primary)이 남지 않는다
                assertEquals(hex, s.primary, s.secondary)
                assertEquals(hex, s.primary, s.tertiary)
                assertEquals(hex, t.accentForText(c), s.primary)
                if (c != t.primary) assertNotEquals(hex, t.primary, s.primary)
                // 바탕 위 글자(TextButton · 포커스 라벨)로 4.5:1
                assertTrue("dark=${t.isDark} $hex", HabitColorTokens.contrastRatio(s.primary, t.bgBase) >= 4.5f)
                // 선택 칩 면 위 글자 4.5:1
                assertTrue("dark=${t.isDark} $hex", HabitColorTokens.contrastRatio(s.onSecondaryContainer, s.secondaryContainer) >= 4.5f)
                // 바탕 · 면 · 글자 계단은 그대로(색이 바뀌는 자리는 강조 계열뿐)
                assertEquals(base.background, s.background)
                assertEquals(base.surface, s.surface)
                assertEquals(base.onSurface, s.onSurface)
            }
        }
    }

    @Test
    fun palette_containsChampagneGold_onceAndHexesAreUnique() {
        val hexes = PremiumMatteColors.map { it.first }
        assertEquals(1, hexes.count { it == ChampagneGoldHex })
        assertEquals("#D8C08E", ChampagneGoldHex)
        assertEquals(Color(0xFFD8C08E), PremiumMatteColors.first { it.first == ChampagneGoldHex }.second)
        assertEquals(hexes.size, hexes.toSet().size)
        // hex 문자열과 Color 값이 서로 같은 색이다
        for ((hex, c) in PremiumMatteColors) {
            assertEquals(hex, Color(0xFF000000L or hex.removePrefix("#").toLong(16)), c)
        }
    }

    @Test
    fun randomAssignment_canPickChampagneGold() {
        val picks = (0 until 3000).map { randomHabitColorHex(Random(it)) }.toSet()
        assertTrue(ChampagneGoldHex in picks)
    }

    @Test
    fun darkAppAccent_isNotChampagneGold_andFallbackIsHabitDefault() {
        assertNotEquals(Color(0xFFD8C08E), DarkTokens.primary)
        assertEquals(HabitOrange, HabitFallbackAccent)
    }
}
