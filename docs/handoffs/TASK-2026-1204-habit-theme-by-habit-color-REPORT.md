# TASK-2026-1204 습관의 힘 — 습관 화면 · 위젯을 그 습관의 색으로 · 레퍼런스 앱(uhabits) 비교 — REPORT

> 발주서: `life-coordinator/handoffs/TASK-2026-1204-habit-theme-by-habit-color.md` · 가지 `feature/habit-color-theme`(worktree `.claude/worktrees/habit-color`) · 밤(12-04 새벽) 범위 = 읽기 · 쓰기 · 로컬 커밋만(gradle · 에뮬레이터 · 브라우저 · push 0).
> 이 레포는 PUBLIC — 테스터 · 계정 식별값 0. uhabits(GPL-3.0) 코드 · 리소스 · 그림은 옮기지 않았다(얕은 clone = 레포 밖 `D:\AI\claude\_spikes\uhabits` · 82c1ff2). 아래는 «무엇을 썼는가»를 적은 표뿐이다.

## 체크리스트 (완료 조건 번호)

- [ ] 0 레퍼런스 앱 비교 1쪽(㉠ ~ ㉥) — §0
- [x] 1 기준 화면 대조표 — §1 (고칠 곳 7종)
- [x] 2 다크 습관 밖 강조색 = 중립 `#D4D4D8` · 대비 — §2 (코드 쓰기 완료 · 실행 확인은 아침)
- [x] 3 팔레트에 샴페인골드 · 무작위 배정 · 대비 표 — §3 (코드 쓰기 완료 · 실행 확인은 아침)
- [x] 4 위젯 습관색 · «연속 위젯» 규칙 확인 — §4
- [ ] 5 에뮬레이터 캡처 — 아침 `[HEAVY?]` 뒤 (§N4)
- [x] 6 DESIGN_GUIDE · Tokens.kt 주석 — 커밋 2ad9be3
- [ ] 7 가벼움(의존성 · 권한 · 설정 0 · APK 크기 앞뒤) — 0 · 0 · 0은 diff로 확인, 크기는 아침
- [ ] 8 전체 스위트 · critic · draft PR · `[GATE?]` — 아침
- [x] 9 설정 파일 되돌리기 · pull — §9
- [ ] 10 고아 작업 폴더 — 낮
- [ ] 11 비공개 테스트 조건 값(콘솔 읽기) — 낮
- [x] N6 effort 적용 확인 — §N6

## 0. 레퍼런스 앱(uhabits) 비교 1쪽

(작성 중 — 조사 결과가 들어온다)

## 1. 기준 화면과의 대조표

기준 = 사용자 폰 캡처 `D:\사진\power-of-habit\screenwriter_temp_1796297261734.jpg`(상세 낮) · `…1796297511835.jpg`(위젯 6종). 레퍼런스는 머리띠 · 절 제목 · 막대 · 꺾은선 · 달력 칸 · 연속 기록 · 빈도 점이 모두 습관색, 위젯은 제목이 흰 글자 · 자료 표시가 습관색 · 체크 위젯은 면 전체가 습관색.

