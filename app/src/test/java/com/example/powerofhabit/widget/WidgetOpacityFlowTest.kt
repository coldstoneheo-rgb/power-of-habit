package com.example.powerofhabit.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.powerofhabit.data.local.SettingsManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import android.os.Looper
import org.robolectric.Shadows.shadowOf
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 살아 있는 위젯 세션이 불투명도 변화를 받는 길(2026-12-02 에뮬레이터 실측: update()만으로는 바탕이 안 바뀜).
 * 위젯 컴포지션은 [SettingsManager.widgetOpacityFlow]를 구독하므로, 앱 설정이 저장되면 흐름이 새 값을 내보내야 한다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetOpacityFlowTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun flow_startsWithStoredValue() = runTest {
        SettingsManager(context).setWidgetOpacity(50)
        assertEquals(50, SettingsManager.widgetOpacityFlow(context).first())
    }

    @Test
    fun flow_emitsWhenSettingChanges() = runTest {
        val settings = SettingsManager(context)
        settings.setWidgetOpacity(WidgetOpacity.DEFAULT)
        val seen = mutableListOf<Int>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { SettingsManager.widgetOpacityFlow(context).take(3).toList(seen) }
        settings.setWidgetOpacity(0)
        shadowOf(Looper.getMainLooper()).idle() // 리스너는 메인 루퍼로 온다
        settings.setWidgetOpacity(WidgetOpacity.OPAQUE)
        shadowOf(Looper.getMainLooper()).idle()
        job.join()
        assertEquals(listOf(WidgetOpacity.DEFAULT, 0, WidgetOpacity.OPAQUE), seen)
    }
}
