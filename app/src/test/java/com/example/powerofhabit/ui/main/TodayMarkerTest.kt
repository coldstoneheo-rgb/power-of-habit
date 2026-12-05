package com.example.powerofhabit.ui.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 홈 목록 머리 «오늘» = 색이 아니라 숫자 밑 막대(2026-12-05 회의). */
class TodayMarkerTest {
    private val src = File("src/main/java/com/example/powerofhabit/ui/main/MainScreen.kt").readText()

    @Test
    fun todayIsNotColoredDifferently() {
        // 옛 규칙: 오늘 숫자만 accentForText(primary) — #84 뒤 다크에서 다른 날보다 옅었다.
        assertFalse(src.contains("if (date == today) HabitTheme.colors.accentForText"))
    }

    @Test
    fun barIsVisibleShapeNotHairline_andLabelSaysToday() {
        assertTrue(TodayMarker.HEIGHT_DP >= 2)
        assertTrue(TodayMarker.WIDTH_DP in 10..20)
        assertTrue(src.contains("TodayMarker.label(date.dayOfMonth)"))
        assertEquals("오늘 5일", TodayMarker.label(5))
        // 막대는 오늘만 · 숫자와 같은 잉크, 숫자 4칸은 같은 잉크(막대가 빠지거나 다른 날에 붙는 변이를 잡는다)
        assertTrue(src.contains(".background(if (isToday) ink else Color.Transparent)"))
        assertTrue(src.contains("text = date.dayOfMonth.toString(),
                                color = ink,") || src.contains("color = ink,"))
    }
}