| 자리 | 지금(origin/main 3770df5) | 습관색이어야? | 고침(2ad9be3) |
|---|---|---|---|
| 상세 머리띠 | 습관색 면 + `onAccent` 잉크 (`HabitDetailScreen.kt` 196-227) | 예 | 그대로 |
| 상세 절 제목(한눈에 · 점수 · 연속 · 목표 · 이력 · 빈도) | `CardSection(accent = themeColor)` → `accentForText` | 예 | 그대로 |
| 목표 막대 · 점수 꺾은선 · 이력 막대 · 달력 칸 · 연속 막대 · 빈도 점 | `ui/components/widgets/*` 6종 모두 `themeColor` 인자(테마 primary 사용 0 — grep) | 예 | 그대로 |
| 점수 기간 드롭다운 버튼 | `textButtonColors(contentColor = themeColor)` | 예 | 그대로 |
| 기록 수정 대화 상자 상태 칩 · 저장 | 습관색 | 예 | 그대로 |
| **수치 입력 필드(목록 · 위젯 · 상세 기록 수정 3곳 공용 `ValueInputField`)** | 테두리만 습관색, **포커스 라벨 · 커서 · 글자 선택 손잡이 = 테마 primary(다크 = 샴페인골드)** | 예 | `ValueInputDialog` · 상세 전체를 `HabitAccentTheme`으로 감쌈 |
| **습관 만들기/수정 — «유형» · «이상/이하» 칩 4개** | M3 기본 `secondaryContainer`(다크 = 골드 22% 섞은 면 · 라이트 = M3 기본 연보라) | 예(고르는 중인 색) | `HabitAccentTheme(themeColor)` |
| **습관 만들기/수정 — 빈도 숫자 칸 5개**(`AddEditHabitScreen.kt` 622-670 · 색 지정 없음) | 포커스 테두리 · 라벨 · 커서 = 테마 primary(골드) | 예 | 같음 |
| **습관 만들기/수정 — 제목 · 질문 · 단위 · 목표 · 메모 칸** | 테두리만 습관색, 포커스 라벨 · 커서 = 골드 | 예 | 같음 |
| **글자 선택 손잡이 · 선택 면(습관 화면 전부)** | 테마 primary | 예 | `LocalTextSelectionColors` = 습관색 |
| **습관색을 못 읽을 때(앱)** `habitAccent` 폴백 | 테마 primary(다크 = 골드 · 라이트 = 오렌지) | 습관 기본색 | `HabitFallbackAccent` = 오렌지 `#FF9800`(= `HabitEntity.DEFAULT_THEME_COLOR_HEX`) |
| **습관색을 못 읽을 때(위젯)** `HabitWidgets.parseThemeColor` | 낮/밤 테마 primary(밤 = 골드) | 습관 기본색 | 같음 |
| 목록의 줄(이름 · 체크 · 도넛) | `habitAccent(habit.themeColor)` (`MainScreen.kt` 839) | 예 | 그대로 |
| 목록 머리 오늘 날짜 · 설정 스위치 · 백업 버튼 · 로딩 · 위젯 불투명도 값 | 테마 primary(다크 = 골드) | **아니오(습관 밖)** | primary 값 자체를 중립 `#D4D4D8`로(§2) |
| 상세 로딩 원 | 테마 primary(습관을 읽기 전) | 아니오(아직 습관 없음) | 중립으로 따라감 |
| 위젯 6종 + 오늘 목록 | 모두 `parseThemeColor` 습관색(`*GlanceWidget*.kt` primary 사용 0 — grep) | 예 | 폴백만 고침 |
| 위젯 설정 화면(`WidgetConfigActivity`) 스위치 · 라디오 · 슬라이더 · 저장 | 테마 primary | 아니오(설정 화면) | 중립으로 따라감 |
| 알림 시각 고르기(안드로이드 기본 `TimePickerDialog`) | 시스템 기본 강조(XML 테마에 색 없음) | 예가 맞으나 | **고치지 않음** — 습관마다 다른 색을 기본 대화 상자에 넣으려면 대화 상자를 새로 만들어야 함(무거움). «다음 발주 후보» |

**고칠 곳 = 7종**(굵은 줄: 수치 입력 필드 · 유형/이상이하 칩 · 빈도 숫자 칸 · 만들기 입력 칸 라벨/커서 · 글자 선택색 · 앱 폴백 · 위젯 폴백) — 모두 «습관 맥락인데 테마 primary를 쓰던 곳». 고친 뒤 습관 맥락의 테마 primary 사용 = 0(상세 · 만들기 · 수치 입력은 `HabitAccentTheme` 안에서 primary 자체가 습관색).

