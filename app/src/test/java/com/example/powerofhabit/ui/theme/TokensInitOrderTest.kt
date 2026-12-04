package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.File
import java.net.URL
import java.net.URLClassLoader

/**
 * 색 토큰의 정적 초기화 순서 방어(2026-12-04 · 7577d36).
 *
 * `CharcoalSets`가 `TokensKt`의 최상위 값을 읽으면, 어느 쪽이 먼저 읽히느냐에 따라 `DarkTokens`가 null이 되거나
 * (CharcoalSets 먼저) primary가 0(투명)으로 굳는다(TokensKt 먼저). 같은 JVM 안의 다른 시험이 이미 클래스를
 * 읽었다면 순서가 가려지므로, 시험마다 **새 클래스로더**에서 정해진 클래스를 맨 먼저 읽고 결과를 본다.
 */
class TokensInitOrderTest {

    private val pkg = "com.example.powerofhabit"

    private fun freshLoader(): URLClassLoader {
        val urls = linkedSetOf<URL>()
        System.getProperty("java.class.path").orEmpty()
            .split(File.pathSeparator).filter { it.isNotBlank() }
            .forEach { urls += File(it).toURI().toURL() }
        // Gradle 시험 워커가 클래스 경로를 다른 길로 넘기는 경우를 위해, 필요한 클래스가 온 곳을 직접 더한다.
        listOf(CharcoalSets::class.java, Color::class.java, Unit::class.java)
            .mapNotNull { it.protectionDomain?.codeSource?.location }
            .forEach { urls += it }
        // 부모 = 부트스트랩(null): 앱 · 라이브러리 클래스는 반드시 이 로더가 새로 읽는다.
        // (Android 단위 시험은 android.jar API로 컴파일되어 getPlatformClassLoader를 쓸 수 없다.)
        return URLClassLoader(urls.toTypedArray(), null)
    }

    /** [first]를 맨 먼저 초기화한 뒤 DarkTokens의 primary(ARGB long)를 돌려준다. */
    private fun darkPrimaryAfterLoading(first: String): Long {
        freshLoader().use { loader ->
            val firstClass = Class.forName(first, true, loader)
            assertSame("새 로더가 읽어야 순서 시험이 된다", loader, firstClass.classLoader)
            val tokensKt = Class.forName("$pkg.ui.theme.TokensKt", true, loader)
            val dark = tokensKt.getMethod("getDarkTokens").invoke(null)
            assertNotNull("$first 먼저 읽었을 때 DarkTokens가 null", dark)
            val getPrimary = dark!!.javaClass.methods.single {
                it.name.startsWith("getPrimary") && it.parameterCount == 0 && it.returnType == java.lang.Long.TYPE
            }
            return getPrimary.invoke(dark) as Long
        }
    }

    private val expected = DarkNeutralAccent.value.toLong()

    @Test
    fun charcoalSetsFirst_darkTokensReady() =
        assertEquals(expected, darkPrimaryAfterLoading("$pkg.ui.theme.CharcoalSets"))

    @Test
    fun tokensKtFirst_darkTokensReady() =
        assertEquals(expected, darkPrimaryAfterLoading("$pkg.ui.theme.TokensKt"))

    @Test
    fun colorKtFirst_darkTokensReady() =
        assertEquals(expected, darkPrimaryAfterLoading("$pkg.ui.theme.ColorKt"))

    @Test
    fun widgetPaletteFirst_darkTokensReady() =
        assertEquals(expected, darkPrimaryAfterLoading("$pkg.widget.WidgetPalette"))
}
