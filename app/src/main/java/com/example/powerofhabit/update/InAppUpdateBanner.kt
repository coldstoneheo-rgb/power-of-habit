package com.example.powerofhabit.update

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * 화면 아래쪽 띠 하나로 새 판 알림 · 내려받기 진행 · 다시 시작 안내를 보인다(앱 사용을 막지 않는다).
 * 앱 화면 위에 겹치지 않고 아래에 자리를 차지한다(MainActivity의 Column) — 화면 맨 아래 내용 · 단추가 가려지지 않는다.
 * [InAppUpdateState.Idle]이면 아무것도 그리지 않는다.
 */
@Composable
fun InAppUpdateBanner(
  state: InAppUpdateState,
  onAccept: () -> Unit,
  onPostpone: () -> Unit,
  onRestart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = state != InAppUpdateState.Idle,
    enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
    exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
    modifier = modifier,
  ) {
    Card(
      modifier = Modifier
        .navigationBarsPadding()
        .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp)
        .fillMaxWidth(),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
      Column(Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp)) {
        when (state) {
          InAppUpdateState.Available -> {
            BannerText("새 버전", "새 버전이 나왔습니다.")
            Buttons {
              TextButton(onClick = onPostpone) { Text("나중에", color = MaterialTheme.colorScheme.onSurfaceVariant) }
              Button(onClick = onAccept) { Text("받기") }
            }
          }
          is InAppUpdateState.Downloading -> {
            val pct = state.fraction?.let { (it * 100).toInt() }
            BannerText("새 버전 받는 중", if (pct != null) "$pct% 받았습니다." else "받기를 준비하고 있습니다.")
            Spacer(Modifier.height(8.dp))
            val progressModifier = Modifier.padding(end = 8.dp, bottom = 12.dp).fillMaxWidth()
            if (state.fraction != null) {
              LinearProgressIndicator(
                progress = { state.fraction },
                modifier = progressModifier,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
              )
            } else {
              LinearProgressIndicator(
                modifier = progressModifier,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
              )
            }
          }
          InAppUpdateState.Downloaded -> {
            BannerText("새 버전 준비 완료", "다시 시작하면 새 버전이 적용됩니다.")
            Buttons {
              TextButton(onClick = onPostpone) { Text("나중에", color = MaterialTheme.colorScheme.onSurfaceVariant) }
              Button(onClick = onRestart) { Text("다시 시작") }
            }
          }
          InAppUpdateState.Idle -> Unit
        }
      }
    }
  }
}

@Composable
private fun BannerText(title: String, body: String) {
  // 화면 읽기는 제목이 바뀔 때(상태가 바뀔 때)만 알린다 — 진행률 숫자가 바뀔 때마다 읽지 않는다.
  Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
  Text(body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp, end = 8.dp))
}

@Composable
private fun Buttons(content: @Composable () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
    verticalAlignment = Alignment.CenterVertically,
  ) { content() }
}