구현 요지(`ui/theme/Tokens.kt`):
- `HabitColorTokens.accentScheme(base, accent)` — M3 primary · secondary · tertiary(+ on · container · inversePrimary)를 습관색으로. primary는 `accentForText`로 바탕 위 4.5:1 보정 값, 컨테이너는 `bgLayer3`와 습관색 22%.
- `HabitAccentTheme(accent) { … }` — 위 scheme + 글자 선택색을 덮는 한 곳. 상세(`HabitDetailContent`) · 만들기/수정(`Scaffold` 전체) · `ValueInputDialog`가 쓴다.

## 2. 다크 테마의 습관 밖 강조색

| | 전 | 후 |
|---|---|---|
| `DarkTokens.primary` | 샴페인골드 `#D8C08E` | 중립 밝은 회 `#D4D4D8`(`DarkNeutralAccent` · 세 벌 공통) |
| 바탕 `#16171A` 위(본문 4.5) | 10.11 | **12.13** |
| 카드 `#212227` 위 | 8.96 | **10.74** |
| 떠 있는 면 `#2A2B30` 위(조작 요소 3.0) | 7.97 | **9.56** |
| 그 위 잉크 `#1C1C1E`(버튼 글자) | 9.60 | **11.51** |
| 라이트 `primary` | 오렌지 `#FF9800` | 그대로(12-02 «라이트는 바꾸지 않는다») |

값 고른 까닭: 본문 글자 `#ECEBE7`보다 한 단 어둡게 둬서 스위치 · 버튼 면이 글자보다 튀지 않게(«극한의 심플함»), 따뜻한 기운(골드 · 베이지) 0 — R·G·B 차 4/255. 시험 `DefaultHabitColorTest.primaryToken_isNeutralDarkOrangeLight_andReadableOnItself`가 «색 없음(차 ≤ 6/255) · 골드 아님»을 고정한다.

부작용 1(관찰 · 고치지 않음): 목록 머리의 «오늘 날짜»는 `accentForText(primary)`라 중립 `#D4D4D8`이 되어 다른 날짜(`#ECEBE7`)보다 오히려 조금 어둡다 — 강조가 사라진다. 아침 캡처로 보고, 필요하면 «오늘 = 굵게 + 밑줄 점» 같은 무채색 표시를 다음 발주 후보로.

## 3. 팔레트의 샴페인골드 · 대비 표

- `Color.kt`: `ChampagneGoldHex = "#D8C08E"`(옛 다크 강조색 값 그대로 · LC 가정 3) → `PremiumMatteColors` 37번째(36 → 37). `randomHabitColorHex`는 팔레트 전체에서 고르므로 무작위 배정에 들어간다(시험 `HabitAccentSchemeTest.randomAssignment_canPickChampagneGold` · 시드 3000개).
- 이름 «Matte Gold `#D4AF37`»과는 다른 색(대비 1.91 vs 1.61 · 더 옅은 베이지 금)이라 둘 다 남긴다.
- 색 고르기 대화 상자는 6개씩 줄을 짓는다 → 37개면 마지막 줄에 샴페인골드 하나만 선다(관찰 · 고치지 않음 — 아침 캡처로 보고).

원색 대비(WCAG · 낮 = 라이트 바탕 `#F4F4F6` · 밤 = 다크 바탕 `#16171A` · ⚠ = 3.0 미만):

