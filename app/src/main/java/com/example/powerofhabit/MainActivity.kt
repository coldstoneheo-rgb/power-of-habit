package com.example.powerofhabit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.example.powerofhabit.widget.HabitWidgets
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.powerofhabit.data.local.SettingsManager
import com.example.powerofhabit.ui.theme.PowerOfHabitTheme
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import com.example.powerofhabit.update.InAppUpdateState
import com.example.powerofhabit.update.AppUpdateManagers
import com.example.powerofhabit.update.InAppUpdateBanner
import com.example.powerofhabit.update.InAppUpdateController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

  @Inject
  lateinit var settingsManager: SettingsManager

  /** 새 판 알림 · 진행 · 다시 시작(Play 인앱 업데이트 · 유연한 흐름). 실패는 조용히 지나간다. */
  private val updates by lazy { InAppUpdateController(runCatching { AppUpdateManagers.create(this) }.getOrNull()) }
  private val updateFlowLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
    updates.onFlowResult(it.resultCode)
  }

  override fun onStart() {
    super.onStart()
    updates.start()
  }

  override fun onResume() {
    super.onResume()
    updates.check()
  }

  override fun onStop() {
    updates.stop()
    super.onStop()
  }

  override fun onDestroy() {
    updates.dispose() // 동의 뒤 유예 예약을 지운다(사라진 화면에서 아무것도 하지 않게)
    super.onDestroy()
  }

  /** 위젯 탭으로 열린 경우 바로 보여줄 습관. 소비되면 -1. */
  private var pendingHabitId by mutableIntStateOf(-1)

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    pendingHabitId = intent.getIntExtra(HabitWidgets.EXTRA_HABIT_ID, -1)
  }

  @OptIn(ExperimentalLayoutApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // 회전·프로세스 복원 시에는 백스택이 복원되므로 딥링크를 다시 적용하지 않는다.
    if (savedInstanceState == null) {
      pendingHabitId = intent?.getIntExtra(HabitWidgets.EXTRA_HABIT_ID, -1) ?: -1
    }

    enableEdgeToEdge()
    setContent {
      val themeMode by settingsManager.themeMode.collectAsStateWithLifecycle()
      val systemInDark = androidx.compose.foundation.isSystemInDarkTheme()
      val useDarkTheme = SettingsManager.usesDarkTheme(themeMode, systemInDark)

      PowerOfHabitTheme(darkTheme = useDarkTheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          // 띠는 앱 화면 위에 겹치지 않고 아래에 자리를 차지한다 — 띠가 있으면 화면이 그만큼 줄고,
          // 아래 시스템 막대 여백은 띠가 가진다(화면 쪽은 소비된 것으로 본다).
          // 키보드가 올라와 있는 동안은 띠를 접는다 — 입력 화면의 imePadding이 키보드 높이 전체를 비우므로,
          // 띠가 자리를 차지한 채면 키보드 위에 띠 높이만큼 빈 줄이 생긴다. 키보드를 내리면 다시 나온다.
          val rawUpdateState by updates.state.collectAsStateWithLifecycle()
          val updateState = if (WindowInsets.isImeVisible) InAppUpdateState.Idle else rawUpdateState
          val bannerShown = updateState != InAppUpdateState.Idle
          Column(Modifier.fillMaxSize()) {
            Box(
              Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (bannerShown) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier)
            ) {
              MainNavigation(
                initialHabitId = pendingHabitId,
                onInitialHabitConsumed = { pendingHabitId = -1 }
              )
            }
            InAppUpdateBanner(
              state = updateState,
              onAccept = { updates.accept(updateFlowLauncher) },
              onPostpone = updates::postpone,
              onRestart = updates::restart,
            )
          }
        }
      }
    }
  }
}
