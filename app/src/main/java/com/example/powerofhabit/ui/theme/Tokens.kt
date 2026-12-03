package com.example.powerofhabit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 디자인 토큰 (docs/DESIGN_GUIDE.md Part B의 코드 표현).
 *
 * 규칙 요약
 * - 화면은 무채 85% / 텍스트 12% / 액센트 3%. 액센트(습관 색)는 이름·완료 마크·차트·섹션 제목·도넛에만 쓴다.
 * - 깊이는 그림자 대신 bgBase → bgLayer1 → bgLayer2 → bgLayer3 톤 계단으로만. 경계가 꼭 필요할 때만 lineHair.
 * - 모서리는 2단 곡률 차(카드 md 12dp / 내부 요소 sm 8dp)로 스퀘어클 인상을 만든다.
 * - 액센트 위에 올리는 글자는 [onAccent], 바탕 위에 액센트 글자는 [accentForText]로 대비를 보정한다.
 */
@Immutable
data class HabitColorTokens(
    val isDark: Boolean,
    /** 화면 바닥. */
    val bgBase: Color,
    /** 앱바·하단 영역. */
    val bgLayer1: Color,
    /** 카드·다이얼로그. */
    val bgLayer2: Color,
    /** 카드 내부 강조 블록·입력 필드·바 트랙·칩. */
    val bgLayer3: Color,
    /** 구분선. 항상 알파. */
    val lineHair: Color,
    /** 포커스/선택 테두리. */
    val lineFocus: Color,
    /** 입력 필드 등 "있어야 보이는" 테두리. M3 outlineVariant에 매핑. */
    val lineStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    /** 미완료 마크·비활성. M3 outline에 매핑. */
    val textDisabled: Color,
    /** 건너뜀 `–`. */
    val statusSkip: Color,
    /** 사용자가 "실패"로 표시한 날. 저채도 적색 — 시스템 오류색과 구분. */
    val statusFail: Color,
    /** 시스템 오류(삭제·복원 실패 등)에만. */
    val statusError: Color,
    /**
     * 앱 강조(primary): 설정 · 목록 머리 · 버튼 · 스위치 · 로딩 · 오늘 날짜 등 **습관 맥락 밖** 강조에만 쓴다.
     * 다크 = 색 없는 중립 밝은 회(2026-12-04 사용자 지시: «샴페인골드는 앱의 기본 테마가 아니라 습관 색 팔레트의 한 색»).
     * 라이트 = 브랜드 오렌지(2026-12-02 «라이트 테마는 바꾸지 않는다»).
     * 습관 맥락(상세 · 목록의 줄 · 입력 대화 상자 · 습관 만들기/수정 · 위젯)은 이 값을 쓰지 않는다 — 그 습관의 `habit.themeColor`를
     * [HabitAccentTheme]로 M3 primary 자리에 덮어 쓰고, 색을 못 읽으면 [HabitFallbackAccent](습관 기본색)로 간다.
     */
    val primary: Color
) {
    /** 바 트랙 위 비강조 구간, 이력 막대. */
    fun accentDim(accent: Color): Color = accent.copy(alpha = 0.45f)

    /** 선택 셀 배경, 캘린더 오늘 표시. */
    fun accentGlow(accent: Color): Color = accent.copy(alpha = 0.12f)

    /**
     * "수행했지만 기준 미달" 색: 액센트를 text.secondary 쪽으로 60% 당겨 채도·명도를 낮춘 습관색 계열(결정 기록 2026-09-05 결정 1).
     * 두 테마 모두 채도가 약 40% 남아 회색 X(미수행)와 구분되고, 바탕 대비는 [accentForText]로 AA를 맞춘다.
     */
    fun partialAccent(accent: Color, background: Color = bgBase): Color =
        accentForText(lerp(accent, textSecondary, PARTIAL_MIX), background)

    /**
     * 액센트로 채운 면(상세 머리띠 · 상태 칩 · 단추 · 위젯 체크 타일 · 달력 성공 칸) 위의 글자/아이콘 색.
     * 두 잉크(어두운 `#1C1C1E` · 밝은 `#F2F2F7`) 중 **대비가 큰 쪽**을 고르고, 그래도 4.5:1 미만이면 순수 검정/흰색 중 큰 쪽
     * (두 극단 중 큰 쪽은 어떤 색 위에서도 4.58:1 이상 — 수학적 하한). 2026-12-04 LC 결정: 옛 «휘도 0.4» 한 줄 규칙은
     * 중간 밝기 습관색(예: `#4DB6AC`) 위에서 밝은 잉크를 골라 2.2:1까지 떨어졌다. 37색 중 19색의 원색 면 글자가 밝은 → 어두운 잉크로 바뀐다.
     */
    fun onAccent(accent: Color): Color {
        val best = if (contrastRatio(INK_DARK, accent) >= contrastRatio(INK_LIGHT, accent)) INK_DARK else INK_LIGHT
        if (contrastRatio(best, accent) >= 4.5f) return best
        return if (contrastRatio(Color.Black, accent) >= contrastRatio(Color.White, accent)) Color.Black else Color.White
    }

    /**
     * 바탕(bgBase) 위에 액센트 글자를 쓸 때 4.5:1(AA)이 될 때까지 다크는 밝게, 라이트는 어둡게 당긴다.
     * 파스텔·옐로 계열이 흰 바탕에서 사라지거나, 진한 인디고가 검은 바탕에서 묻히는 것을 막는다.
     */
    fun accentForText(accent: Color, background: Color = bgBase): Color {
        val toward = if (isDark) Color.White else Color.Black
        var c = accent
        var i = 0
        while (contrastRatio(c, background) < 4.5f && i < 12) {
            c = lerp(c, toward, 0.12f)
            i++
        }
        return c
    }

    /**
     * 습관색 «선 · 점 · 체크 표시 · 조작 요소»(글자 아님 · 면 아님)의 밤 보정: 다크에서 [background] 위 3.0:1(WCAG 비글자 대비)이 될 때까지
     * 흰색 쪽으로 12%씩 당긴다. 라이트는 원색 그대로(2026-12-02 «라이트 테마는 바꾸지 않는다»). 막대 · 달력 칸 · 타일 같은 **면에는 쓰지 않는다**.
     * 2026-12-04 LC 결정: 밤 3.0 미만 습관색(`#3F51B5` 2.61)은 팔레트에서 빼지 않고 이 보정으로 푼다 — 이미 그 색을 쓰는 습관도 함께 고쳐진다.
     * 팔레트 37색 중 밤 바탕 · 카드 위에서 실제로 바뀌는 색은 `#3F51B5` 하나(→ 약 `#5267BF`)다.
     */
    fun markColor(accent: Color, background: Color = bgBase): Color {
        if (!isDark) return accent
        var c = accent
        var i = 0
        while (contrastRatio(c, background) < MARK_MIN && i < 12) {
            c = lerp(c, Color.White, 0.12f)
            i++
        }
        return c
    }

    /** M3 colorScheme. surfaceContainer* 계열까지 톤 계단에 매핑해 기본 컴포넌트가 팔레트 밖 회색을 쓰지 않게 한다. */
    fun toColorScheme(): ColorScheme {
        val base = if (isDark) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = primary,
            onPrimary = onAccent(primary),
            background = bgBase,
            onBackground = textPrimary,
            surface = bgLayer2,
            onSurface = textPrimary,
            surfaceVariant = bgLayer3,
            onSurfaceVariant = textSecondary,
            surfaceContainerLowest = bgBase,
            surfaceContainerLow = bgLayer1,
            surfaceContainer = bgLayer2,
            surfaceContainerHigh = bgLayer3,
            surfaceContainerHighest = bgLayer3,
            surfaceTint = Color.Transparent,
            outline = textDisabled,
            outlineVariant = lineStrong,
            error = statusError,
            onError = onAccent(statusError)
        ).let { scheme ->
            if (!isDark) scheme // 라이트는 그대로(2026-12-02 사용자: 라이트 테마는 바꾸지 않는다)
            // 다크: M3 기본 보라(secondary · tertiary 계열)가 선택 칩 등에 새지 않게 중립 강조 · 차콜 계단으로 묶는다
            else scheme.copy(
                secondary = primary,
                onSecondary = onAccent(primary),
                secondaryContainer = lerp(bgLayer3, primary, 0.22f),
                onSecondaryContainer = textPrimary,
                tertiary = primary,
                onTertiary = onAccent(primary),
                tertiaryContainer = lerp(bgLayer3, primary, 0.22f),
                onTertiaryContainer = textPrimary,
                primaryContainer = lerp(bgLayer3, primary, 0.22f),
                onPrimaryContainer = textPrimary,
                inverseSurface = textPrimary,
                inverseOnSurface = bgBase,
                inversePrimary = primary
            )
        }
    }

    /**
     * 습관 맥락의 M3 colorScheme: [base]의 primary · secondary · tertiary 계열을 그 습관의 색으로 바꾼다.
     * 칩 선택 면 · 입력 필드 포커스 라벨/커서 · 기본 TextButton · Switch처럼 색을 따로 주지 않은 M3 부품도 습관색을 따른다.
     * primary는 바탕(bgBase) 위 글자로 4.5:1이 되게 [accentForText]로 보정한 값(라이트의 파스텔 · 다크의 진한 남색 대비).
     */
    fun accentScheme(base: ColorScheme, accent: Color): ColorScheme {
        val a = accentForText(accent)
        val container = lerp(bgLayer3, accent, 0.22f)
        return base.copy(
            primary = a,
            onPrimary = onAccent(a),
            primaryContainer = container,
            onPrimaryContainer = textPrimary,
            secondary = a,
            onSecondary = onAccent(a),
            secondaryContainer = container,
            onSecondaryContainer = textPrimary,
            tertiary = a,
            onTertiary = onAccent(a),
            tertiaryContainer = container,
            onTertiaryContainer = textPrimary,
            inversePrimary = a
        )
    }

    companion object {
        /** 기준미달 색을 만들 때 text.secondary 쪽으로 당기는 비율. */
        const val PARTIAL_MIX = 0.6f

        /** 습관색 면 위 잉크(어두운 · 밝은). */
        val INK_DARK = Color(0xFF1C1C1E)
        val INK_LIGHT = Color(0xFFF2F2F7)

        /** 비글자 표시(선 · 점 · 아이콘 · 조작 요소)의 최소 대비 — WCAG 1.4.11. */
        const val MARK_MIN = 3.0f

        /** WCAG 대비비. 알파가 있는 색은 배경 위에 합성해 계산한다. */
        fun contrastRatio(fg: Color, bg: Color): Float {
            val f = fg.compositeOver(bg).luminance()
            val b = bg.luminance()
            val (hi, lo) = if (f > b) f to b else b to f
            return (hi + 0.05f) / (lo + 0.05f)
        }
    }
}

