# 홈 위젯 설계 1쪽 — 레퍼런스 6종 기준 (2026-12-02)

> 기준: `PRD.md` §4(6대 위젯) + `docs/WIDGET-REFERENCE-2026-12.md`(레퍼런스 Loop 소스 조사표) + 사용자 캡처 폴더(레포 밖 · `references/` · `ref-video-frames-20261201/`).
> 레퍼런스(GPL-3.0)는 동작 · 구성만 보았다 — 코드 · 리소스 복사 0.
> 근거 표기: **[소스]** 레퍼런스 소스(dev `82c1ff2` 읽기) · **[캡처]** 사용자 캡처 · **[에뮬]** 우리 앱을 에뮬레이터에 놓아 봄. 레퍼런스 앱을 에뮬레이터에 설치해 놓아 본 캡처는 **못 했다**(아래 «남은 것»).

## 1. 레퍼런스 6종 표
| 종 | 보여 주는 것 | 크기 | 탭 | 고를 수 있는 습관 | 근거 |
|---|---|---|---|---|---|
| 체크 | 체크 표시 + 둘레에 오늘 점수 고리 · 완료면 카드 전체 습관색 | 1×1(50dp) | 체크 토글(수치형은 값 입력) | 모두 | [소스] `CheckmarkWidget.kt:63` · [캡처] `ref-video-frames-20261201/sheet-0x` |
| 이력 | 주 = 열 · 요일 = 행 칸 격자(최근 몇 달) | 2×2(100dp · targetCell 2×2) | 습관 상세 | 모두 | [소스] |
| 빈도 | 요일 × 달 점 격자(점 크기 = 횟수) | 2×2(100dp) | 습관 상세 | 모두 | [소스] |
| 점수 | 점수 꺾은선 | 2×2(100dp) | 습관 상세 | 모두 | [소스] |
| 연속 | 연속 기록 막대 | 2×2(100dp) | 습관 상세 | **체크형만** | [소스] `StreakWidget.kt:30` |
| 목표 | 기간별 목표 진행 막대 | 2×2(100dp) | 습관 상세 | **수치형만** | [소스] `TargetWidget.kt:30` |
공통 [소스]: 위젯 바탕 불투명도 = 앱 설정 1곳 · 6단계 · 바탕만(`preferences.xml:77-84` · `HabitWidgetView.kt:61-64`) · 위젯 테마는 다크 고정(`styles.xml:167-176`) · 1시간 주기 + 자정 알람 갱신.

## 2. PRD §4 대 구현 차이표
| 종 | 앱 상세 구성요소 | 홈 위젯(이 빌드) | 다시 쓴 계산 함수 | PRD · 레퍼런스와 다른 점(선택) |
|---|---|---|---|---|
| 체크 | `CheckWidget.kt` | `CheckGlanceWidget` + 점수 고리 | `HabitStatsCalculator.compute().latestScore` | 수치형은 고리 안에 숫자만(단위는 읽기 이름) |
| 이력 | `HeatmapWidget.kt`(52주) | `HistoryGlanceWidget` 10주 | `RecordOutcomes.of` | **10주** = Glance Row 자식 상한(13주는 앞 10주만 그려짐 [에뮬]) |
| 빈도 | (상세에 없음) | `FrequencyGlanceWidget` 6달 | `RecordOutcomes.of` | **성공만 센다 — 수치형의 기준 미달은 점으로 나타나지 않는다**(선택 · 바꾸지 않음) |
| 점수 | `HabitScoreWidget.kt` | `ScoreGlanceWidget` 30일 | `HabitStats.dailyScores` | 축 글자 없음 · 지금 점수 숫자 · 비트맵 ≤ 480×200px |
| 연속 | `StreakWidget.kt` | `StreakGlanceWidget` 2×1 | `currentStreak · maxStreak · streakUnit` | 레퍼런스의 «연속 구간 목록» 대신 앱 상세와 같은 현재 · 최고 2줄 |
| 목표 | `TargetGoalWidget.kt` | `TargetGoalGlanceWidget` | `currentPeriod · monthProgress` + 오늘 값 | 레퍼런스의 일 · 주 · 월 · 분기 · 년 대신 앱 상세와 같은 오늘 · 이번 기간 · 이번 달 |
레퍼런스와 다르게 둔 것: 위젯은 **시스템 낮/밤을 따른다**(사용자 확정) · «오늘 목록»(4×2 · 레퍼런스에 없음)은 그대로 · 달력 2×2(`CalendarGlanceWidget`)도 그대로.

## 3. 종별 구현 방식 · 견적 · 결과
- 공통 틀 `StatsGlanceWidget`(습관 + 전체 기록을 provideContent 안에서 구독 · 바탕 = `backgroundModifier` · 탭 = 상세) · 종 등록 = `HabitWidgets.providers` 한 곳(시험이 매니페스트와 대조) · 설정 거르기 = `StatsKind.accepts`.
- 그래프: 격자 · 막대 · 점 = Glance 기본 요소(Image + tint · `LinearProgressIndicator`). 고리 · 꺾은선 = **흰 비트맵 + 낮/밤 tint**(Glance가 호 · 선을 못 그림).
- 낮/밤 tint의 색은 **불투명**이어야 한다 — 알파가 있으면 밤에도 낮 색으로 그려졌다([에뮬] R8 · API 36). 빈 칸 색은 바탕 위에 미리 섞는다.
| 종 | 견적(설계 때) | 실제 | 커밋 |
|---|---|---|---|
| ① 체크 점수 고리 | 작음(30분) | 25분 | `1001660` |
| ② 이력(+ 공통 틀) | 작음(40분) | 45분 | `4187747` · `f59888e` |
| ③ 연속 | 중간(20분) | 15분 | `73704ff` |
| ④ 목표 | 중간(25분) | 20분 | `3bf7b46` |
| ⑤ 빈도 | 중간(25분) | 20분 | `b110a3f` |
| ⑥ 점수 | 큼(40분) | 25분 | `d466132` · `690b093` |
12-14 무렵(14일이 차는 날)까지: 6종 모두 이 빌드에 든다.

## 4. 남은 것
- 레퍼런스 앱을 에뮬레이터에 설치해 6종을 놓아 본 캡처(`reference-widgets-20261202/`) — 이 밤에 하지 못했다(Play 로그인 없는 에뮬레이터 · F-Droid APK 내려받기는 외부 받기라 아침 판단). 우리 6종의 모습은 [에뮬] 캡처 `widgets6-20261202/`.
- 위젯 고르기 미리보기 그림: 새 5종(이력 · 연속 · 목표 · 빈도 · 점수)은 `previewImage`가 없어 앱 아이콘으로 보인다(견적 30분 — 벡터 5장).