|#|이름|hex|낮 바탕 F4F4F6|밤 바탕 16171A|
|-|-|-|-|-|
|1|Matte Red|`#E57373`|2.72 ⚠|6.00|
|2|Matte Rose|`#F06292`|2.78 ⚠|5.86|
|3|Matte Purple|`#BA68C8`|3.24|5.04|
|4|Matte Deep Purple|`#9575CD`|3.35|4.87|
|5|Matte Indigo|`#7986CB`|3.14|5.19|
|6|Matte Blue|`#64B5F6`|2.02 ⚠|8.09|
|7|Matte Light Blue|`#4FC3F7`|1.82 ⚠|8.95|
|8|Matte Cyan|`#4DD0E1`|1.67 ⚠|9.75|
|9|Matte Teal|`#4DB6AC`|2.22 ⚠|7.34|
|10|Matte Green|`#81C784`|1.83 ⚠|8.91|
|11|Matte Light Green|`#AED581`|1.51 ⚠|10.78|
|12|Matte Lime|`#DCE775`|1.22 ⚠|13.43|
|13|Matte Yellow|`#FFF176`|1.06 ⚠|15.45|
|14|Matte Amber|`#FFD54F`|1.28 ⚠|12.70|
|15|Matte Orange|`#FFB74D`|1.58 ⚠|10.36|
|16|Matte Deep Orange|`#FF8A65`|2.11 ⚠|7.75|
|17|Matte Brown|`#A1887F`|3.01|5.41|
|18|Matte Silver Grey|`#E0E0E0`|1.20 ⚠|13.58|
|19|Matte Blue Grey|`#90A4AE`|2.36 ⚠|6.92|
|20|Matte Sand|`#C2B280`|1.92 ⚠|8.51|
|21|Matte Sage|`#8E9F80`|2.58 ⚠|6.33|
|22|Matte Bronze|`#CD7F32`|2.86 ⚠|5.70|
|23|Matte Brass|`#B5A642`|2.25 ⚠|7.25|
|24|Matte Copper|`#B87333`|3.45|4.73|
|25|Matte Gold|`#D4AF37`|1.91 ⚠|8.52|
|26|Matte Olive|`#808000`|3.82|4.27|
|27|Matte Classic Blue|`#3F51B5`|6.26|2.61 ⚠|
|28|Matte Neon Purple|`#E040FB`|3.04|5.37|
|29|Matte Neon Green|`#00E676`|1.52 ⚠|10.74|
|30|Matte Persian Green|`#26A69A`|2.73 ⚠|5.98|
|31|Matte Coral|`#FF7043`|2.50 ⚠|6.53|
|32|Matte Mint|`#A7FFEB`|1.05 ⚠|15.49|
|33|Matte Mustard Yellow|`#9E9D24`|2.62 ⚠|6.23|
|34|Matte Ocean Blue|`#00BCD4`|2.09 ⚠|7.80|
|35|Matte Forest Teal|`#009688`|3.34|4.88|
|36|Matte Cocoa Brown|`#8D6E63`|4.21|3.88|
|37|Champagne Gold (추가)|`#D8C08E`|1.61 ⚠|10.11|

- **밤(기본 테마) 3.0 미만 = 1색**: `#3F51B5` Matte Classic Blue 2.61. **LC 결정(12-04 새벽): 빼지 않고 밤에 글자 · 선 · 조작 요소만 보정** → 수용 · 구현(2번째 커밋):
  - `HabitColorTokens.markColor(accent, background)` — 다크에서만 3.0:1(WCAG 1.4.11)까지 흰 쪽으로 12%씩. 라이트는 원색 그대로.
  - 보정 뒤(Oklab 시뮬레이션): 선 · 점 = `#5267BF` — 바탕 `#16171A` 위 **3.45** · 카드 `#212227` 위 **3.06**. 글자는 기존 `accentForText` = `#7689D0` — 바탕 **5.34** · 카드 **4.73**.
  - 걸리는 곳: 상세 점수 꺾은선 · 점(`HabitScoreWidget`) · 목록 체크 표시(`CheckWidget`) · 위젯의 글자 · 성공 점 · 고리(`WidgetPalette.dark.accent`). **면에는 걸지 않는다**: 상세 막대 · 달력 칸 · 머리띠, 위젯 진행 막대 · 이력 칸(`Colors.face` = 밤 원색) · 체크 타일(`Colors.fill`). 37색 중 실제로 바뀌는 색은 `#3F51B5` 하나(시험 `markColor_liftsOnlyLowContrastColors_atNight_andLeavesLightAlone` · `WidgetPaletteTest.dark_followsDarkTokens`가 고정).
  - 한계: 위젯 밤 대비는 위젯 기본 바탕(다크 bgBase) 기준. 밝은 배경화면 위 85% 반투명 최악 합성(`#393A3C`)에서는 다른 색도 3.0 아래로 내려간다(`#808000` · `#8D6E63` 포함 3색) — 그건 불투명도 설정 몫이라 이번에 넓히지 않았다.
