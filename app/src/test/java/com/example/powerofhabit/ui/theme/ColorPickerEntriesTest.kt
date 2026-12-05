package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** 팔레트 밖 저장 색은 색 고르기 맨 앞 1칸(2026-12-05 회의 · 지금 main의 «선택 표시 없음» 결함 수리). */
class ColorPickerEntriesTest {

    @Test
    fun offPaletteSavedColor_isPrependedOnce() {
        for (hex in listOf("#FF9800", "#42A5F5", "#ff9800")) {
            val list = colorPickerEntries(hex)
            assertEquals(PremiumMatteColors.size + 1, list.size)
            assertEquals(hex, list.first().first)
            assertEquals(PremiumMatteColors, list.drop(1))
        }
        assertEquals(Color(0xFFFF9800), colorPickerEntries("#FF9800").first().second)
    }

    @Test
    fun paletteColor_newHabit_orUnreadable_keepPaletteAsIs() {
        val first = PremiumMatteColors.first().first
        for (hex in listOf(first, first.lowercase(), null, "", "  ", "nope", "#12345", "#GG0000")) {
            assertSame("값 $hex", PremiumMatteColors, colorPickerEntries(hex))
        }
    }

    @Test
    fun parseHex_readsSixAndEightDigits() {
        assertEquals(Color(0xFF3F51B5), parseHexColorOrNull("#3F51B5"))
        assertEquals(Color(0x803F51B5), parseHexColorOrNull("#803F51B5"))
    }

    /** 화면 연결 고정(JVM 시험이 화면을 그리지 않으므로 소스로): 대화 상자가 저장 색을 넘겨 [colorPickerEntries]를 쓰고, 수정 화면이 저장 색을 기억한다. */
    @Test
    fun editScreen_usesPickerEntriesWithSavedColor() {
        val src = java.io.File("src/main/java/com/example/powerofhabit/ui/screens/AddEditHabitScreen.kt").readText()
        org.junit.Assert.assertTrue(src.contains("colorPickerEntries(savedThemeHex)"))
        org.junit.Assert.assertTrue(src.contains("savedThemeHex = habit.themeColor"))
        org.junit.Assert.assertFalse(src.contains("PremiumMatteColors.chunked(6)"))
        org.junit.Assert.assertTrue(src.contains("\"현재 색 \$hex\""))
    }
}