/**
 * 다크 테마의 습관 밖 강조색: 색 없는 중립 밝은 회. 바탕 16171A 위 12.1:1 · 카드 212227 위 10.7:1 · 그 위 잉크 1C1C1E 11.5:1.
 * 본문 글자색(ECEBE7)보다 한 단 어둡게 두어 버튼 · 스위치 면이 글자보다 튀지 않게 한다.
 */
val DarkNeutralAccent = Color(0xFFD4D4D8)

/**
 * «딥 다크 차콜»(2026-12-02 · 사용자 지시) — 다크 = 기본 테마. 강조(primary)는 색 없는 중립 밝은 회 [DarkNeutralAccent].
 * 2026-12-04 사용자 정정: 샴페인골드는 앱 기본 강조색이 아니라 **습관 색 팔레트의 한 색**(`Color.kt` [ChampagneGoldHex])이다.
 * 색은 습관에서만 나온다(레퍼런스 앱과 같은 원칙) — 차콜 벌의 primary를 다시 금색으로 돌리지 않는다.
 * 순수 검정(#000000)은 쓰지 않는다. 무광 금속(마그네슘 · 티타늄) 느낌은 무늬 이미지가 아니라 바탕 → 카드 → 떠 있는 면의
 * 작은 명도 계단(약 1.12 ~ 1.17배)과 8% 헤어라인으로 낸다. 광택 · 그라데이션은 넣지 않는다.
 * 벌 3개를 남겨 두고 [selected] 한 줄로 고른다(값 · 대비 표 = docs/DESIGN_GUIDE.md B2 «차콜 바탕 후보»).
 */
