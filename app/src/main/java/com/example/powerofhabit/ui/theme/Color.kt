package com.example.powerofhabit.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush

val GoldenMetalBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFDF00),
        Color(0xFFD4AF37),
        Color(0xFFA67C00)
    )
)

val SilverMetalBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFE6E6E6),
        Color(0xFFC0C0C0),
        Color(0xFF8C8C8C)
    )
)

val BronzeMetalBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFCD7F32),
        Color(0xFFB87333),
        Color(0xFF804A00)
    )
)

// Point Colors for Habits
val HabitOrange = Color(0xFFFF9800)
val HabitSkyBlue = Color(0xFF03A9F4)
val HabitPurple = Color(0xFF9C27B0)
val HabitGreen = Color(0xFF4CAF50)
val HabitRed = Color(0xFFF44336)
val HabitYellow = Color(0xFFFFEB3B)

/**
 * 다크 테마의 습관 밖 강조색: 색 없는 중립 밝은 회. 바탕 16171A 위 12.1:1 · 카드 212227 위 10.7:1 · 그 위 잉크 1C1C1E 11.5:1.
 * 본문 글자색(ECEBE7)보다 한 단 어둡게 두어 버튼 · 스위치 면이 글자보다 튀지 않게 한다.
 * `Color.kt`에 둔다: `Tokens.kt` 맨 윗줄 값이면 CharcoalSets ↔ TokensKt 정적 초기화가 서로 물려 DarkTokens가 null이 된다.
 */
val DarkNeutralAccent = Color(0xFFD4D4D8)

/**
 * 라이트 테마의 앱 강조색(습관 밖): 색 없는 중립 진회. 본문 글자(`#1C1C1E`)보다 한 단 밝게 두어 스위치 · 버튼이 글자보다 튀지 않게 한다.
 * 바탕 `#F4F4F6` 위 6.86:1 · 그 위 밝은 잉크 6.75:1. 옛 오렌지(`#FF9800`)는 바탕 위 1.96:1로 조작 요소 기준 3.0에 못 미쳤다.
 * 오렌지는 기본 습관색 · 습관색 대체 색([HabitOrange])으로 남는다. (2026-12-05 회의 · 사용자 «중립»)
 */
val LightNeutralAccent = Color(0xFF545458)

/**
 * 샴페인골드: 2026-12-02 ~ 12-03 다크 테마의 앱 강조색이던 값. 2026-12-04 사용자 정정(«샴페인골드는 앱의 기본 테마가 아니라
 * 습관 추가할 때 나오는 테마 색상에 들어가야 한다»)으로 앱 강조색에서 내려 습관 색 팔레트의 한 색이 됐다. 런처 아이콘의 금띠는 브랜드 표식으로 그대로.
 * 이름 «Matte Gold #D4AF37»과는 다른 색(더 옅고 따뜻한 베이지 금).
 */
const val ChampagneGoldHex = "#D8C08E"

