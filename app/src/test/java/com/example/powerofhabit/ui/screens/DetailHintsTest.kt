package com.example.powerofhabit.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 2026-12-05 회의: 상세 안내는 낱말 한 줄 · 💡 없음 · «EMA» 없음. */
class DetailHintsTest {
    private val all = listOf(DetailHints.SCORE_LABEL, DetailHints.SCORE, DetailHints.CALENDAR)

    @Test
    fun hints_haveNoBulbNoJargon_andAreShort() {
        for (t in all) {
            assertFalse("💡 없음: $t", t.contains("💡"))
            assertFalse("EMA 없음: $t", t.contains("EMA"))
            assertFalse("문장 끝 마침표 없음(낱말 꼴): $t", t.endsWith("."))
            assertTrue("한 줄(20자 이하): $t", t.length <= 20)
        }
        assertEquals("점수", DetailHints.SCORE_LABEL)
        assertEquals("최근 기록일수록 크게 반영", DetailHints.SCORE)
        assertEquals("날짜를 눌러 기록 고치기", DetailHints.CALENDAR)
    }

    @Test
    fun detailScreenSource_hasNoOldHintSentences() {
        val src = File("src/main/java/com/example/powerofhabit/ui/screens/HabitDetailScreen.kt").readText()
        assertFalse(src.contains("\"EMA 점수\""))
        assertFalse(src.contains("가중치를 둔 습관 형성 정도"))
        assertFalse(src.contains("💡 날짜를 누르면"))
        // 세 문구가 화면에 실제로 쓰인다(상수만 남고 줄이 빠지는 변이를 잡는다)
        for (ref in listOf("text = DetailHints.SCORE_LABEL", "text = DetailHints.SCORE,", "text = DetailHints.CALENDAR")) {
            assertTrue("화면에 $ref", src.contains(ref))
        }
    }
}