object CharcoalSets {
    /** A 티타늄 — 차가운 중성 차콜 */
    val titanium = HabitColorTokens(
        isDark = true,
        bgBase = Color(0xFF16171A),
        bgLayer1 = Color(0xFF1B1C20),
        bgLayer2 = Color(0xFF212227),
        bgLayer3 = Color(0xFF2A2B30),
        lineHair = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        lineFocus = Color(0xFFFFFFFF).copy(alpha = 0.16f),
        lineStrong = Color(0xFFFFFFFF).copy(alpha = 0.28f),
        textPrimary = Color(0xFFECEBE7),
        textSecondary = Color(0xFFA4A39E),
        textDisabled = Color(0xFF78787D),
        statusSkip = Color(0xFFA4A39E),
        statusFail = Color(0xFFD0806F),
        statusError = Color(0xFFF2786B),
        primary = DarkNeutralAccent
    )
    /** B 마그네슘 — 한 단 밝은 중성 회 차콜 */
    val magnesium = HabitColorTokens(
        isDark = true,
        bgBase = Color(0xFF1B1B1C),
        bgLayer1 = Color(0xFF212122),
        bgLayer2 = Color(0xFF28282A),
        bgLayer3 = Color(0xFF313133),
        lineHair = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        lineFocus = Color(0xFFFFFFFF).copy(alpha = 0.16f),
        lineStrong = Color(0xFFFFFFFF).copy(alpha = 0.28f),
        textPrimary = Color(0xFFEEEBE5),
        textSecondary = Color(0xFFA9A59E),
        textDisabled = Color(0xFF7E7C77),
        statusSkip = Color(0xFFA9A59E),
        statusFail = Color(0xFFD4846F),
        statusError = Color(0xFFF47E6E),
        primary = DarkNeutralAccent
    )
    /** C 그라파이트 — 깊은 웜 차콜 */
    val graphite = HabitColorTokens(
        isDark = true,
        bgBase = Color(0xFF131312),
        bgLayer1 = Color(0xFF191918),
        bgLayer2 = Color(0xFF1F1F1D),
        bgLayer3 = Color(0xFF282826),
        lineHair = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        lineFocus = Color(0xFFFFFFFF).copy(alpha = 0.16f),
        lineStrong = Color(0xFFFFFFFF).copy(alpha = 0.28f),
        textPrimary = Color(0xFFEFEAE0),
        textSecondary = Color(0xFFA6A094),
        textDisabled = Color(0xFF77746C),
        statusSkip = Color(0xFFA6A094),
        statusFail = Color(0xFFCC7B68),
        statusError = Color(0xFFEE7666),
        primary = DarkNeutralAccent
    )