- **낮(라이트) 3.0 미만 = 28색**: 팔레트가 «무광 파스텔» 계열이라 흰 바탕 원색으로는 대부분 미달. 글자로 쓰는 자리는 이미 `accentForText`가 4.5:1까지 어둡게 당기고(이번 `accentScheme`의 primary도 같은 보정 — 시뮬레이션 최저 4.54), 위젯은 `WidgetPalette.light.accent`가 보정한다(`WidgetPaletteTest`). 원색이 그대로 나가는 것은 면 채움 · 점 · 고리뿐. 안: 그대로 둔다(라이트는 기본 테마가 아니고, 바꾸면 기존 습관 색이 달라 보인다). 색별로 빼는 안은 내지 않는다.
- 새로 찾은 것(고치지 않음): `onAccent`는 휘도 0.4를 기준으로 잉크를 고르는데, 밤에 `accentForText`로 밝힌 중간 밝기 색(예: `#4DB6AC` · `#B5A642` · `#90A4AE`) 위에서는 밝은 잉크가 골라져 **2.2 ~ 2.5:1**(Oklab 시뮬레이션). 이번 PR에서 채움 버튼은 습관 화면에 거의 없어 드러나는 곳이 적다. «두 잉크 중 대비가 큰 쪽» 규칙으로 바꾸면 최저 ≈ 3.9가 되지만 위젯 체크 타일 글자색(흰 → 검정)까지 바뀌어 레퍼런스 모습과 달라지므로 **다음 발주 후보**로만 적는다.

## 4. 위젯

- 6종 + 오늘 목록 모두 `HabitWidgets.parseThemeColor(…habit.themeColor…)` 한 색을 막대 · 점 · 달력 칸 · 연속 기록 · 고리에 쓴다(Glance 파일들에서 테마 primary 사용 0 — `grep -c primary` = 0). 이번 고침은 폴백(골드 → 습관 기본색)뿐.
- 사용자 규칙 «수치가 기준인 습관에는 연속 기록 위젯이 없다 · 매일 하는 습관에는 있다» 대조: 지금 앱은 `StatsKind.STREAK.accepts = habitType != "VALUE"`(`widget/StatsWidgetModel.kt:23`) — **수치형 제외는 같다**. 차이 1개: 우리는 «체크형이면 빈도와 무관하게»(주 3회 같은 체크형도) 연속 위젯을 고를 수 있다. 사용자 문장의 «매일»이 조건인지 예시인지는 모름 — 고치지 않고 보고만. (앱 상세의 «연속 기록» 절은 레퍼런스 상세처럼 모든 습관에 보인다.)

## 9. 설정 파일 되돌리기 · 주 트리 최신화 (12-04 새벽)

