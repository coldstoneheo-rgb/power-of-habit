package com.example.powerofhabit.update

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.appupdate.testing.FakeAppUpdateManager
import com.google.android.play.core.install.model.AppUpdateType

/**
 * 디버그: 기본은 진짜 Play 관리자. 화면 확인용으로 실행 인텐트에 `fake_update` 문자열을 주면 가짜 관리자를 물린다.
 *  - `available`  : 새 판 띠만 보인다.
 *  - `downloading`: «받기»를 누르면 42%에서 멈춘다.
 *  - `downloaded` : «받기»를 누르면 끝까지 받아 «다시 시작» 띠가 보인다.
 * 예) adb shell am start -n <패키지>/com.example.powerofhabit.MainActivity --es fake_update downloaded
 */
object AppUpdateManagers {
  const val EXTRA_FAKE = "fake_update"

  fun create(activity: Activity): AppUpdateManager {
    val stage = activity.intent?.getStringExtra(EXTRA_FAKE) ?: return AppUpdateManagerFactory.create(activity.applicationContext)
    return ScriptedFake(activity.applicationContext, stage).apply { setUpdateAvailable(9999, AppUpdateType.FLEXIBLE) }
  }

  private class ScriptedFake(context: Context, private val stage: String) : FakeAppUpdateManager(context) {
    private val handler = Handler(Looper.getMainLooper())
    private val total = 6_400_000L

    override fun startUpdateFlowForResult(
      info: AppUpdateInfo,
      launcher: ActivityResultLauncher<IntentSenderRequest>,
      options: AppUpdateOptions,
    ): Boolean {
      val started = super.startUpdateFlowForResult(info, launcher, options)
      if (!started) return false
      handler.postDelayed({
        userAcceptsUpdate()
        downloadStarts()
        setTotalBytesToDownload(total)
        step(0.0)
      }, 600)
      return true
    }

    private fun step(f: Double) {
      val stop = if (stage == "downloading") 0.42 else 1.0
      val next = minOf(f + 0.14, stop)
      setBytesDownloaded((total * next).toLong())
      if (next >= 1.0) { handler.postDelayed({ downloadCompletes() }, 500); return }
      if (next < stop) handler.postDelayed({ step(next) }, 500)
    }
  }
}