    /** 기본 테마로 쓰는 벌. 위젯 밤 바탕(res widget_colors · drawable-night 미리보기)도 이 벌의 bgBase 85%와 같아야 한다(WidgetPaletteTest). */
    val selected: HabitColorTokens get() = titanium
}

val DarkTokens: HabitColorTokens = CharcoalSets.selected

val LightTokens = HabitColorTokens(
    isDark = false,
    bgBase = Color(0xFFF4F4F6),
    bgLayer1 = Color(0xFFFAFAFB),
    bgLayer2 = Color(0xFFFFFFFF),
    bgLayer3 = Color(0xFFECECF0),
    lineHair = Color(0xFF000000).copy(alpha = 0.08f),
    lineFocus = Color(0xFF000000).copy(alpha = 0.16f),
    lineStrong = Color(0xFF000000).copy(alpha = 0.24f),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF6B6B75),
    textDisabled = Color(0xFFB5B5BD),
    statusSkip = Color(0xFF6B6B75),
    statusFail = Color(0xFFB94A4A),
    statusError = Color(0xFFD64545),
    primary = HabitOrange
)

val LocalHabitTokens = staticCompositionLocalOf { DarkTokens }

/** `HabitTheme.colors.bgLayer2` 처럼 접근한다. `PowerOfHabitTheme` 안에서만 유효. */
object HabitTheme {
    val colors: HabitColorTokens
        @Composable @ReadOnlyComposable get() = LocalHabitTokens.current
}

