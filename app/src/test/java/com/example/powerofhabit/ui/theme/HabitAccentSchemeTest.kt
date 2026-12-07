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
    private val HabitEntityDefault = "#FF9800"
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

    /** LC 결정 2026-12-04: 밤 3.0 미만 색(#3F51B5)은 빼지 않고 선 · 점 · 조작 요소만 보정. 라이트 · 면은 그대로. */
    @Test
    fun markColor_liftsOnlyLowContrastColors_atNight_andLeavesLightAlone() {
        for ((hex, c) in PremiumMatteColors) {
            for (bg in listOf(DarkTokens.bgBase, DarkTokens.bgLayer2)) {
                val m = DarkTokens.markColor(c, bg)
                assertTrue("$hex", HabitColorTokens.contrastRatio(m, bg) >= HabitColorTokens.MARK_MIN)
                if (HabitColorTokens.contrastRatio(c, bg) >= HabitColorTokens.MARK_MIN) assertEquals(hex, c, m)
            }
            assertEquals("라이트는 원색", c, LightTokens.markColor(c))
        }
        val blue = Color(0xFF3F51B5)
        assertTrue(HabitColorTokens.contrastRatio(blue, DarkTokens.bgBase) < 3f) // 2.61
        assertNotEquals(blue, DarkTokens.markColor(blue))
        // 밤 바탕 · 카드에서 보정되는 색은 클래식 블루 하나
        val changed = PremiumMatteColors.filter { (_, c) -> DarkTokens.markColor(c, DarkTokens.bgLayer2) != c }.map { it.first }
        assertEquals(listOf("#3F51B5"), changed)
    }

    /** LC 결정 2026-12-04(㉤3): 습관색 면 위 글자는 팔레트 전부 · 낮밤 모두 4.5:1 이상 — 원색 면(타일 · 머리띠)과 M3 primary 면(단추) 둘 다. */
    @Test
    fun onAccent_isReadable_onEveryHabitColorSurface() {
        for ((hex, c) in PremiumMatteColors + (HabitEntityDefault to HabitOrange)) {
            val surfaces = listOf(c, DarkTokens.accentScheme(DarkTokens.toColorScheme(), c).primary, LightTokens.accentScheme(LightTokens.toColorScheme(), c).primary)
            for (s in surfaces) {
                for (t in listOf(DarkTokens, LightTokens)) {
                    val r = HabitColorTokens.contrastRatio(t.onAccent(s), s)
                    assertTrue("$hex on $s ratio=$r", r >= 4.5f)
                }
            }
        }
        // 대비가 큰 쪽을 고른다: 핫핑크 계열 원색 면은 어두운 잉크
        assertEquals(HabitColorTokens.INK_DARK, DarkTokens.onAccent(Color(0xFFF06292)))
        assertEquals(HabitColorTokens.INK_LIGHT, DarkTokens.onAccent(Color(0xFF3F51B5)))
    }

    @Test
    fun darkAppAccent_isNotChampagneGold_andFallbackIsHabitDefault() {
        assertNotEquals(Color(0xFFD8C08E), DarkTokens.primary)
        assertEquals(HabitOrange, HabitFallbackAccent)
    }
}
