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
import java.time.Duration

/** 가짜 Play 관리자로 네 길: 새 판 → 받기 → 진행 → 끝 → 다시 시작 · 나중에 · 새 판 없음 · 확인 실패. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InAppUpdateControllerTest {
  private val context: Context = ApplicationProvider.getApplicationContext()
  private lateinit var fake: FakeAppUpdateManager
  private lateinit var controller: InAppUpdateController
  private lateinit var session: InAppUpdateSession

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
    session = InAppUpdateSession() // 시험마다 새 프로세스
    controller = InAppUpdateController(fake, session)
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
    // 다음에 앱을 열었을 때(새 프로세스) 받아 둔 판이 있으면 바로 «다시 시작».
    val reopened = InAppUpdateController(fake, InAppUpdateSession())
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
    // 다음 실행(새 프로세스)에서는 다시 묻는다.
    val nextRun = InAppUpdateController(fake, InAppUpdateSession())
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
    val c = InAppUpdateController(broken, InAppUpdateSession())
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
  fun downloadFailsWhileStopped_doesNotLeaveDownloadingBanner() {
    // 게이트 B: «받기» → 받기 시작 → 앱이 화면 밖(onStop · 리스너 해제) → 그 사이 받기 실패
    // → 다시 화면에(onStart · onResume) — «받는 중» 띠가 닫을 길 없이 남으면 안 된다.
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userAcceptsUpdate(); fake.downloadStarts(); idle()
    assertTrue(controller.state.value is InAppUpdateState.Downloading)
    controller.stop()
    fake.downloadFails(); idle()
    controller.start(); controller.check(); idle()
    assertFalse("받는 중 띠가 남으면 안 된다", controller.state.value is InAppUpdateState.Downloading)
    assertEquals("앞 head처럼 새 판 띠로 돌아간다(실패는 «나중에»가 아니다)", InAppUpdateState.Available, controller.state.value)
  }

  @Test
  fun downloadEnded_andNoUpdateOffered_dropsDownloadingBanner() {
    // 게이트 보정 1: 받기가 끝났다고 봤는데 새 판 띠로도 못 갈 때(가용성 바뀜) «받는 중» 띠가 남으면 안 된다.
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userAcceptsUpdate(); fake.downloadStarts(); idle()
    controller.stop()
    fake.downloadFails(); idle()
    fake.setUpdateNotAvailable()
    controller.start(); controller.check(); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
  }

  @Test
  fun consentWithoutNews_dropsBannerAfterGrace_butProgressIsFollowed() {
    // 게이트 보정 2: 동의(RESULT_OK) 뒤 Play 소식이 없으면 유예 뒤 띠를 내리고 이 실행에서는 다시 묻지 않는다.
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    controller.onFlowResult(Activity.RESULT_OK); idle()
    assertEquals(InAppUpdateState.Downloading(null), controller.state.value)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(InAppUpdateController.GIVE_UP_MS - 1000))
    assertEquals("유예 안에서는 그대로", InAppUpdateState.Downloading(null), controller.state.value)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(2000))
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    controller.check(); idle()
    assertEquals("이 실행에서는 다시 묻지 않음", InAppUpdateState.Idle, controller.state.value)

    // 소식이 오면 유예가 지나도 진행을 따른다(새 프로세스).
    val s2 = InAppUpdateSession()
    val f2 = FakeAppUpdateManager(context)
    val c2 = InAppUpdateController(f2, s2); c2.start()
    f2.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    c2.check(); idle()
    c2.accept(launcher); idle()
    c2.onFlowResult(Activity.RESULT_OK)
    f2.userAcceptsUpdate(); f2.downloadStarts(); f2.setTotalBytesToDownload(100); f2.setBytesDownloaded(10); idle()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(InAppUpdateController.GIVE_UP_MS + 1000))
    assertEquals(InAppUpdateState.Downloading(0.1f), c2.state.value)

    // 화면이 없어지면(dispose) 예약을 지운다 — 유예가 지나도 사라진 컨트롤러는 아무것도 하지 않는다.
    val s3 = InAppUpdateSession()
    val c3 = InAppUpdateController(fake, s3); c3.start()
    fake.setUpdateAvailable(300, AppUpdateType.FLEXIBLE)
    c3.check(); idle()
    c3.accept(launcher); idle()
    c3.onFlowResult(Activity.RESULT_OK)
    c3.dispose()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(InAppUpdateController.GIVE_UP_MS + 1000))
    assertTrue("예약이 지워져 세션이 그대로", s3.accepted)
    // 새 화면(회전)이 열리면 이어받은 유예 시각으로 곧바로 정리한다.
    val c4 = InAppUpdateController(fake, s3); c4.start(); idle()
    assertFalse(s3.accepted)
  }

  @Test
  fun later_survivesActivityRecreation() {
    // 화면 회전 · 다크 모드 전환 = Activity가 새로 만들어져 컨트롤러도 새로 생긴다(같은 프로세스 = 같은 세션).
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.postpone()
    val recreated = InAppUpdateController(fake, session)
    recreated.start(); recreated.check(); idle()
    assertEquals(InAppUpdateState.Idle, recreated.state.value)
  }

  @Test
  fun playDialogRejection_survivesActivityRecreation() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userRejectsUpdate()
    controller.onFlowResult(Activity.RESULT_CANCELED)
    val recreated = InAppUpdateController(fake, session)
    recreated.check(); idle()
    assertEquals(InAppUpdateState.Idle, recreated.state.value)
  }

  @Test
  fun returningFromPlayDialog_beforeDownloadStarts_doesNotShowAcceptAgain() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    // Play 창에서 돌아와 onResume → check(). 아직 내려받기 전이라 «새 판 있음»이 돌아온다.
    controller.check(); idle()
    assertEquals(InAppUpdateState.Downloading(null), controller.state.value)
    // 회전으로 Activity가 새로 만들어져도 «받기»로 되돌아가지 않는다.
    val recreated = InAppUpdateController(fake, session)
    recreated.check(); idle()
    // 새 컨트롤러는 진행 소식을 리스너로 받을 때까지 띠를 비워 둔다(«받기»로 되돌아가지 않음).
    assertEquals(InAppUpdateState.Idle, recreated.state.value)
  }

  @Test
  fun downloadedLater_hidesRestartThisProcessOnly() {
    fake.setUpdateAvailable(200, AppUpdateType.FLEXIBLE)
    controller.check(); idle()
    controller.accept(launcher); idle()
    fake.userAcceptsUpdate(); fake.downloadStarts(); fake.downloadCompletes(); idle()
    assertEquals(InAppUpdateState.Downloaded, controller.state.value)
    controller.postpone()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    controller.check(); idle()
    assertEquals(InAppUpdateState.Idle, controller.state.value)
    val nextRun = InAppUpdateController(fake, InAppUpdateSession())
    nextRun.check(); idle()
    assertEquals(InAppUpdateState.Downloaded, nextRun.state.value)
  }

  @Test
  fun nullManager_isQuiet() {
    // Play 없는 기기에서 관리자 만들기가 실패한 경우.
    val c = InAppUpdateController(null, InAppUpdateSession())
    c.start(); c.check(); c.accept(launcher); c.restart(); c.stop(); idle()
    assertEquals(InAppUpdateState.Idle, c.state.value)
  }

  @Test
  fun fraction_unknownTotalIsNull() {
    assertEquals(null, InAppUpdateController.fraction(10, 0))
    assertEquals(1f, InAppUpdateController.fraction(20, 10))
  }
}
