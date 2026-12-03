package com.example.powerofhabit.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.powerofhabit.data.local.SettingsManager

/**
 * 홈 위젯 바탕 불투명도(2026-12-02 · 사용자 지시 «투명도 조절 기능»).
 *
 * - 앱 설정의 값은 «위젯 기본 불투명도»다: 위젯 설정에서 따로 정하지 않은 위젯과 새로 놓는 위젯의 첫 값(12-03부터 · [WidgetStyle]).
 *   위젯마다 정한 값은 그 위젯의 Glance 상태에 있다.
 * - 바탕만 바뀐다. 글자 · 표시(체크 · 점 · 완료 타일)는 그대로다.
 * - 값은 «지금 바탕 알파에 곱하는 비율(%)»이다. 기본 100 = 지금 모습(낮 92% · 밤 85%) 그대로이고,
 *   불투명(200)은 곱한 값이 1을 넘어 완전히 불투명해진다. 낮/밤의 기본 진하기 차이는 모든 단계에서 유지된다.
 */
object WidgetOpacity {
    const val DEFAULT = 100
    const val OPAQUE = 200

    /** 고르기 순서(투명 → 불투명). 설정 화면의 슬라이더 칸과 같은 순서. */
    val levels: List<Int> = listOf(0, 25, 50, 75, DEFAULT, OPAQUE)

    fun label(level: Int): String = when (level) {
        0 -> "투명"
        DEFAULT -> "기본"
        OPAQUE -> "불투명"
        else -> "$level%"
    }

    /** 저장된 값이 목록에 없으면(옛 값 · 손상) 기본으로 본다. */
    fun normalize(level: Int): Int = if (level in levels) level else DEFAULT

    /** 기본 바탕(알파 포함)에 단계를 적용한 색. */
    fun apply(base: Color, level: Int): Color {
        val l = normalize(level)
        return base.copy(alpha = (base.alpha * l / 100f).coerceIn(0f, 1f))
    }

    /** Glance(컴포지션 밖)에서 읽는다 — 앱 설정과 같은 SharedPreferences. */
    fun read(context: Context): Int = normalize(SettingsManager.readWidgetOpacity(context))

    /**
     * 위젯 컴포지션 안에서 지금 단계를 구독한다 — 설정을 바꾸면 살아 있는 Glance 세션도 다시 그린다.
     * (update() 호출만으로는 상태 변화가 없는 세션이 다시 그려지지 않는다 · 2026-12-02 실측.)
     */
    @Composable
    fun current(context: Context): Int {
        val level by remember { SettingsManager.widgetOpacityFlow(context.applicationContext) }
            .collectAsState(initial = read(context))
        return normalize(level)
    }
}
