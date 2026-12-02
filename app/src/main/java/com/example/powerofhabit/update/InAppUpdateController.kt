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
  /** 다 받았다 — «다시 시작»으로 설치 · «나중에». */
  data object Downloaded : InAppUpdateState
}

/**
 * 앱 프로세스가 살아 있는 동안 기억하는 것. 화면 회전 · 다크 모드 전환으로 Activity가 다시 만들어져도
 * «나중에» · Play 창 거절 · «받기»를 누른 사실은 그대로다. 앱을 새로 열면(새 프로세스) 다시 확인한다.
 */
class InAppUpdateSession {
  /** «나중에»(새 판 띠) 또는 Play 동의 창 거절 — 이 프로세스에서 새 판을 다시 묻지 않는다. */
  var postponed = false
  /** «받기»를 눌렀다 — Play 창에서 돌아오는 사이 확인이 «새 판 있음»을 돌려줘도 «받기»로 되돌아가지 않는다. */
  var accepted = false
  /** «받기» 뒤 받기가 실제로 시작된 것을 봤다(PENDING/DOWNLOADING). */
  var downloadSeen = false
  /** «나중에»(다 받은 띠) — 이 프로세스에서 «다시 시작» 띠를 다시 세우지 않는다. */
  var restartDismissed = false

  companion object {
    /** 프로세스 하나에 하나. */
    val process = InAppUpdateSession()
  }
}

/**
 * Google Play 인앱 업데이트 «유연한» 흐름(developer.android.com/guide/playcore/in-app-updates/kotlin-java).
 * 앱을 열 때 [check] → 새 판이면 [InAppUpdateState.Available] → [accept]로 Play 동의 창 → 뒤에서 내려받기
 * ([InAppUpdateState.Downloading]) → [InAppUpdateState.Downloaded] → [restart]가 `completeUpdate()`.
 *
 * [manager]가 null(Play 없는 기기 등에서 만들기 실패)이거나 어떤 호출이 실패해도 조용히 [InAppUpdateState.Idle]이다.
 */
class InAppUpdateController(
  private val manager: AppUpdateManager?,
  private val session: InAppUpdateSession = InAppUpdateSession.process,
) {

  private val _state = MutableStateFlow<InAppUpdateState>(InAppUpdateState.Idle)
  val state: StateFlow<InAppUpdateState> = _state.asStateFlow()

  private var pendingInfo: AppUpdateInfo? = null
  private var listening = false

  private val listener = InstallStateUpdatedListener { onInstallState(it) }

  /** onStart에서. 진행 상황 구독. */
  fun start() {
    val m = manager ?: return
    if (listening) return
    listening = runCatching { m.registerListener(listener) }.isSuccess
  }

  /** onStop에서. */
  fun stop() {
    val m = manager ?: return
    if (!listening) return
    runCatching { m.unregisterListener(listener) }
    listening = false
  }

  /** onResume에서. 새 판 · 받는 중 · 받아 둔 판 확인. */
  fun check() {
    val m = manager ?: return
    runCatching {
      m.appUpdateInfo
        .addOnSuccessListener { onInfo(it) }
        .addOnFailureListener { /* 조용히: 네트워크 없음 · Play 없는 기기 · 계정 조건 불충족 */ }
    }
  }

  private fun onInfo(info: AppUpdateInfo) {
    when (info.installStatus()) {
      InstallStatus.DOWNLOADED -> { showDownloaded(); return }
      InstallStatus.DOWNLOADING, InstallStatus.PENDING -> {
        session.downloadSeen = true
        _state.value = InAppUpdateState.Downloading(fraction(info.bytesDownloaded(), info.totalBytesToDownload()))
        return
      }
    }
    if (session.accepted) {
      val status = info.installStatus()
      // 화면 밖(리스너 해제)에 있는 동안 받기가 실패 · 취소된 경우 — «받는 중» 띠를 남기지 않고 새 판 띠로 돌아간다.
      // Play는 실패를 리스너에 한 번 알린 뒤 상태를 UNKNOWN으로 되돌릴 수 있다(가짜 관리자가 그렇게 한다) —
      // 그래서 «받기가 시작된 것을 봤는데 지금은 받는 중도 받음도 아니다»를 끝난 것으로 본다.
      if (status == InstallStatus.FAILED || status == InstallStatus.CANCELED || session.downloadSeen) {
        session.accepted = false
        session.downloadSeen = false
      } else {
        // «받기»를 누른 뒤 아직 받기가 시작되기 전(Play 창에서 막 돌아옴 등) — «받기» 띠로 되돌아가지 않는다.
        return
      }
    }
    val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
      info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
    if (available && !session.postponed) {
      pendingInfo = info
      _state.value = InAppUpdateState.Available
    } else if (_state.value == InAppUpdateState.Available) {
      _state.value = InAppUpdateState.Idle
    }
  }

  /** «받기». Play 동의 창을 띄운다. 띄우지 못하면 조용히 닫는다. */
  fun accept(launcher: ActivityResultLauncher<IntentSenderRequest>) {
    val m = manager ?: return
    val info = pendingInfo ?: return
    pendingInfo = null // AppUpdateInfo 하나로는 한 번만 시작할 수 있다(공식 문서)
    session.accepted = true
    _state.value = InAppUpdateState.Downloading(null)
    val started = runCatching {
      m.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build())
    }.getOrDefault(false)
    if (!started) {
      session.accepted = false
      _state.value = InAppUpdateState.Idle
    }
  }

  /** Play 동의 창의 결과. 거절 · 취소 · 실패면 이 프로세스에서는 다시 묻지 않는다. */
  fun onFlowResult(resultCode: Int) {
    if (resultCode != Activity.RESULT_OK) {
      session.accepted = false
      session.downloadSeen = false
      session.postponed = true
      if (_state.value !is InAppUpdateState.Downloaded) _state.value = InAppUpdateState.Idle
    }
  }

  /** «나중에» — 새 판 띠에서는 새 판을, 다 받은 띠에서는 «다시 시작»을 이 프로세스에서 다시 묻지 않는다. */
  fun postpone() {
    if (_state.value == InAppUpdateState.Downloaded) session.restartDismissed = true else session.postponed = true
    pendingInfo = null
    _state.value = InAppUpdateState.Idle
  }

  /** «다시 시작». Play가 설치하고 앱을 다시 연다. */
  fun restart() {
    val m = manager ?: return
    runCatching { m.completeUpdate() }
  }

  private fun showDownloaded() {
    session.accepted = false
    session.downloadSeen = false
    _state.value = if (session.restartDismissed) InAppUpdateState.Idle else InAppUpdateState.Downloaded
  }

  private fun onInstallState(s: InstallState) {
    when (s.installStatus()) {
      InstallStatus.PENDING -> { session.downloadSeen = true; _state.value = InAppUpdateState.Downloading(null) }
      InstallStatus.DOWNLOADING -> {
        session.downloadSeen = true
        _state.value = InAppUpdateState.Downloading(fraction(s.bytesDownloaded(), s.totalBytesToDownload()))
      }
      InstallStatus.DOWNLOADED -> showDownloaded()
      InstallStatus.INSTALLING -> Unit
      else -> { // INSTALLED · FAILED · CANCELED · UNKNOWN
        session.accepted = false
        session.downloadSeen = false
        _state.value = InAppUpdateState.Idle
      }
    }
  }

  companion object {
    fun fraction(done: Long, total: Long): Float? =
      if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else null
  }
}