- 전: ` M .claude/settings.json ?? .claude/handoff-patches/` (커밋 안 된 허용 11줄 + 줄바꿈 1 = 12줄: `gh pr merge` · `gh pr close` · `gh pr view` · `git branch -d` · `git ls-remote` · 원격 가지 삭제 `gh api -X DELETE …`)
- `git checkout -- .claude/settings.json` 뒤: `?? .claude/handoff-patches/`
- `git pull --ff-only origin main` → 9e94ff7 → **3770df5**(`## main...origin/main` · 앞뒤 차 0).
- `.claude/handoff-patches/verifyReleaseKeeps-dex-20261201.patch`(6,131 B · 12-01 17:00): 12-01 «verifyReleaseKeeps dex 대조» 작업의 인계용 패치 파일로 보인다(#67로 머지된 일) — 지우지 않음.

## N4. 아침 실행 체크리스트 (08시 뒤 · LC `[HEAVY?]` → `[GO]` 한 번으로 묶음)

모두 worktree `C:\Users\colds\AI\antigravity\power-of-habit\.claude\worktrees\habit-color`에서. 먼저 `cp ../../../local.properties .`(메인 체크아웃의 것 · gitignore). `gradlew --stop` 금지(공유 데몬).

| 순서 | 명령 | 통과 기준 | 시간 |
|---|---|---|---|
| A0 | `ListAgents`로 다른 창 gradle · 에뮬레이터 여부 확인 · 여유 RAM 확인 | 다른 무거운 작업 0 | 1분 |
| A1 | `./gradlew.bat testDebugUnitTest` | BUILD SUCCESSFUL · 실패 0 · 시험 수 = 어제(#83 시점) + 4(`HabitAccentSchemeTest`) · `DefaultHabitColorTest` 4개 통과 | ~6분 |
| A2 | (실패하면) 그 시험만 `--tests` 재실행 · 원인 고침 · 커밋 | 실패 0 | — |
| B1 | **앞 크기**: 이미 origin/main 3770df5에 서 있는 worktree `.claude/worktrees/widget-style`(local.properties 복사)에서 `./gradlew.bat assembleRelease` → `app/build/outputs/apk/release/*.apk` 크기 KB | 수치 1개 | ~5분 |
| B2 | 이 가지에서 같은 명령 → 뒤 크기 | 앞뒤 차 ±5 KB 안팎(코드 몇십 줄) · 의존성 0 · 권한 0(`git diff origin/main -- app/build.gradle.kts app/src/main/AndroidManifest.xml` 빈 출력) | ~5분 |
| C1 | 에뮬레이터(API 34 AVD · RAM 여유 4GB 이상일 때) 기동 · `./gradlew.bat installDebug` | 설치 성공 | ~4분 |
| C2 | 습관 3개 만들기: 핫핑크(`#F06292` Matte Rose 또는 `#E040FB`) · 초록(`#81C784`) · 샴페인골드(`#D8C08E` — 색 고르기 마지막 줄) | 3개 목록에 보임 | — |
| C3 | 캡처 → `D:\사진\power-of-habit\habit-color-20261204\`: ① 목록(밤) ② 상세 3개(밤) ③ 상세 1개(낮) ④ 만들기 화면 칩 · 포커스된 입력 칸(라벨 · 커서가 습관색) ⑤ 수치 입력 대화 상자 ⑥ 설정(스위치 · 백업 버튼이 중립 회) ⑦ 위젯 3종 이상(체크 · 달력 · 연속) | 습관 맥락에 골드 0 · 설정에 골드 0 | ~10분 |
| C4 | 비교판 1장: 기준 `…1796297261734.jpg` · `…1796297511835.jpg` 옆에 ②⑦ | PNG 1장 | 파이썬 1줄(PIL) |
| D1 | critic(`.claude/agents/critic.md` · effort high) → draft PR → LC `[GATE?]` | critic PASS | — |

## N6. effort 적용 확인(REF-2026-1015 §4)

- `.claude/settings.json`(커밋본) `modelSettings.effortLevel = "medium"`(50-52줄) = 정본 «세션 medium 기본»과 같다.
- `.claude/agents/critic.md` `effort: high` · `.claude/agents/scout.md` `effort: low` = 정본 «critic high · 수집 low»와 같다. 고칠 안 없음.

## 모름(밤에 실행하지 못해 모르는 것)

1. 컴파일 성공 여부(새 import `LocalTextSelectionColors` · `TextSelectionColors` · `MaterialTheme` in Tokens.kt · `@Suppress` 붙은 표현식 함수) — A1에서 확인.
2. `HabitAccentSchemeTest`의 라이트 대비(4.5) — 파이썬 Oklab 시뮬레이션 최저 4.54로 통과 예상이나 Compose `lerp` 실측은 아침.
3. 다이얼로그(`AlertDialog`)가 `HabitAccentTheme`의 MaterialTheme을 물려받는지(컴포지션 로컬은 대화 상자 창으로 전달되는 것이 Compose 규칙) — C3 ④⑤ 캡처로 확인.
4. 오늘 날짜 강조가 사라져 보이는 정도(§2 부작용 1) — C3 ①.
5. 색 고르기 마지막 줄 1색 배치의 모양(§3) — C3 ④.
