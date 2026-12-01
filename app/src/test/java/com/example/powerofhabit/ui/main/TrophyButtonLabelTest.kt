package com.example.powerofhabit.ui.main

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.example.powerofhabit.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 홈 상단 🏆 단추: 화면 읽기가 이모지 대신 «업적 배지 보관함»을 읽고, 누르면 배지 화면으로 간다. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "ko-rKR-w360dp-h780dp-xxhdpi")
class TrophyButtonLabelTest {

    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun trophyButton_hasReadableName_andOpensBadges() {
        val label = "업적 배지 보관함"
        rule.waitUntil("🏆 단추 표시", 10_000) {
            rule.onAllNodes(hasContentDescription(label) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()
        }
        // 병합된 단추 노드 하나가 이름을 가진다 — 이모지 글자는 읽기 트리에 남지 않는다
        val merged = rule.onAllNodes(hasContentDescription(label) and hasClickAction()).fetchSemanticsNodes()
        assertEquals(1, merged.size)
        assertEquals(null, merged.single().config.getOrNull(SemanticsProperties.Text))
        assertEquals(0, rule.onAllNodes(hasText("🏆")).fetchSemanticsNodes().size)

        rule.onNodeWithContentDescription(label).performClick()
        rule.waitUntil("배지 화면", 10_000) {
            rule.onAllNodes(hasText(label)).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
