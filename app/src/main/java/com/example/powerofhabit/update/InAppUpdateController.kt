package com.example.powerofhabit.update

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 앱 안 업데이트 띠가 보여 줄 것. */
sealed interface InAppUpdateState {
  /** 띠 없음(새 판 없음 · 확인 실패 · «나중에» · Play 없는 기기). */
  data object Idle : InAppUpdateState
  /** 새 판이 있다 — «받기» / «나중에». */
  data object Available : InAppUpdateState
  /** 내려받는 중. [fraction]은 0..1, 크기를 아직 모르면 null. */
  data class Downloading(val fraction: Float?) : InAppUpdateState
  /** 다 받았다 — «다시 시작»으로 설치. */
  data object Downloaded : InAppUpdateState
}

/**
 * Google Play 인앱 업데이트 «유연한» 흐름(developer.android.com/guide/playcore/in-app-updates/kotlin-java).
 * 앱을 열 때 [check] → 새 판이면 [InAppUpdateState.Available] → [accept]로 Play 동의 창 → 뒤에서 내려받기
 * ([InAppUpdateState.Downloading]) → [InAppUpdateState.Downloaded] → [restart]가 `completeUpdate()`.
 *
 * 실패는 모두 조용히 [InAppUpdateState.Idle]로 지나간다(네트워크 없음 · Play 없는 기기 · 확인 실패).
 * «나중에»는 이 실행(프로세스가 아니라 이 컨트롤러)에서는 다시 묻지 않는다 — 다음에 앱을 열면 다시 확인한다.
 */
class InAppUpdateController(private val manager: AppUpdateManager) {

  private val _state = MutableStateFlow<InAppUpdateState>(InAppUpdateState.Idle)
  val state: StateFlow<InAppUpdateState> = _state.asStateFlow()

  private var postponed = false
  private var pendingInfo: AppUpdateInfo? = null
  private var listening = false

  private val listener = InstallStateUpdatedListener { onInstallState(it) }

  /** onStart에서. 진행 상황 구독. */
  fun start() {
    if (listening) return
    listening = runCatching { manager.registerListener(listener) }.isSuccess
  }

  /** onStop에서. */
  fun stop() {
    if (!listening) return
    runCatching { manager.unregisterListener(listener) }
    listening = false
  }

  /** onResume에서. 새 판 · 받아 둔 판 확인. */
  fun check() {
    runCatching {
      manager.appUpdateInfo
        .addOnSuccessListener { onInfo(it) }
        .addOnFailureListener { /* 조용히: 네트워크 없음 · Play 없는 기기 · 계정 조건 불충족 */ }
    }
  }

  private fun onInfo(info: AppUpdateInfo) {
    when (info.installStatus()) {
      InstallStatus.DOWNLOADED -> { _state.value = InAppUpdateState.Downloaded; return }
      InstallStatus.DOWNLOADING, InstallStatus.PENDING -> {
        _state.value = InAppUpdateState.Downloading(fraction(info.bytesDownloaded(), info.totalBytesToDownload()))
        return
      }
    }
    val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
      info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
    if (available && !postponed) {
      pendingInfo = info
      _state.value = InAppUpdateState.Available
    } else if (_state.value == InAppUpdateState.Available) {
      _state.value = InAppUpdateState.Idle
    }
  }

  /** «받기». Play 동의 창을 띄운다. 띄우지 못하면 조용히 닫는다. */
  fun accept(launcher: ActivityResultLauncher<IntentSenderRequest>) {
    val info = pendingInfo ?: return
    pendingInfo = null // AppUpdateInfo 하나로는 한 번만 시작할 수 있다(공식 문서)
    _state.value = InAppUpdateState.Downloading(null)
    val started = runCatching {
      manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build())
    }.getOrDefault(false)
    if (!started) _state.value = InAppUpdateState.Idle
  }

  /** Play 동의 창의 결과. 거절 · 취소 · 실패면 이 실행에서는 다시 묻지 않는다. */
  fun onFlowResult(resultCode: Int) {
    if (resultCode != Activity.RESULT_OK) {
      postponed = true
      if (_state.value !is InAppUpdateState.Downloaded) _state.value = InAppUpdateState.Idle
    }
  }

  /** «나중에». */
  fun postpone() {
    postponed = true
    pendingInfo = null
    _state.value = InAppUpdateState.Idle
  }

  /** «다시 시작». Play가 설치하고 앱을 다시 연다. */
  fun restart() {
    runCatching { manager.completeUpdate() }
  }

  private fun onInstallState(s: InstallState) {
    _state.value = when (s.installStatus()) {
      InstallStatus.PENDING -> InAppUpdateState.Downloading(null)
      InstallStatus.DOWNLOADING -> InAppUpdateState.Downloading(fraction(s.bytesDownloaded(), s.totalBytesToDownload()))
      InstallStatus.DOWNLOADED -> InAppUpdateState.Downloaded
      InstallStatus.INSTALLING -> _state.value
      else -> InAppUpdateState.Idle // INSTALLED · FAILED · CANCELED · UNKNOWN
    }
  }

  companion object {
    fun fraction(done: Long, total: Long): Float? =
      if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else null
  }
}
