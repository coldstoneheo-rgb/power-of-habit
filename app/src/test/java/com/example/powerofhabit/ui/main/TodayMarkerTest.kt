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
        assertEquals("오늘 수요일 5일", TodayMarker.label("수", 5))
        // 라벨은 오늘 칸에만 · 요일 포함 · 칸마다 요일과 숫자를 한 번에 읽는다(merge)
        assertTrue(src.contains("semantics(mergeDescendants = true) { if (isToday) contentDescription = TodayMarker.label("))
    }

    @Test
    fun sameInkForAllDates_barOnlyToday() {
        // 잉크 = 바탕 위 기본 글자색(옛 강조색으로 돌아가는 변이를 잡는다)
        assertTrue(src.contains("val ink = MaterialTheme.colorScheme.onBackground"))
        // 숫자 4칸 모두 같은 잉크(오늘만 다른 색이면 이 줄이 깨진다)
        assertTrue(Regex("""text = date\.dayOfMonth\.toString\(\),\s+color = ink,""").containsMatchIn(src))
        // 막대는 오늘만 칠하고 다른 날은 같은 자리를 투명으로 비운다(뒤집힘 · 빠짐을 잡는다)
        assertTrue(src.contains(".background(if (isToday) ink else Color.Transparent)"))
        assertTrue(src.contains("val isToday = date == today"))
    }
}
