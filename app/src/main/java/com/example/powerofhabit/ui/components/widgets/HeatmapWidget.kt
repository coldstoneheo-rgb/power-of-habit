package com.example.powerofhabit.ui.components.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.powerofhabit.ui.theme.HabitTheme
import com.example.powerofhabit.ui.theme.HeatmapRamp

/**
 * 앱 상세 «연간 빈도» 잔디맵 — 가로 = 달(그 해 1 ~ 12월) · 세로 = 요일(일 ~ 토) · 칸 = 그 달 그 요일에 해낸 날 수(0 ~ 5).
 * 칸은 크기가 같은 둥근 모서리 정사각, 값은 습관색의 진하기 6단계([HeatmapRamp] · 홈 위젯 «빈도»와 같은 함수).
 * 값 0인 칸도 자리가 보인다(0단계 = 바탕보다 조금 다른 무채색).
 */
@Composable
fun HeatmapWidget(
    counts: List<List<Int>>,          // 7행(요일 · 일요일 = 0) × N열(달)
    monthLabels: List<String>,
    themeColor: Color,
    background: Color,
    modifier: Modifier = Modifier,
    summary: String = "",
) {
    val cols = counts.firstOrNull()?.size ?: 0
    if (cols == 0) return
    val ramp = HeatmapRamp.levels(themeColor, background)
    val labelColor = HabitTheme.colors.textSecondary
    val weekdays = listOf("일", "월", "화", "수", "목", "금", "토")
    // 칸 간격(pitch)을 먼저 정하고 칸 · 요일 글자 · 달 글자를 모두 그 간격에 맞춘다 — 어느 폭에서도 글자가 제 열 · 제 행에 온다.
    BoxWithConstraints(modifier = modifier.semantics { contentDescription = summary }) {
        val pitch = minOf((maxWidth - LABEL_W.dp) / cols, MAX_PITCH_DP.dp)
        Column {
            Row {
                Canvas(modifier = Modifier.width(pitch * cols).height(pitch * 7)) {
                    val p = size.width / cols
                    val gap = p * 0.16f
                    val cell = p - gap
                    val radius = CornerRadius(cell * 0.22f, cell * 0.22f)
                    for (r in 0 until 7) for (c in 0 until cols) {
                        val v = counts.getOrNull(r)?.getOrNull(c) ?: 0
                        drawRoundRect(
                            color = ramp[HeatmapRamp.level(v)],
                            topLeft = Offset(c * p + gap / 2f, r * p + gap / 2f),
                            size = Size(cell, cell),
                            cornerRadius = radius
                        )
                    }
                }
                Column(modifier = Modifier.width(LABEL_W.dp)) {
                    weekdays.forEach { d ->
                        Box(modifier = Modifier.width(LABEL_W.dp).height(pitch), contentAlignment = Alignment.CenterEnd) {
                            Text(d, color = labelColor, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row {
                monthLabels.forEach { m ->
                    Text(
                        m.removeSuffix("월"), color = labelColor, textAlign = TextAlign.Center, maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        modifier = Modifier.width(pitch)
                    )
                }
            }
        }
    }
}

private const val LABEL_W = 18
private const val MAX_PITCH_DP = 26
