package com.example.powerofhabit.update

import android.app.Activity
import android.content.Context
import android.os.Looper
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat
import androidx.test.core.app.ApplicationProvider
import com.google.android.play.core.appupdate.testing.FakeAppUpdateManager
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** 가짜 Play 관리자로 네 길: 새 판 → 받기 → 진행 → 끝 → 다시 시작 · 나중에 · 새 판 없음 · 확인 실패. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InAppUpdateControllerTest {
  private val context: Context = ApplicationProvider.getApplicationContext()
  private lateinit var fake: FakeAppUpdateManager
  private lateinit var controller: InAppUpdateController

  private val launcher = object : ActivityResultLauncher<IntentSenderRequest>() {
    override fun launch(input: IntentSenderRequest, options: ActivityOptionsCompat?) = Unit
    override fun unregister() = Unit
    override val contract: ActivityResultContract<IntentSenderRequest, *>
      get() = throw UnsupportedOperationException()
  }

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  @Before
  fun setUp() {
    fake = FakeAppUpdateManager(context)
    controller = InAppUpdateController(fake)
    controller.start()
  }

  @Test
  fun available_accept_progress_downloaded_restart() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    assertEquals(InAppUpdateState.Available, controller.state.value)

    controller.accept(launcher); idle()
    assertTrue("Play 동의 창이 떠야 한다", fake.isConfirmationDialogVisible)
    assertEquals(InAppUpdateState.Downloading(null), controller.state.value)

    fake.userAcceptsUpdate()
    fake.downloadStarts()
    fake.setTotalBytesToDownload(1000)
    fake.setBytesDownloaded(250); idle()
    assertEquals(InAppUpdateState.Downloading(0.25f), controller.state.value)

    fake.setBytesDownloaded(1000)
    fake.downloadCompletes(); idle()
    assertEquals(InAppUpdateState.Downloaded, controller.state.value)

    controller.restart(); idle()
    assertTrue("completeUpdate가 설치 화면을 띄운다", fake.isInstallSplashScreenVisible)
  }

  @Test
  fun downloadedBeforeOpen_showsRestartOnCheck() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userAcceptsUpdate(); fake.downloadStarts(); fake.downloadCompletes(); idle()
    // 다음에 앱을 열었을 때(새 컨트롤러) 받아 둔 판이 있으면 바로 «다시 시작».
    val reopened = InAppUpdateController(fake)
    reopened.check(); idle()
    assertEquals(InAppUpdateState.Downloaded, reopened.state.value)
  }

  @Test
  fun later_hidesAndDoesNotAskAgainThisRun() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.postpone()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    controller.check(); idle() // 같은 실행에서 onResume이 다시 와도
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    // 다음 실행(새 컨트롤러)에서는 다시 묻는다.
    val nextRun = InAppUpdateController(fake)
    nextRun.check(); idle()
    assertEquals(InAppUpdateState.Available, nextRun.state.value)
  }

  @Test
  fun later_inPlayDialog_isTreatedLikeLater() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userRejectsUpdate()
    controller.onFlowResult(Activity.RESULT_CANCELED); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    controller.check(); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
  }

  @Test
  fun noUpdate_staysIdle() {
    fake.setUpdateNotAvailable()
    controller.check(); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    controller.accept(launcher); idle() // 받을 판이 없으면 아무 일 없음
    assertFalse(fake.isConfirmationDialogVisible)
    assertEquals(InAppUpdateState.Idle, controller.state.value)
  }

  @Test
  fun checkFails_staysIdleQuietly() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    fake.setInstallErrorCode(InstallErrorCode.ERROR_API_NOT_AVAILABLE)
    controller.check(); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
  }

  @Test
  fun managerThrows_staysIdleQuietly() {
    // Play 서비스가 없는 기기처럼 관리자가 예외를 던져도 앱은 그대로.
    val broken = object : FakeAppUpdateManager(context) {
      override fun getAppUpdateInfo() = throw IllegalStateException("no play")
      override fun registerListener(listener: com.google.android.play.core.install.InstallStateUpdatedListener) =
        throw IllegalStateException("no play")
    }
    val c = InAppUpdateController(broken)
    c.start(); c.check(); idle(); c.stop()
    assertEquals(InAppUpdateState.Idle, c.state.value)
  }

  @Test
  fun downloadFails_hidesBanner() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userAcceptsUpdate(); fake.downloadStarts(); idle()
    fake.downloadFails(); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
  }

  @Test
  fun fraction_unknownTotalIsNull() {
    assertEquals(null, InAppUpdateController.fraction(10, 0))
    assertEquals(1f, InAppUpdateController.fraction(20, 10))
  }
}
