# 인계 1쪽 — TASK-2026-1202 창 ①(power-of-habit-03) → 창 ②(power-of-habit-60)

> 발주서: LC `handoffs/TASK-2026-1202-habit-dawn-widgets6-opacity-charcoal.md`. 작성 2026-12-02 03:4x. 창 ①은 컨텍스트 한도로 LC 지시에 따라 닫는다.

## 체크리스트(발주서 §3 완료 조건)
- [x] 1. #68 차단 1 + 같이 넣을 것 2 고침 → **재게이트 PASS-관찰**(head `296434136dd32f82b8beab952f4e1648d079cbe7` · base main · draft). **이 head에 커밋을 더 얹지 않는다.** 머지는 사용자 복귀 뒤.
- [x] 2. 색 3벌 값 표 — `docs/DESIGN_GUIDE.md` B2 «다크 = 딥 다크 차콜 + 샴페인골드».
- [x] 3. 대비 표 · 습관색 36개(발주서 «37»은 실제 36개) 미달 수와 보정 — 같은 곳.
- [x] 4. 벌마다 에뮬레이터 캡처 7장 → `D:\사진\power-of-habit\charcoal-gold-20261202\`(A-titanium · B-magnesium · C-graphite · `compare-ABC.png` · `compare-widgets.png`). LC 선택 = **A 티타늄** → #69에 반영.
- [ ] 5. 위젯 설계 1쪽 — **안 함**(아래 «창 ②가 할 것»). 레퍼런스 소스 사실은 아래 표에 확보.
- [ ] 6. 불투명도 — **코드 · 시험만 됨, 기기 실측 안 함**(아래).
- [x] 7. 이 파일.

## 고른 색 벌 A 티타늄 · B로 바꿀 곳
- 값(바탕 / 앱바 / 카드 / 떠 있는 면 / 글자1 / 글자2 / 글자3 / 골드): `16171A / 1B1C20 / 212227 / 2A2B30 / ECEBE7 / A4A39E / 78787D / D8C08E`.
- **B로 바꾸는 커밋 1개** = 7곳을 같이: `app/src/main/java/com/example/powerofhabit/ui/theme/Tokens.kt:213`(`selected` = `magnesium`) · `app/src/main/res/values/app_colors.xml:4` · `values/widget_colors.xml:7` · `values-night/widget_colors.xml:4` · `drawable-night/widget_preview_calendar.xml:10` · `widget_preview_check.xml:10` · `widget_preview_today.xml:8`의 `16171A` → `1B1B1C`(알파 접두 `D9` · `FF`는 그대로). 어긋나면 `WidgetPaletteTest` · `DefaultHabitColorTest`가 실패한다.

## 가지와 PR (모두 draft · 머지 0)
| PR | 가지 | base | head | 상태 |
|---|---|---|---|---|
| #68 | `fix/verify-release-keeps-always` | main | `2964341` | 재게이트 PASS-관찰 · 손대지 않음 |
| #65 | `fix/widget-theme-daynight` | main | `daec72e` | 이 창에서 손대지 않음 |
| #66 | `feature/widget-today-list` | #65 가지 | `02e4366` | 이 창에서 손대지 않음 |
| #69 | `feature/theme-charcoal-gold` | #66 가지 | 이 파일을 담은 커밋(PR 페이지 참조) | 시험 151/0 |
| (PR 없음) | `feature/widget-opacity` | #69 가지 | `bd1701c` | 컴파일 · 시험 통과 · **기기 실측 전이라 PR 안 엶** |

#69 커밋: `1f7d10f`(처음 값 다크 · LC 판정 B) + `d4d6fcb`(짝 시험) — 되돌리면 둘 다 revert · `ea2d1ee`(3벌 · 위젯 밤 바탕) · `5657a9b`(M3 보라 칩 차단 · 시작 화면 차콜 · DESIGN_GUIDE).

## 조건 6 불투명도 — 해 둔 것 / 안 한 것
- 해 둔 것(`bd1701c`): `widget/WidgetOpacity.kt`(6단계: 0 · 25 · 50 · 75 · 100=기본 · 200=불투명 — 지금 바탕 알파에 곱하는 %) · `SettingsManager.widgetOpacity`(키 `key_widget_opacity` · commit 저장) · 설정 창 슬라이더 «위젯 바탕 불투명도»(놓을 때 저장) · `MainScreenViewModel.setWidgetOpacity` → `HabitWidgets.updateAll` + 로그 `WidgetOpacity level=… redraw=…ms` · 모든 위젯 바탕 = `HabitWidgets.backgroundModifier`(기본이면 옛 drawable 경로 그대로) · `WidgetOpacityTest`.
- 한계(문서화 필요): API 31 미만은 기본이 아닌 값에서 모서리가 각지다(Glance `cornerRadius`는 31+만).
- 안 한 것: 기기에서 다시 그려지는 시간 실측(logcat `WidgetOpacity` 태그) · 낮/밤 × 최소 · 기본 · 최대 캡처 · 최소 값 가독(밝은 · 어두운 배경화면 각 1장) · PR 열기(base = `feature/theme-charcoal-gold`).

## 레퍼런스(Loop · GPL-3.0 · dev `82c1ff2` 읽기만) 확인 사실 — 설계 1쪽 재료
- 불투명도: `uhabits-android/src/main/res/xml/preferences.xml:77-84` `pref_widget_opacity` ListPreference 기본 255 · 값 6단계 100/80/60/40/20/0%(`res/values/constants.xml:80-96`) · 전역 1개(`widgets/BaseWidget.kt:148-155`) · 바탕 카드만 알파(`widgets/views/HabitWidgetView.kt:61-64, 93-94`) · 바뀌면 전부 갱신(`activities/settings/SettingsFragment.kt:188-191`).
- **낮/밤 안 따름**: `res/values/styles.xml:167-176` WidgetTheme parent = Dark 고정(우리는 사용자 확정대로 시스템 낮/밤 따름 유지).
- 6종 공통: View를 Bitmap으로 그려 RemoteViews에 넣음(`BaseWidget.kt:87-88, 105-123`) · 1시간 주기 · 습관 고르기 외 설정 없음. 거르기: 연속 = 체크형만(`StreakWidget.kt:30`) · 목표 = 수치형만(`TargetWidget.kt:30`). 크기: 체크 50dp · 나머지 100dp(이력만 targetCell 2×2). 체크 고리 = 오늘 점수(`CheckmarkWidget.kt:63`) · 완료면 카드 전체 습관색(이때 알파가 덮어써지는 꼴 — 우리 완료 타일도 불투명).
- 갱신: 명령 리스너(`widgets/WidgetUpdater.kt:42-66`) · 자정 RTC 알람(`:76-79`).
- 상세 표는 앞 창 서브에이전트 보고 요지 — 줄 번호는 dev `82c1ff2` 기준(얕은 클론 `…\scratchpad\uhabits-ro`, 지워질 수 있음).

## 창 ②가 할 것(권하는 순서)
1. 조건 6 마무리(위 «안 한 것») → `feature/widget-opacity` PR(draft).
2. 조건 5 설계 1쪽(발주서 `TASK-2026-1202-habit-reference-widgets.md` «가»): 레퍼런스 6종 표(위 사실 + 에뮬레이터에 Loop 놓기 캡처 `D:\사진\power-of-habit\reference-widgets-20261202\`) · PRD §4 대 구현 차이표 · 종별 방식 · 견적.
3. 위젯 순서 안(이 창의 안): ① 체크 1×1에 점수 고리(앱 점수 함수 재사용 · 작음) ② 이력(지금 2×2 달력을 레퍼런스 꼴로 · 작음) ③ 연속(체크형만 · Glance 막대 = Row 폭 비율로 · 중간) ④ 목표(수치형만 · 막대 · 중간) ⑤ 빈도(요일 × 월 점 격자 · Glance Box 크기로 · 중간) ⑥ 점수 꺾은선(Glance가 선을 못 그려 Bitmap · 큼). 설정 화면 유형 거르기는 ③ 때 공통으로.
4. 재게이트 관찰(LC · 다음 `verifyReleaseKeeps` 손볼 때): **A** 고장 주입 `dropClasses`로 사슬 중간 상위 클래스를 빼면 후보에서 사라져 통과할 수 있다 → 주입 속성이 하나라도 켜진 실행은 끝에서 반드시 실패하게. **D** whenReady 넣은 뒤 `./gradlew.bat bundleRelease testDebugUnitTest` 한 번에 돌린 출력 원문을 REPORT에.

## 밟은 함정
- 에뮬레이터: `-gpu swiftshader_indirect -no-snapshot-load` 없이 띄우면 «Found systemPath»에서 멈춘다(qemu 59MB). 디버그 앱 첫 실행이 10초+ — 캡처 전 `uiautomator dump`로 글자를 기다린다. 상세 화면은 탭이 가끔 빗나간다(재시도).
- 기존 설치(v104 · 다른 서명)는 `install -r`이 서명 불일치로 실패 → 데이터 없음을 확인하고 지웠다. 디버그 versionCode는 1 고정이라 캡처 빌드는 `build.gradle.kts:84`를 임시로 200으로 바꿔 빌드하고 되돌렸다(커밋 0).
- `assembleDebug`는 `copyApkToGoogleDrive`가 붙는다 → `-x copyApkToGoogleDrive`.
- 한글은 `adb input text`로 못 넣는다(습관 이름은 Run · Read · Water).
- 에뮬레이터 데이터: 습관 3개(Run · Read 체크, Water 수치) · 홈에 1×1(Run) · 2×2 달력(Read) 놓임 · 시스템 밤 켬(`cmd uimode night yes`).
- 스크립트 사본(레포 밖 · 지워질 수 있음): `C:\Users\colds\AppData\Local\Temp\claude\e9bd344fc09ded72\a94bce4f-3818-4cf4-ac20-7d845afb7c16\scratchpad\`의 `ui.sh` · `cap.sh` · `apply_set.sh` · `build3.sh` · `contrast.py` · `mkdoc.py`.

## LC 사실 질문 답
- 습관 상세 맨 위 넓은 금색 면 = **그 습관의 색**(Run에 무작위로 뽑힌 `#C2B280` 샌드)이다. 테마 강조색이 아니다 — Read 상세는 시안색으로 채워진다.
