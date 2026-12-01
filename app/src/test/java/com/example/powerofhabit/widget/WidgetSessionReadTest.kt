package com.example.powerofhabit.widget

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 재발 방지(2026-12-01): Glance 위젯은 provideContent 앞의 코드를 세션마다 한 번만 실행한다.
 * 위젯을 놓는 순간 시작된 세션이 살아 있는 동안 설정 화면이 습관을 골라도, 앞에서 읽은 값이 남아 «습관 선택»이 그대로였다.
 * 그래서 위젯은 습관 선택(Glance 상태)과 DB를 composition 안(currentState · Flow)에서 읽어야 한다.
 * 릴리스 R8 쪽 재발 방지는 app/build.gradle.kts `verifyReleaseKeeps`.
 */
class WidgetSessionReadTest {
    private val widgetDir = File("src/main/java/com/example/powerofhabit/widget")
    private val glanceWidgets = widgetDir.listFiles { f -> f.name.endsWith("GlanceWidget.kt") }.orEmpty().toList()

    @Test
    fun glanceWidgetsExist() {
        assertTrue("위젯 파일을 못 찾음: ${widgetDir.absolutePath}", glanceWidgets.size >= 3)
    }

    @Test
    fun widgetsDoNotReadStateOutsideComposition() {
        for (f in glanceWidgets) {
            val src = f.readText()
            assertTrue("${f.name}: getAppWidgetState는 세션 시작 때 한 번만 읽힌다 — currentState를 쓴다", "getAppWidgetState(" !in src)
            if ("HabitWidgets.HABIT_ID" in src) { // 위젯마다 습관을 고르는 위젯(1×1 · 2×2). «오늘 목록»은 전체 습관이라 상태가 없다
                assertTrue("${f.name}: 습관 선택은 provideContent 안 currentState로 읽는다", "currentState(HabitWidgets.HABIT_ID)" in src)
            }
            assertTrue("${f.name}: Flow.first()로 한 번 읽으면 갱신이 안 된다", ".first()" !in src)
        }
    }
}
