package com.example.powerofhabit.widget

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.powerofhabit.data.local.HabitEntity
import com.example.powerofhabit.ui.theme.DarkTokens
import com.example.powerofhabit.ui.theme.HabitColorTokens
import com.example.powerofhabit.ui.theme.LightTokens
import com.example.powerofhabit.ui.theme.PremiumMatteColors
import com.example.powerofhabit.ui.theme.HabitOrange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 2026-12-01 테마 A(위젯이 시스템 낮/밤을 따른다) 고정.
 * - 낮: 옅은 바탕 위 습관색 글자 · 표시가 «가장 나쁜 배경화면»(검정) 위에서도 4.5:1 이상.
 * - 밤: 지금까지의 모습 그대로(값이 바뀌지 않았는지).
 * - 위젯 바탕 drawable 색(values · values-night)과 [WidgetPalette]가 같은 값인지.
 * - 수치 입력 창이 위젯과 같은 기준(시스템)을 따르는지.
 * 습관색 대비 수치 표는 build/reports/widget-contrast.md로 쓴다(REPORT · PR 본문에 옮김).
 */
class WidgetPaletteTest {

    private val habitColors: List<Pair<String, Color>> =
        // JVM 시험에서는 android.graphics.Color.parseColor가 0을 돌려주므로 기본색은 상수로 둔다(HabitEntity ↔ HabitOrange 일치는 DefaultHabitColorTest)
        listOf(HabitEntity.DEFAULT_THEME_COLOR_HEX to HabitOrange) +
            PremiumMatteColors

    private fun ratio(fg: Color, bg: Color) = HabitColorTokens.contrastRatio(fg, bg)

    @Test
    fun light_accentAndPartial_readableOnWorstBackdrop() {
        val bg = WidgetPalette.light.worstBackdrop
        for ((hex, c) in habitColors) {
            val a = WidgetPalette.light.accent(c)
            val p = WidgetPalette.light.partial(c)
            assertTrue("accent $hex ratio=${ratio(a, bg)}", ratio(a, bg) >= 4.5f)
            assertTrue("partial $hex ratio=${ratio(p, bg)}", ratio(p, bg) >= 4.5f)
            assertTrue("partial와 성공 색이 같다: $hex", p != a)
        }
    }

    @Test
    fun light_inks_readableOnWorstBackdrop() {
        val t = WidgetPalette.light
        val bg = t.worstBackdrop
        assertTrue("ink", ratio(t.ink, bg) >= 4.5f)
        assertTrue("inkMuted ${ratio(t.inkMuted, bg)}", ratio(t.inkMuted, bg) >= 4.5f)
        assertTrue("skip ${ratio(t.skip, bg)}", ratio(t.skip, bg) >= 3f) // «–» 22sp 굵게 = 큰 글자
        assertTrue("inkDisabled(✕ 표시) ${ratio(t.inkDisabled, bg)}", ratio(t.inkDisabled, bg) >= 3f)
        assertTrue("fail(점) ${ratio(t.fail, bg)}", ratio(t.fail, bg) >= 3f)
    }

    @Test
    fun dark_followsDarkTokens() {
        val t = WidgetPalette.dark
        assertEquals(DarkTokens.bgBase.copy(alpha = 1f), t.background.copy(alpha = 1f))
        assertEquals(0xD9, (t.background.toArgb() ushr 24) and 0xFF)
        assertEquals(DarkTokens.textPrimary, t.ink)
        assertEquals(DarkTokens.textSecondary, t.inkMuted)
        assertEquals(DarkTokens.textDisabled, t.inkDisabled)
        assertEquals(DarkTokens.statusSkip, t.skip)
        assertEquals(DarkTokens.statusFail, t.fail)
        for ((hex, c) in habitColors) {
            // 밤 표시(선 · 점 · 글자)는 위젯 기본 바탕 위 3.0:1 보정(2026-12-04) — 3.0 이상인 색은 원색 그대로
            assertEquals(hex, DarkTokens.markColor(c, DarkTokens.bgBase), t.accent(c))
            assertTrue(hex, HabitColorTokens.contrastRatio(t.accent(c), DarkTokens.bgBase) >= 3f)
            if (HabitColorTokens.contrastRatio(c, DarkTokens.bgBase) >= 3f) assertEquals("밤 습관색은 원색: $hex", c, t.accent(c))
            assertEquals(DarkTokens.partialAccent(c), t.partial(c))
        }
        // 실제로 바뀌는 색은 클래식 블루 하나
        assertEquals(listOf("#3F51B5"), habitColors.filter { (_, c) -> t.accent(c) != c }.map { it.first })
    }

    /**
     * 위젯 고르기 화면의 밤 미리보기 3장도 고른 벌의 바탕(85%)을 쓴다 — 벌을 바꿀 때 이 3곳을 빠뜨리면 실패한다(LC 게이트 관찰 11-a).
     * 옛 다크 글자색(9A9AA3 · 55555E)이 남아 있어도 실패한다.
     */
    @Test
    fun nightPreviews_useSelectedBackground() {
        val bg = "#" + hex8(WidgetPalette.dark.background)
        for (name in listOf("widget_preview_calendar", "widget_preview_check", "widget_preview_today")) {
            val xml = File("src/main/res/drawable-night/$name.xml").readText().uppercase()
            assertTrue("$name: 밤 바탕 $bg", bg in xml)
            assertFalse("$name: 옛 다크 글자색", "9A9AA3" in xml || "55555E" in xml)
        }
    }