/** 간격: 4dp 베이스, 8dp 리듬. */
object Space {
    val s1: Dp = 4.dp
    val s2: Dp = 8.dp
    val s3: Dp = 12.dp
    val s4: Dp = 16.dp
    val s5: Dp = 20.dp
    val s6: Dp = 24.dp
    val s8: Dp = 32.dp

    /** 화면 좌우 패딩. */
    val screenH: Dp = s5
    /** 카드 내부 패딩. */
    val card: Dp = s4
}

/** 곡률. 모양(Shape)이 필요하면 `MaterialTheme.shapes`를 쓰고, 여기는 값이 필요한 곳(pill 등)에만 쓴다. */
object Radius {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 20.dp
    val pill: Dp = 999.dp
}

/** M3 shapes: extraSmall 셀/칩 · small 입력·내부 요소 · medium 카드 · large 다이얼로그. */
val HabitShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * 습관색을 못 읽을 때의 대체 색 = 데이터 계층의 기본 습관색(`HabitEntity.DEFAULT_THEME_COLOR_HEX` · 브랜드 오렌지).
 * 테마 primary로 폴백하지 않는다 — 습관 맥락에 앱 강조색이 새면 «색은 습관에서만 나온다» 규칙이 깨진다(2026-12-04).
 */
val HabitFallbackAccent: Color = HabitOrange

/**
 * 습관색 hex → Color. 파싱할 수 없으면 [HabitFallbackAccent]. 메인 목록 · 상세 · 입력 대화 상자 · 만들기/수정이 공용.
 * (위젯은 컴포지션 밖이라 `HabitWidgets.parseThemeColor`가 같은 대체 색으로 같은 규칙을 쓴다.)
 */
@Composable
fun habitAccent(hex: String?): Color = remember(hex) { parseHabitColorOr(hex, HabitFallbackAccent) }

/**
 * 습관 맥락 화면(상세 · 만들기/수정 · 수치 입력 대화 상자)을 감싸 M3 primary 계열과 글자 선택색을 그 습관의 색으로 덮는다.
 * 색을 직접 주지 않은 부품(칩 · 입력 필드 포커스 · TextButton · 로딩)이 앱 강조색 대신 습관색을 쓰게 하는 한 곳.
 */
@Composable
fun HabitAccentTheme(accent: Color, content: @Composable () -> Unit) {
    val tokens = HabitTheme.colors
    val base = MaterialTheme.colorScheme
    val scheme = remember(tokens, base, accent) { tokens.accentScheme(base, accent) }
    val selection = remember(scheme.primary) {
        TextSelectionColors(handleColor = scheme.primary, backgroundColor = scheme.primary.copy(alpha = 0.4f))
    }
    CompositionLocalProvider(LocalTextSelectionColors provides selection) {
        MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes, content = content)
    }
}

/** 습관색 hex 파싱 규칙 한 곳(순수). 앱은 [habitAccent], Glance 위젯은 `HabitWidgets.parseThemeColor`가 이 함수에 위임한다. */
fun parseHabitColorOr(hex: String?, fallback: Color): Color =
    try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { fallback }
