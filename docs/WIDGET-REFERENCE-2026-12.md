# 홈 화면 위젯 — 레퍼런스 앱 조사표 (2026-12-01)

## 사용자가 볼 것
1. 레퍼런스(오픈소스 습관 트래커 Loop Habit Tracker)는 위젯이 **6종**, 우리는 **2종**(1×1 체크 · 2×2 달력)이다.
2. **1×1 탭 동작은 같다**: 체크형은 창 없이 바로 바뀌고, 수치형은 값을 넣는 화면이 뜬다. 우리 수치형은 앱을 열지 않는 투명 입력 창이다(레퍼런스는 앱의 목록 화면을 거친다).
3. 우리에게 없는 것: 1×1에 «습관 점수 %» 표시(작음) · 요일 빈도 · 점수 그래프 · 연속 기록 · 목표 위젯(각 중간).
4. 새 위젯 종류는 이 표를 본 뒤 고른다(발주 «멈출 곳» c) — 권장은 «1×1에 점수 % 한 줄»(작음) 먼저.
5. 레퍼런스는 GPL-3.0이다 — 동작 · 구성만 참고하고 코드는 한 줄도 가져오지 않는다.

## 출처 · 라이선스
- 저장소: https://github.com/iSoron/uhabits (기본 가지 `dev`) · 라이선스 **GPL-3.0 or later** — https://github.com/iSoron/uhabits/blob/dev/LICENSE.txt
- §1 «출처» 칸의 경로는 모두 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/` 아래다. 읽은 날 2026-12-01 · 공개 저장소 읽기만.
- 레퍼런스와 같다고 쓴 우리 쪽 동작은 이 PR의 릴리스(R8) 빌드 에뮬레이터 확인(`DEVICE-QA-2026-11.md` «위젯 릴리스 빌드 확인») 기준.

## 1. 레퍼런스 위젯 6종
| 위젯 | 크기(최소 · 리사이즈) | 보여 주는 것 | 탭 | 설정 화면 | 출처 |
|---|---|---|---|---|---|
| 체크 | 최소 50dp · 가로세로 리사이즈 | 습관 이름 · 오늘 체크 상태 · 점수 % | 예/아니요 습관: 창 없이 오늘 기록 토글 / 수치 습관: 앱 목록 화면을 «편집»으로 열어 값 입력(창 종류는 확인 못 함) | 습관 1개 고르기(두 유형 모두) | `res/xml/widget_checkmark_info.xml` · `java/org/isoron/uhabits/widgets/CheckmarkWidget.kt` · `.../intents/PendingIntentFactory.kt` · `.../receivers/WidgetReceiver.kt` |
| 빈도 | 최소 100dp | 요일별 실행 빈도 차트 | 습관 상세 열기 | 습관 1개(두 유형) | `res/xml/widget_frequency_info.xml` · `.../widgets/FrequencyWidget.kt` |
| 이력 | 최소 100dp · 기본 2×2칸 | 실행 기록 격자 | 습관 상세 열기 | 습관 1개(두 유형) | `res/xml/widget_history_info.xml` · `.../widgets/HistoryWidget.kt` |
| 점수 | 최소 100dp | 습관 강도(점수) 그래프 | 습관 상세 열기 | 습관 1개(두 유형) | `res/xml/widget_score_info.xml` · `.../widgets/ScoreWidget.kt` |
| 연속 | 최소 100dp | 최고 연속 기록 차트 | 습관 상세 열기 | 예/아니요 습관만 | `res/xml/widget_streak_info.xml` · `.../widgets/StreakWidget.kt` |
| 목표 | 최소 100dp | 기간별 목표 달성 차트 | 습관 상세 열기 | 수치 습관만 | `res/xml/widget_target_info.xml` · `.../widgets/TargetWidget.kt` |
| (참고) 여러 습관 쌓기 | 확인 못 함 — 위젯 폴더에 `StackWidget.kt` · `StackWidgetService.kt` · `StackWidgetType.kt`가 있으나 6개 provider XML에 없어 등록 · 크기 · 동작을 읽지 않음 | — | — | — | `java/org/isoron/uhabits/widgets/StackWidget.kt` |
- 길게 누르기 등 다른 동작: 찾지 못함(클릭 하나만 연결 — `.../widgets/BaseWidget.kt`).
- 설정 화면: 보관하지 않은 습관 목록에서 1개를 누르면 끝(`.../widgets/activities/HabitPickerDialog.kt`).

## 2. 우리 앱 지금(이 PR 뒤 · 우리 경로는 `app/src/main/java/com/example/powerofhabit/` 아래)
| 위젯 | 크기 | 보여 주는 것 | 탭 | 설정 화면 | 출처(이 레포) |
|---|---|---|---|---|---|
| 1×1 체크 | 최소 57dp · 1×1칸 · 리사이즈 140dp까지 | 체크형: ✓/✕ · 이름(성공한 날은 타일을 습관색으로) / 수치형: 값 + 단위 · 이름(3상태 색) | 체크형: 창 없이 토글(없음→완료→실패→완료) / 수치형: 투명 입력 창 → 저장 즉시 위젯 갱신 / 습관 없음: 다시 고르기 | 습관 1개(두 유형 · «체크» «수치» 표시) | `app/src/main/res/xml/widget_check_info.xml` · `app/src/main/java/com/example/powerofhabit/widget/CheckGlanceWidget.kt` · `widget/ValueInputActivity.kt` · `widget/WidgetConfigActivity.kt` |
| 2×2 달력 | 2×2칸 | 습관 이름 · 이번 달 격자 점(완료 · 실패 · 건너뜀 · 없음 · 오늘 링) | 습관 상세 열기 | 같은 화면 | `app/src/main/res/xml/widget_calendar_info.xml` · `widget/CalendarGlanceWidget.kt` |

## 3. 차이 · 우리에게 없는 것
| 항목 | 레퍼런스 | 우리 | 구현 크기 | 출처 |
|---|---|---|---|---|
| 체크형 1×1 탭 | 바로 토글 | 바로 토글 | 같음 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/receivers/WidgetReceiver.kt` · 우리 `widget/CheckGlanceWidget.kt` `ToggleCheckAction` |
| 수치형 1×1 탭 | 앱 목록 화면 경유 입력 | 앱을 열지 않는 투명 입력 창 | 다름(우리 쪽 결정 2026-09-05 결정 2 유지) | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/intents/PendingIntentFactory.kt` · 우리 `widget/ValueInputActivity.kt` · `docs/decisions/2026-09-05-value-3state-widget-tap-migration.md` |
| 1×1에 점수 % | 있음 | 없음 | **작음** — 앱의 EMA 점수 함수 재사용, 1×1 글자 1줄 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/CheckmarkWidget.kt` · 우리 `widget/CheckGlanceWidget.kt` |
| 이력(달력) 위젯 | 있음 | 2×2 달력 | 같음(모양만 다름) | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/HistoryWidget.kt` · 우리 `widget/CalendarGlanceWidget.kt` |
| 요일 빈도 위젯 | 있음 | 없음(앱 상세에는 히트맵 있음) | 중간 — 새 Glance 위젯 + 설정 공유 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/FrequencyWidget.kt` · 우리 `ui/components/widgets/HeatmapWidget.kt` |
| 점수 그래프 위젯 | 있음 | 없음(앱 상세에 있음) | 중간 — Glance는 선 그래프를 직접 못 그려 비트맵으로 그려야 함 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/ScoreWidget.kt` · 우리 `ui/components/widgets/HabitScoreWidget.kt` |
| 연속 기록 위젯 | 있음 | 없음(앱 상세에 있음) | 중간 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/StreakWidget.kt` · 우리 `ui/components/widgets/StreakWidget.kt` |
| 목표 위젯 | 있음(수치 습관만) | 없음(앱 상세에 있음) | 중간 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/TargetWidget.kt` · 우리 `ui/components/widgets/TargetGoalWidget.kt` |
| 설정 화면의 유형 거르기 | 위젯마다 예/아니요 · 수치만 거름 | 두 위젯 모두 전 습관 | 작음 — 새 위젯을 만들 때 함께 | 레퍼런스 `https://github.com/iSoron/uhabits/blob/dev/uhabits-android/src/main/java/org/isoron/uhabits/widgets/activities/HabitPickerDialog.kt` · 우리 `widget/WidgetConfigActivity.kt` |
