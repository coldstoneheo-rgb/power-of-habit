package com.example.powerofhabit.ui.components.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Column(modifier = modifier.semantics { contentDescription = summary }) {
        Row {
            Canvas(modifier = Modifier.weight(1f).height((7 * ROW_DP).dp)) {
                val pitch = minOf(size.width / cols, size.height / 7f)
                val gap = pitch * 0.16f
                val cell = pitch - gap
                val radius = CornerRadius(cell * 0.22f, cell * 0.22f)
                val left = (size.width - pitch * cols) / 2f
                for (r in 0 until 7) for (c in 0 until cols) {
                    val v = counts.getOrNull(r)?.getOrNull(c) ?: 0
                    drawRoundRect(
                        color = ramp[HeatmapRamp.level(v)],
                        topLeft = Offset(left + c * pitch + gap / 2f, r * pitch + gap / 2f),
                        size = Size(cell, cell),
                        cornerRadius = radius
                    )
                }
            }
            Column(modifier = Modifier.width(18.dp)) {
                weekdays.forEach { d ->
                    Text(
                        d, color = labelColor, fontSize = 10.sp, textAlign = TextAlign.End,
                        modifier = Modifier.width(18.dp).height(ROW_DP.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = ROW_DP.sp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Row(modifier = Modifier.weight(1f)) {
                monthLabels.forEach { m ->
                    Text(
                        m.removeSuffix("월"), color = labelColor, textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.width(18.dp))
        }
    }
}

private const val ROW_DP = 22