    /** 낮/밤 tint로 쓰는 빈 칸 색은 불투명이어야 밤에 밤 색으로 그려진다(알파가 있으면 낮 색으로 굳음 · 에뮬레이터 실측). */
    @Test
    fun dotEmpty_isOpaque_andDarkerAtNight() {
        assertEquals(1f, WidgetPalette.light.dotEmpty.alpha, 0f)
        assertEquals(1f, WidgetPalette.dark.dotEmpty.alpha, 0f)
        assertTrue(WidgetPalette.dark.dotEmpty.red < 0.4f)
        assertTrue(WidgetPalette.light.dotEmpty.red > 0.6f)
    }

    @Test
    fun backgroundResources_matchPalette() {
        fun resColor(dir: String, name: String = "widget_bg"): String {
            val xml = File("src/main/res/$dir/widget_colors.xml").readText()
            return Regex("""<color name="$name">#([0-9A-Fa-f]{8})</color>""").find(xml)!!.groupValues[1].uppercase()
        }
        assertEquals(hex8(WidgetPalette.light.background), resColor("values"))
        assertEquals(hex8(WidgetPalette.dark.background), resColor("values-night"))
        // API 31 미만용 고정 바탕(HabitWidgets.background)
        assertEquals(hex8(WidgetPalette.light.background), resColor("values", "widget_bg_day"))
        assertEquals(hex8(WidgetPalette.dark.background), resColor("values", "widget_bg_night"))
        assertTrue("@color/widget_bg_day" in File("src/main/res/drawable/widget_bg_day.xml").readText())
        assertTrue("@color/widget_bg_night" in File("src/main/res/drawable/widget_bg_night.xml").readText())
        val shape = File("src/main/res/drawable/widget_bg.xml").readText()
        assertTrue("widget_bg.xml은 @color/widget_bg를 써야 낮/밤이 갈린다", "@color/widget_bg" in shape)
    }

    @Test
    fun widgetsUseOnlyPaletteColors() {
        // 색의 한 곳: 위젯 파일은 Color를 직접 ColorProvider로 감싸지 않고 HabitWidgets.Colors를 쓴다.
        val dir = File("src/main/java/com/example/powerofhabit/widget")
        val widgets = dir.listFiles { f -> f.name.endsWith("GlanceWidget.kt") }.orEmpty()
        assertTrue(widgets.size >= 2)
        for (f in widgets) {
            val src = f.readText()
            assertFalse("${f.name}: ColorProvider(…)를 직접 만들지 말고 HabitWidgets.Colors", Regex("""\bColorProvider\(""").containsMatchIn(src))
            assertFalse("${f.name}: 다크 토큰 직접 사용", "DarkTokens" in src)
            assertFalse("${f.name}: 바탕은 HabitWidgets.background(낮/밤 · API 31 미만 포함)", "R.drawable.widget_bg" in src)
        }
    }

    @Test
    fun valueInputWindow_followsSystemLikeWidget() {
        val src = File("src/main/java/com/example/powerofhabit/widget/ValueInputActivity.kt").readText()
        assertTrue("isSystemInDarkTheme()" in src)
        assertFalse("앱 테마 설정을 따르면 위젯과 어긋난다", "themeMode" in src)
    }

    /** 수치 표(완료 조건 3). 실패하지 않는다 — 보고용 산출물. */
    @Test
    fun writeContrastTable() {
        val light = WidgetPalette.light
        val dark = WidgetPalette.dark
        val lb = light.worstBackdrop
        val db = dark.worstBackdrop
        val sb = StringBuilder()
        sb.appendLine("| 습관색 | 낮 원색 대비 | 낮 보정색 | 낮 보정 대비 | 낮 기준미달색 | 대비 | 밤 원색 대비(지금) |")
        sb.appendLine("|---|---:|---|---:|---|---:|---:|")
        var below = 0
        for ((hex, c) in habitColors) {
            val raw = ratio(c, lb)
            if (raw < 4.5f) below++
            val a = light.accent(c)
            val p = light.partial(c)
            sb.appendLine("| `$hex` | ${f2(raw)} | `#${hex6(a)}` | ${f2(ratio(a, lb))} | `#${hex6(p)}` | ${f2(ratio(p, lb))} | ${f2(ratio(c, db))} |")
        }
        sb.appendLine()
        sb.appendLine("바탕(최악 합성): 낮 `#${hex6(lb)}`(92% `F4F4F6` over 검정) · 밤 `#${hex6(db)}`(85% 다크 bgBase over 흰색). 낮 원색이 4.5 미만인 색 $below / ${habitColors.size}.")
        sb.appendLine("잉크(낮): ink ${f2(ratio(light.ink, lb))} · inkMuted ${f2(ratio(light.inkMuted, lb))} · inkDisabled ${f2(ratio(light.inkDisabled, lb))} · fail ${f2(ratio(light.fail, lb))}")
        sb.appendLine("잉크(밤 · 지금): ink ${f2(ratio(dark.ink, db))} · inkMuted ${f2(ratio(dark.inkMuted, db))} · inkDisabled ${f2(ratio(dark.inkDisabled, db))} · fail ${f2(ratio(dark.fail, db))}")
        sb.appendLine("앱 라이트 토큰을 그대로 쓰면(참고): textSecondary ${f2(ratio(LightTokens.textSecondary, lb))} · textDisabled ${f2(ratio(LightTokens.textDisabled, lb))}")
        val out = File("build/reports/widget-contrast.md")
        out.parentFile?.mkdirs()
        out.writeText(sb.toString())
        println(sb)
    }

    private fun f2(v: Float) = String.format("%.2f", v)
    private fun hex8(c: Color) = String.format("%08X", c.toArgb())
    private fun hex6(c: Color) = String.format("%06X", c.toArgb() and 0xFFFFFF)
}