// 습관 색 팔레트(Hex + Color) 30색 = 6열 × 5줄. 새 습관은 [randomHabitColorHex]로 이 중 하나를 무작위로 받는다.
// 2026-12-05 회의: 서로 아주 비슷한 7색을 고르기 목록에서 뺐다(Light Blue #4FC3F7 · Brass #B5A642 · Copper #B87333 ·
// Persian Green #26A69A · Sand #C2B280 · Coral #FF7043 · Lime #DCE775) — 가장 가까운 두 색의 차이(Oklab × 100) 3.9 → 5.7.
// 그 색을 이미 쓰는 습관은 저장된 hex 그대로 그려지고, 색 고르기에서는 [colorPickerEntries]가 맨 앞 1칸으로 보여 준다.
val PremiumMatteColors = listOf(
    "#E57373" to Color(0xFFE57373), // Matte Red
    "#F06292" to Color(0xFFF06292), // Matte Rose
    "#BA68C8" to Color(0xFFBA68C8), // Matte Purple
    "#9575CD" to Color(0xFF9575CD), // Matte Deep Purple
    "#7986CB" to Color(0xFF7986CB), // Matte Indigo
    "#64B5F6" to Color(0xFF64B5F6), // Matte Blue
    "#4DD0E1" to Color(0xFF4DD0E1), // Matte Cyan
    "#4DB6AC" to Color(0xFF4DB6AC), // Matte Teal
    "#81C784" to Color(0xFF81C784), // Matte Green
    "#AED581" to Color(0xFFAED581), // Matte Light Green
    "#FFF176" to Color(0xFFFFF176), // Matte Yellow
    "#FFD54F" to Color(0xFFFFD54F), // Matte Amber
    "#FFB74D" to Color(0xFFFFB74D), // Matte Orange
    "#FF8A65" to Color(0xFFFF8A65), // Matte Deep Orange
    "#A1887F" to Color(0xFFA1887F), // Matte Brown
    "#E0E0E0" to Color(0xFFE0E0E0), // Matte Silver Grey
    "#90A4AE" to Color(0xFF90A4AE), // Matte Blue Grey
    "#8E9F80" to Color(0xFF8E9F80), // Matte Sage
    "#CD7F32" to Color(0xFFCD7F32), // Matte Bronze
    "#D4AF37" to Color(0xFFD4AF37), // Matte Gold
    "#808000" to Color(0xFF808000), // Matte Olive
    "#3F51B5" to Color(0xFF3F51B5), // Matte Classic Blue
    "#E040FB" to Color(0xFFE040FB), // Matte Neon Purple
    "#00E676" to Color(0xFF00E676), // Matte Neon Green
    "#A7FFEB" to Color(0xFFA7FFEB), // Matte Mint
    "#9E9D24" to Color(0xFF9E9D24), // Matte Mustard Yellow
    "#00BCD4" to Color(0xFF00BCD4), // Matte Ocean Blue
    "#009688" to Color(0xFF009688), // Matte Forest Teal
    "#8D6E63" to Color(0xFF8D6E63), // Matte Cocoa Brown
    ChampagneGoldHex to Color(0xFFD8C08E) // 샴페인골드(2026-12-04 · 옛 다크 테마 강조색 값 그대로 팔레트로 옮김)
)

/**
 * 새 습관의 기본 색을 팔레트에서 무작위로 고른다(hex). 매번 같은 파란색으로 시작하면 습관들이 구분되지 않아
 * (실기기 피드백 2026-09-05) 등록 화면이 열릴 때 한 번 뽑고, 사용자는 색 필드에서 바꿀 수 있다.
 */
fun randomHabitColorHex(random: kotlin.random.Random = kotlin.random.Random.Default): String =
    PremiumMatteColors[random.nextInt(PremiumMatteColors.size)].first

/**
 * 색 고르기 대화 상자에 그릴 목록. 저장된 색이 팔레트에 없으면(옛 기본 `#42A5F5` · 옛 앱 DB 가져오기의 `#FF9800` · 그 백업 복원)
 * 그 색을 **맨 앞 1칸**으로 더해 선택 표시가 보이게 하고, 다른 색을 골랐다가도 원래 색으로 돌아갈 수 있게 한다(2026-12-05 회의).
 * 팔레트 안의 색이거나 읽을 수 없는 값이면 팔레트 그대로. 순수 함수(JVM 시험용 — `android.graphics.Color`를 쓰지 않는다).
 */
fun colorPickerEntries(
    savedHex: String?,
    palette: List<Pair<String, Color>> = PremiumMatteColors
): List<Pair<String, Color>> {
    val hex = savedHex?.trim().orEmpty()
    if (hex.isEmpty() || palette.any { it.first.equals(hex, ignoreCase = true) }) return palette
    val color = parseHexColorOrNull(hex) ?: return palette
    return listOf(hex to color) + palette
}

/** `#RRGGBB` · `#AARRGGBB`만 읽는다(그 밖은 null). */
internal fun parseHexColorOrNull(hex: String): Color? {
    val body = hex.removePrefix("#")
    if (body.any { it.lowercaseChar() !in "0123456789abcdef" }) return null
    val v = body.toLongOrNull(16) ?: return null
    return when (body.length) {
        6 -> Color(0xFF000000L or v)
        8 -> Color(v)
        else -> null
    }
}
