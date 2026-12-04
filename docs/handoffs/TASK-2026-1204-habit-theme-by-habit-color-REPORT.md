# TASK-2026-1204 습관의 힘 — 습관 화면 · 위젯을 그 습관의 색으로 · 레퍼런스 앱(uhabits) 비교 — REPORT

> 발주서: `life-coordinator/handoffs/TASK-2026-1204-habit-theme-by-habit-color.md` · 가지 `feature/habit-color-theme`(worktree `.claude/worktrees/habit-color`) · 밤(12-04 새벽) 범위 = 읽기 · 쓰기 · 로컬 커밋만(gradle · 에뮬레이터 · 브라우저 · push 0).
> 이 레포는 PUBLIC — 테스터 · 계정 식별값 0. uhabits(GPL-3.0) 코드 · 리소스 · 그림은 옮기지 않았다(얕은 clone = 레포 밖 워커 PC의 레포 밖 실험 폴더 · 82c1ff2). 아래는 «무엇을 썼는가»를 적은 표뿐이다.

## 재개 지점(새 창은 여기부터 · 12-04 창 마감)

- PR #84 draft · 가지 `feature/habit-color-theme` · head = 이 줄을 담은 커밋(= PR #84 최신 head · `gh pr view 84 --json headRefOid`로 확인) · main(d88f3b4 · #85 절대 경로 정리 머지)과 merge됨.
- LC 게이트: 코드 차단 0 · 문서 차단(절대 경로) 해소 확인. **PASS 통보 = 대기(12-04 창 마감 때 `[GATE?]` 보냄)**. PASS 뒤 머지 위임(critic PASS + LC PASS · `--match-head-commit`).
- 마지막 실행(§N4-결과 2차): `testDebugUnitTest` **207/207**(`TokensInitOrderTest` 4 포함 · 옛 배치로 되돌리면 `charcoalSetsFirst` 실패 확인) · 위젯 4종 캡처(아래 2차 표)
- 사용자 답 대기
  - «사용자가 정할 것» ① 색 37 → 36 · ② 라이트 오렌지 → 중립 · ③ 상세 💡 문장 2줄 빼기 — 구현 0
  - ④ 습관색 면 위 글자: 어두운 잉크 유지 / 흰 글자 — «흰 글자»면 **b66b79a 하나만** `git revert`(뒤 커밋이 기대지 않음 · critic 확인)
  - `CLAUDE.md:55` 계정 이름 든 절대 경로 — 지침 파일이라 사용자 손
- 다음 발주 후보(이 PR 밖 · main에도 있음): 홈 목록 도넛 호 밤 보정(`MainScreen.kt` `drawArc`) · 점수 그래프 마지막 날짜 이름표 세로 꺾임 · 편집 «색» 칸 이름표 잘림(main에도 같음 — density 360 `edit-label-main` / `edit-label-branch` 대조)
- 안 한 것: 완료 조건 10(고아 작업 폴더) · 11(콘솔 읽기) — 낮 일로 남음.

## 체크리스트 (완료 조건 번호)

- [x] 0 레퍼런스 앱 비교 1쪽(㉠ ~ ㉥) — §0
- [x] 1 기준 화면 대조표 — §1 (고칠 곳 7종)
- [x] 2 다크 습관 밖 강조색 = 중립 `#D4D4D8` · 대비 — §2 (코드 쓰기 완료 · 실행 확인은 아침)
- [x] 3 팔레트에 샴페인골드 · 무작위 배정 · 대비 표 — §3 (코드 쓰기 완료 · 실행 확인은 아침)
- [x] 4 위젯 습관색 · «연속 위젯» 규칙 확인 — §4
- [x] LC 보강 1(㉤3 `onAccent`) A · B · C — §3-b (코드 쓰기 · 실행은 아침)
- [x] LC 보강 2 «사용자가 정할 것» ① ~ ③(+④) — 구현 0
- [x] 5 에뮬레이터 캡처 — 13장 · 비교판 1장(§N4-결과) · 위젯 체크 타일은 못 찍음(§N4-결과 «남은 것»)
- [x] 6 DESIGN_GUIDE · Tokens.kt 주석 — 커밋 2ad9be3
- [x] 7 가벼움 — 의존성 0 · 권한 0(`git diff origin/main -- app/build.gradle.kts app/src/main/AndroidManifest.xml` = 0줄) · 설정 항목 0(SettingsManager는 주석 1줄만) · APK 3,454,738 → 3,454,738 B(§N4-결과)
- [ ] 8 전체 스위트 203/203 통과(worktree) · critic · draft PR · `[GATE?]`
- [x] 9 설정 파일 되돌리기 · pull — §9
- [ ] 10 고아 작업 폴더 — 낮
- [ ] 11 비공개 테스트 조건 값(콘솔 읽기) — 낮
- [x] N6 effort 적용 확인 — §N6

## 0. 레퍼런스 앱(uhabits) 비교 1쪽

> 근거: uhabits = 얕은 clone 워커 PC의 레포 밖 실험 폴더(82c1ff2 · 2026-10-21) 읽기 + `gh search`/`gh api`(GET) — 아래 URL · SHA는 응답에서 실제로 본 값만. 경로 줄임: `P` = `uhabits-core/src/commonMain/kotlin/org/isoron/uhabits/core/preferences/Preferences.kt` · `X` = `uhabits-android/src/main/res/xml/preferences.xml` · `E` = `uhabits-android/src/main/java/org/isoron/uhabits/activities/habits/edit/EditHabitActivity.kt`. 우리 경로 줄임: `MS` = `ui/main/MainScreen.kt` · `AE` = `ui/screens/AddEditHabitScreen.kt` · `WC` = `widget/WidgetConfigActivity.kt` · `SM` = `data/local/SettingsManager.kt`(모두 `app/src/main/java/com/example/powerofhabit/` 아래 · origin/main 3770df5 줄).

### ㉠ 환경설정 구성표

**앱 전체 설정**

| uhabits 묶음 · 항목(key) | 기본값 | 바꾸는 것 | 근거 | 습관의 힘 대응 | 기본값 | 근거 |
|---|---|---|---|---|---|---|
| Interface · Toggle with short press(`pref_short_toggle`) | 끔(길게 = 체크) | 짧게 눌러 체크 | X · P · `.../list/views/CheckmarkButton.kt` | 없음 — 짧게 = 체크 · 길게 = `onCheckLongClick` 고정 | — | `MS:893` · `ui/components/widgets/CheckWidget.kt:82` |
| Interface · Extend day past midnight(`pref_midnight_delay`) | 끔 | 날 시작을 03시로 | X · P | 없음 | — | — |
| Interface · Enable skip days(`pref_skip_enabled`) | 끔 | 두 번 눌러 «건너뜀» | X · P | 설정 없음 · 기록 수정 칩에 «건너뜀» 상시 | — | `ui/screens/HabitDetailScreen.kt` 기록 수정 칩 |
| Interface · Question marks for missing(`pref_unknown_enabled`) | 끔 | 기록 없는 날 «?» | X · P | 없음(기록 없음 = 희미한 칸) | — | — |
| Interface · Reverse order of days(`pref_checkmark_reverse_order`) | 끔 | 날짜 열 순서 | X · P | 오늘 날짜를 가장 왼쪽에 표시 | **켬** | `MS:622` · `SM:31` |
| Interface · Pure black(`pref_pure_black`) | 끔 | 다크 바탕 #000 | X · P · `core/ui/ThemeSwitcher.kt` | 없음 — 차콜 고정(순수 검정 0이 설계 원칙) | — | `ui/theme/Tokens.kt` CharcoalSets |
| Interface · Disable animations(`pref_disable_animation`) | 끔 | 색종이 효과 끔 | X · P | 없음(체크 애니메이션 상시) | — | `CheckWidget.kt` |
| Interface · Widget opacity(`pref_widget_opacity`) | 255(100%) | 위젯 바탕 알파 6단계 | X · `res/values/constants.xml` | 위젯 기본 불투명도 | 100 | `MS:925` · `SM:38` |
| Interface · First day of week(`pref_first_weekday`) | 로케일 | 주 시작 요일 | X · P | 없음(일요일 고정) | — | — |
| Reminder · sticky(`pref_sticky_notifications`) | 끔 | 밀어 지울 수 없는 알림 | X · P | 없음 | — | — |
| Reminder · Customize notifications | — | OS 알림 채널 화면 | X | 없음(OS 설정에서) | — | — |
| Database · Export full backup / Export CSV / Import / Public backup folder | — | 파일 백업 · CSV · 타 앱 가져오기 · SAF 자동 백업 | X | Google Drive 앱 폴더 백업 · 복원 · 연결 해제, 상세의 CSV 내보내기 | — | `MS:642-700` · `HabitDetailScreen.kt` «CSV 내보내기» |
| Troubleshooting · Bug report / Repair DB | — | 진단 · 복구 | X | 없음 | — | — |
| Development(숨김) · developer · sync 키 3개 | 끔 | 개발 메뉴 · 쓰지 않는 동기화 흔적 | X · P | 없음 | — | — |
| 메인 메뉴 · Dark theme(`pref_theme`) | 자동 | 자동 → 다크 → 라이트 순환 | `res/menu/list_habits.xml` | 설정 «다크 모드 적용» | **다크** | `MS:600` · `SM:35` |
| 메인 메뉴 · Hide archived / Hide completed · Sort 5종 · Search | 보관 숨김 · 수동 정렬 | 목록 필터 · 정렬 · 검색 | `list_habits.xml` · P | 없음(보관 · 정렬 · 검색 없음) | — | — |
| (없음) | — | — | — | 앱 새 판 알림(인앱 업데이트) | 켬 고정 | `update/InAppUpdateBanner.kt` |

**습관마다(편집 화면)**

| uhabits | 기본값 | 근거 | 습관의 힘 | 기본값 | 근거 |
|---|---|---|---|---|---|
| 유형 YES_NO / NUMERICAL(먼저 고르는 대화 상자) | — | E · `edit/HabitTypeDialog.kt` | 유형 칩 «체크 / 측정» | 체크 | `AE:439-444` |
| Name · Question · Notes · Category | "" | E | 제목 · 질문 · 메모(분류 없음) | "" | `AE:355` · `AE:420` · `AE:676` |
| Color(20색 대화 상자) | **index 11 파랑 고정** | E 81행 · `ColorPickerDialogFactory.kt` | 색(37색 대화 상자) | **무작위** | `AE:393` · `ui/theme/Color.kt` `randomHabitColorHex` |
| Frequency N회/M일(측정형: 일 · 주 · 월) | 매일 | E | 빈도: 매일 · 며칠마다 · 주 N회 · 월 N회 · N일 동안 M회 | 매일 | `AE:511-` |
| Target / Unit / AT_LEAST · AT_MOST | 이상 | E | 단위 · 목표 · «이상 / 이하» | 이상 | `AE:454` · `AE:474` · `AE:491-496` |
| Reminder 시각 + 요일 | 없음 | E | 알림 켬/끔 + 시각(요일 없음) | 끔 | `AE:571-` |

**위젯마다**

| uhabits | 근거 | 습관의 힘 | 근거 |
|---|---|---|---|
| 습관 1개 고르기만 — 위젯별 색 · 투명도 없음(#1059 «의도된 설계») | `widgets/activities/HabitPickerDialog.kt` · `core/preferences/WidgetPreferences.kt` | 습관 고르기 + 배경 켬/끔 · 낮/밤/따름 · 불투명도(12-03 #82) | `WC:256-300` |

### ㉡ 왜 그렇게 구성했나(uhabits)

| 항목 | 근거(주소 · SHA) | 한 줄 |
|---|---|---|
| Short toggle | 1ef4f8d(2016) · 32ef3c1 · c331f34 | 근거 없음 · 워커 추정: 기본 «길게 = 체크»는 오조작 방지, 짧게는 옵트인 |
| Midnight delay | bb8d4ab(2021-01) | 자정 넘어 자는 사용자용 옵트인 |
| Skip days | d594d3b(2020-11 «Make skip days an opt-in feature») · https://github.com/iSoron/uhabits/issues/2410 | 복잡도 때문에 옵트인으로 내림 |
| Question marks | aa288ac(2020-11) · https://github.com/iSoron/uhabits/issues/1815 | 미입력 ≠ 실패 구분은 옵트인 |
| Reverse days | 0eb1281(2016) · https://github.com/iSoron/uhabits/issues/1891 | 날짜 방향은 취향 |
| Pure black | 42f7f40(2016) · https://github.com/iSoron/uhabits/issues/118 | AMOLED 배터리 |
| Disable animations | f68510f(2025-03) · 074627f · https://github.com/iSoron/uhabits/issues/2170 · https://github.com/iSoron/uhabits/issues/2218 | 접근성 요청 · «완전히 없애라»는 «설정에서 끄라»로 종결 |
| Widget opacity | 3f002ef(2019-12) · https://github.com/iSoron/uhabits/issues/687 | 투명 위젯 요구 |
| First weekday | https://github.com/iSoron/uhabits/issues/53 · https://github.com/iSoron/uhabits/issues/578 · 24c0260 → 7801c93 | 로케일 기본 + 선택 |
| Sticky notifications | 1a89bb0(2016) · f0ce05e | 알림 실수 삭제 방지 |
| Customize notifications | 5865eb4(2018 Oreo) | 근거 없음 · 워커 추정: 채널 도입 뒤 소리 설정을 OS에 넘김 |
| Public backup folder | https://github.com/iSoron/uhabits/pull/2209 · https://github.com/iSoron/uhabits/issues/2346 | 자동 백업을 외부 폴더로 — «대부분의 용도를 덮는다» |
| Export CSV/backup · Import | af0ef90 · e6b7b8b · https://github.com/iSoron/uhabits/issues/41 | 내보내기를 설정 한 곳에 · 경쟁 앱 사용자 흡수 |
| Repair DB · Bug report | b1d0059 · 6c810ee · https://github.com/iSoron/uhabits/issues/301 | DB 깨짐 크래시 대응 |
| Developer · Randomize | b082009(2018) | 스크린샷 · 시험용 |
| Sync 키 | ce0cbb6(2020-11) · https://github.com/iSoron/uhabits/issues/702(not_planned · 반응 74) | 동기화 실험 뒤 중단 |
| Dark theme 메뉴 토글 | https://github.com/iSoron/uhabits/issues/13 · https://github.com/iSoron/uhabits/issues/545 · f0701f7 | 메뉴 한 번으로 바꾸는 테마 |
| Hide completed / archived | 8655437 · https://github.com/iSoron/uhabits/issues/102 · https://github.com/iSoron/uhabits/issues/1621 | 오늘 남은 일만 |
| Sort | 56263ef · bfddc42 · 3e99d82 · https://github.com/iSoron/uhabits/issues/391 · https://github.com/iSoron/uhabits/issues/678 | 정렬 축을 점진 추가 |
| Search · Category | 4a930f5(2026-07) · https://github.com/iSoron/uhabits/issues/325 · https://github.com/iSoron/uhabits/discussions/495(추천 164 · 1위) · HEAD 82c1ff2 | 습관 많은 사용자 · 오래된 1위 요청을 2026-10 구현 |
| AT_MOST 목표 | 804edfa(2021-09) · https://github.com/iSoron/uhabits/issues/1962 | 줄이기 습관 |
| Question · Notes | 58ed759 · 88b9645 · https://github.com/iSoron/uhabits/issues/529 · https://github.com/iSoron/uhabits/issues/47 | 알림 문구를 습관마다 · 메모는 알림에 안 나감(사생활) |
| Reminder 요일 | https://github.com/iSoron/uhabits/issues/274 · bb0d430 | 습관당 알림 1개 + 요일 |
| Frequency N/M | ed6167c(2016) | 근거 약함 · 워커 추정: 분수 하나로 «주 3회»까지 표현 |
| **고정 팔레트(사용자 정의 색 없음)** | https://github.com/iSoron/uhabits/issues/99(메인테이너 답) | «밤 모드 색은 훨씬 밝고 덜 진해야 해서 손으로 고른 색 쌍이 동적 변환보다 낫다» |
| **새 습관 기본색 = 파랑 고정** | 9b68c7b(2016 «Change default color to blue») · 256ca13 | 근거 없음 · 워커 추정: 무난한 첫 색 |
| **위젯 전용 팔레트** | https://github.com/iSoron/uhabits/issues/1059 · 8b18e32 · dbcad9a | 다크 팔레트는 진한 배경화면 · 투명 위젯에서 안 보여 따로 둠 |
| **다크에서 습관색 툴바 끔** | 35f778c «Do not use habit color as primary color on dark themes» | 근거 없음 · 워커 추정: 밝은 파스텔 툴바가 다크에서 눈부심 |
| 상세 기간 스피너 기억 | — | 근거 없음 · 워커 추정: 다시 고르는 수고 줄임 |

### ㉢ 색 — 나란히

| 항목 | uhabits | 습관의 힘(이 PR 뒤) |
|---|---|---|
| 습관 팔레트 수 | **20색**, 사용자 정의 없음 · 낮 · 밤 **두 벌을 손으로**(`res/values/colors.xml` `lightPalette`/`darkPalette` · `core/ui/views/Themes.kt`) | **37색**(36 + 샴페인골드), 한 벌 · 밤/낮 대비는 계산 보정(`accentForText` 4.5 · `markColor` 3.0) |
| 팔레트 값(낮) | Material 600 ~ 800: `#D32F2F` `#E64A19` `#F57C00` `#FF8F00` `#F9A825` `#AFB42B` `#7CB342` `#388E3C` `#00897B` `#00ACC1` `#039BE5` `#1976D2` `#303F9F` `#5E35B1` `#8E24AA` `#D81B60` `#5D4037` `#424242` `#757575` `#9E9E9E` | 무광 파스텔 36색(§3 표) + `#D8C08E` |
| 팔레트 값(밤) | Material 100 ~ 300: `#EF9A9A` `#FFAB91` `#FFCC80` `#FFECB3` `#FFF59D` `#E6EE9C` `#C5E1A5` `#69F0AE` `#80CBC4` `#80DEEA` `#81D4FA` `#64B5F6` `#9FA8DA` `#B39DDB` `#CE93D8` `#F48FB1` `#BCAAA4` `#F5F5F5` `#E0E0E0` `#9E9E9E` | 같은 값(글자 · 선만 보정) |
| 위젯 팔레트 | 낮 값 그대로 + indigo만 `#6275F0`로 밝힘 · 투명 위젯용 800 계열 한 벌 더 | 습관색 + 낮 4.5 보정 · 밤 3.0 보정(실제 변경 `#3F51B5` 1색) |
| 새 습관 색 | index 11 파랑 고정(E 81행) · 무작위 코드 0 | 팔레트 무작위(`randomHabitColorHex`) |
| 습관 밖 강조 | 툴바 낮 `#363636` · 밤 `#101010` · 순수 검정 `#000` · colorAccent 낮 `#1565C0` 밤 `#64B5F6` · 설정 툴바 = 파랑(index 11) | 다크 `#D4D4D8` 중립(이 PR · 옛 `#D8C08E`) · 라이트 오렌지 `#FF9800` |
| 바탕 | 낮 `#EEEEEE`/카드 `#FAFAFA` · 밤 `#212121`/카드 `#303030` | 낮 `#F4F4F6`/`#FFFFFF` · 밤 `#16171A`/`#212227` |
| 상세 머리띠 | 낮 = 습관색 · **밤 = `#101010`(습관색 아님)** | 낮 · 밤 모두 습관색(사용자 캡처 기준) |
| 상세 절 제목 · 차트 · 달력 | `state.theme.color(state.color)` 하나 | `themeColor` 하나 + 이 PR로 M3 부품까지(`HabitAccentTheme`) |
| 위젯 바탕 | 앱 테마와 무관하게 늘 다크 `#303030` + 투명도 · 글자 흰색 | 시스템 낮/밤 따름 + 위젯마다 낮/밤/배경/불투명도 |

### ㉣ 우리 앱의 특장점 · 차별점 후보

| # | uhabits에는 없거나 약한 것 | 우리는 | 근거 | 스토어 문장 |
|---|---|---|---|---|
| 1 | 기기 간 옮기기 · 동기화 없음(Discussions 1위급 https://github.com/iSoron/uhabits/discussions/104 추천 135 · #702 not_planned) · 파일 백업만 | Google Drive 앱 전용 폴더 백업 · 복원(서버 0) | `MS:642-700` · `backup/GoogleDriveBackupManager` | «폰을 바꿔도 습관 기록은 내 Google Drive에서 그대로 돌아옵니다.» |
| 2 | 위젯 색 · 낮밤을 위젯마다 못 바꿈(#1059 «의도된 설계») | 위젯마다 배경 켬/끔 · 낮/밤/따름 · 불투명도 | `WC:256-300` · #82 | «위젯마다 배경과 투명도를 바꿔 홈 화면에 맞추세요.» |
| 3 | 새 습관이 늘 같은 파랑(index 11) | 새 습관마다 팔레트에서 무작위 색 — 습관이 첫날부터 구분된다 | `Color.kt` `randomHabitColorHex` | «습관을 만들 때마다 새 색이 정해져 한눈에 구분됩니다.» |
| 4 | 밤 테마에서 상세 머리띠는 검정(`35f778c`) | 밤에도 머리띠 · 제목 · 그래프 · 입력 칸까지 습관 고유색(이 PR) | `HabitDetailScreen.kt` 머리띠 · `HabitAccentTheme` | «달리기는 핫핑크, 독서는 초록 — 밤에도 습관마다 제 색으로.» |
| 5 | 성취 배지 없음 | 배지 화면 | `ui/screens/BadgesScreen.kt` · `badges/BadgeManager` | «꾸준함이 쌓이면 배지로 돌아옵니다.» |

### ㉤ 고칠 UI/UX 후보(빼거나 줄이는 것 먼저)

| # | uhabits는 | 우리는 지금 | 고치면 | 크기 |
|---|---|---|---|---|
| 1 | 20색 · 비슷한 색 없음(#99) | 37색 · 비슷한 색 묶음(Gold `#D4AF37` · Brass `#B5A642` · Mustard `#9E9D24` / Teal `#4DB6AC` · Persian `#26A69A` · Forest Teal `#009688` / Cyan `#4DD0E1` · Ocean `#00BCD4`) | 색 고르기가 빨라지고 무작위 배정끼리 헷갈림 감소. 기존 습관 색은 그대로 두고 «고르기 목록에서만» 뺌 | 중간 |
| 2 | 습관 밖은 무채(툴바 회/검) | 라이트 테마 습관 밖 강조가 오렌지 — 앱 안의 마지막 «앱 색» | 라이트도 중립 → «색은 습관에서만»이 낮밤 같아짐(사용자 12-02 «라이트 동결» 결정 필요) | 작음 |
| 3 | 달력 날짜 글자색을 대비 계산으로 고름(`HistoryChart.kt`) | `onAccent`가 휘도 0.4 한 줄 규칙 — 밤 중간 밝기 색 위 2.2 ~ 2.5:1(§3) | 채운 칩 · 버튼 글자가 읽힘. 위젯 체크 타일 글자색이 바뀌는 부작용을 캡처로 확인해야 | 작음 |
| 4 | 힌트는 몇 번만(`last_hint_*`) | 상세에 «💡 날짜를 누르면…» · «💡 EMA 점수는…» 늘 보임(`HabitDetailScreen.kt:349` · `:499`) | 문장 2줄을 빼면 화면이 짧아짐(상태 추가 없이 «빼기»만) | 작음 |
| 5 | 목록 머리 날짜는 모두 같은 색 | «오늘 날짜»만 primary — 이 PR로 중립이 되어 다른 날짜보다 어둡게 보일 수 있음(§2) | 오늘을 색 대신 굵기로 · 또는 강조 자체를 뺌 | 작음 |
| 6 | 색 대화 상자 행 맞춤 | 6열 × 37색 → 마지막 줄 1색 | 1번(색 줄이기)과 같이 풀면 6의 배수 | 작음 |

넣지 않은 것(늘리는 후보): 정렬 · 검색 · 보관 · 분류 · 주 시작 요일 · 건너뜀 옵트인 · 애니메이션 끄기 · 고정 알림 — 모두 설정이나 화면이 늘어난다.

### ㉥ 이번 PR과의 겹침

- 이번 PR에 든 것: ㉣4(밤에도 습관색 — 완료 조건 1 · 2의 본체) · ㉣3에 샴페인골드 포함(완료 조건 3) · ㉢ 위젯 밤 보정(LC 결정 · 완료 조건 4).
- ㉤5(오늘 날짜)는 완료 조건 2의 부작용이라 **아침 캡처를 본 뒤** 이번 PR에서 고칠지 정한다(고친다면 «색 대신 굵기» 1줄).
- ㉤3(`onAccent`)은 LC 결정(12-04)으로 **이번 PR에 넣음**(§3-b). ㉤1 · 2 · 4는 «사용자가 정할 것» 표로, ㉤6은 ㉤1과 함께 — 구현하지 않음.

## 1. 기준 화면과의 대조표

기준 = 사용자 폰 캡처 레포 밖 캡처 폴더의 `screenwriter_temp_1796297261734.jpg`(상세 낮) · `…1796297511835.jpg`(위젯 6종). 레퍼런스는 머리띠 · 절 제목 · 막대 · 꺾은선 · 달력 칸 · 연속 기록 · 빈도 점이 모두 습관색, 위젯은 제목이 흰 글자 · 자료 표시가 습관색 · 체크 위젯은 면 전체가 습관색.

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
- 새로 찾은 것: `onAccent`의 «휘도 0.4» 규칙이 밤 중간 밝기 색 위에서 2.2 ~ 2.5:1 → LC 결정으로 **이번 PR에 넣음**(§3-b).

## 3-b. 습관색 면 위 글자(`onAccent`) — LC 보강 1(㉤3을 이번 PR에)

규칙(커밋 b66b79a): 두 잉크 `#1C1C1E` · `#F2F2F7` 중 **대비가 큰 쪽**, 그래도 4.5 미만이면 순수 `#000000` / `#FFFFFF` 중 큰 쪽(두 극단 중 큰 쪽은 어떤 색 위에서도 ≥ 4.58 — 수학적 하한). 쓰는 자리: 상세 머리띠 글자 · 아이콘, 기록 수정 상태 칩, M3 채운 단추(`onPrimary`), 달력 성공 칸 숫자, 위젯 체크 타일 글자 · 고리, 위젯 달력 성공 칸.

**A) 37색 + 기본 오렌지 — 면 위 글자 대비(전 → 후 · 바뀐 칸만 화살표)** · 최저: 전 **2.19** → 후 **4.51**(Oklab 시뮬레이션 · 시험 `HabitAccentSchemeTest.onAccent_isReadable_onEveryHabitColorSurface`가 ≥ 4.5를 37색 × 원색/밤 primary/낮 primary로 고정). 큰 글자 · 아이콘 기준 3.0도 자동 충족.

|습관색|원색 면(위젯 타일 · 머리띠 · 상태 칩)|밤 M3 primary 면(단추)|낮 M3 primary 면|
|---|---|---|---|
|`#E57373` Matte Red|F2F2F7 2.68 → 1C1C1E 5.70|#E57373 · F2F2F7 2.68 → 1C1C1E 5.70|#A35050 · F2F2F7 4.95|
|`#F06292` Matte Rose|F2F2F7 2.74 → 1C1C1E 5.56|#F06292 · F2F2F7 2.74 → 1C1C1E 5.56|#AB4366 · F2F2F7 5.05|
|`#BA68C8` Matte Purple|F2F2F7 3.19 → 1C1C1E 4.78|#BA68C8 · F2F2F7 3.19 → 1C1C1E 4.78|#83488D · F2F2F7 5.74|
|`#9575CD` Matte Deep Purple|F2F2F7 3.30 → 1C1C1E 4.62|#9575CD · F2F2F7 3.30 → 1C1C1E 4.62|#7D62AD · F2F2F7 4.47 → FFFFFF 4.99|
|`#7986CB` Matte Indigo|F2F2F7 3.09 → 1C1C1E 4.93|#7986CB · F2F2F7 3.09 → 1C1C1E 4.93|#545E90 · F2F2F7 5.60|
|`#64B5F6` Matte Blue|1C1C1E 7.68|#64B5F6 · 1C1C1E 7.68|#396B93 · F2F2F7 5.11|
|`#4FC3F7` Matte Light Blue|1C1C1E 8.49|#4FC3F7 · 1C1C1E 8.49|#2C7394 · F2F2F7 4.70|
|`#4DD0E1` Matte Cyan|1C1C1E 9.26|#4DD0E1 · 1C1C1E 9.26|#226770 · F2F2F7 5.79|
|`#4DB6AC` Matte Teal|F2F2F7 2.19 → 1C1C1E 6.97|#4DB6AC · F2F2F7 2.19 → 1C1C1E 6.97|#2A6B65 · F2F2F7 5.53|
|`#81C784` Matte Green|1C1C1E 8.46|#81C784 · 1C1C1E 8.46|#4B764C · F2F2F7 4.72|
|`#AED581` Matte Light Green|1C1C1E 10.24|#AED581 · 1C1C1E 10.24|#556A3D · F2F2F7 5.36|
|`#DCE775` Matte Lime|1C1C1E 12.75|#DCE775 · 1C1C1E 12.75|#6D7337 · F2F2F7 4.51|
|`#FFF176` Matte Yellow|1C1C1E 14.66|#FFF176 · 1C1C1E 14.66|#6B652D · F2F2F7 5.36|
|`#FFD54F` Matte Amber|1C1C1E 12.06|#FFD54F · 1C1C1E 12.06|#806A23 · F2F2F7 4.71|
|`#FFB74D` Matte Orange|1C1C1E 9.83|#FFB74D · 1C1C1E 9.83|#805A22 · F2F2F7 5.53|
|`#FF8A65` Matte Deep Orange|1C1C1E 7.35|#FF8A65 · 1C1C1E 7.35|#995039 · F2F2F7 5.29|
|`#A1887F` Matte Brown|F2F2F7 2.97 → 1C1C1E 5.14|#A1887F · F2F2F7 2.97 → 1C1C1E 5.14|#715F58 · F2F2F7 5.41|
|`#E0E0E0` Matte Silver Grey|1C1C1E 12.89|#E0E0E0 · 1C1C1E 12.89|#707070 · F2F2F7 4.46 → FFFFFF 4.98|
|`#90A4AE` Matte Blue Grey|F2F2F7 2.32 → 1C1C1E 6.57|#90A4AE · F2F2F7 2.32 → 1C1C1E 6.57|#546066 · F2F2F7 5.79|
|`#C2B280` Matte Sand|1C1C1E 8.08|#C2B280 · 1C1C1E 8.08|#73694A · F2F2F7 4.90|
|`#8E9F80` Matte Sage|F2F2F7 2.54 → 1C1C1E 6.01|#8E9F80 · F2F2F7 2.54 → 1C1C1E 6.01|#637059 · F2F2F7 4.73|
|`#CD7F32` Matte Bronze|F2F2F7 2.82 → 1C1C1E 5.41|#CD7F32 · F2F2F7 2.82 → 1C1C1E 5.41|#915820 · F2F2F7 5.17|
|`#B5A642` Matte Brass|F2F2F7 2.21 → 1C1C1E 6.89|#B5A642 · F2F2F7 2.21 → 1C1C1E 6.89|#6B6124 · F2F2F7 5.58|
|`#B87333` Matte Copper|F2F2F7 3.40 → 000000 5.54|#B87333 · F2F2F7 3.40 → 000000 5.54|#9B6029 · F2F2F7 4.60|
|`#D4AF37` Matte Gold|1C1C1E 8.09|#D4AF37 · 1C1C1E 8.09|#7E671D · F2F2F7 4.90|
|`#808000` Matte Olive|F2F2F7 3.76 → 000000 5.01|#8E8F36 · F2F2F7 3.07 → 1C1C1E 4.96|#6B6B00 · F2F2F7 5.05|
|`#3F51B5` Matte Classic Blue|F2F2F7 6.16|#7689D0 · F2F2F7 3.01 → 1C1C1E 5.07|#3F51B5 · F2F2F7 6.16|
|`#E040FB` Matte Neon Purple|F2F2F7 2.99 → 1C1C1E 5.10|#E040FB · F2F2F7 2.99 → 1C1C1E 5.10|#9F2BB3 · F2F2F7 5.44|
|`#00E676` Matte Neon Green|1C1C1E 10.19|#00E676 · 1C1C1E 10.19|#007338 · F2F2F7 5.38|
|`#26A69A` Matte Persian Green|F2F2F7 2.69 → 1C1C1E 5.67|#26A69A · F2F2F7 2.69 → 1C1C1E 5.67|#18756C · F2F2F7 4.97|
|`#FF7043` Matte Coral|F2F2F7 2.46 → 1C1C1E 6.20|#FF7043 · F2F2F7 2.46 → 1C1C1E 6.20|#B54E2D · F2F2F7 4.60|
|`#A7FFEB` Matte Mint|1C1C1E 14.70|#A7FFEB · 1C1C1E 14.70|#436B62 · F2F2F7 5.35|
|`#9E9D24` Matte Mustard Yellow|F2F2F7 2.58 → 1C1C1E 5.92|#9E9D24 · F2F2F7 2.58 → 1C1C1E 5.92|#6F6E16 · F2F2F7 4.79|
|`#00BCD4` Matte Ocean Blue|1C1C1E 7.41|#00BCD4 · 1C1C1E 7.41|#006F7E · F2F2F7 5.26|
|`#009688` Matte Forest Teal|F2F2F7 3.29 → 1C1C1E 4.63|#009688 · F2F2F7 3.29 → 1C1C1E 4.63|#007E72 · F2F2F7 4.46 → FFFFFF 4.98|
|`#8D6E63` Matte Cocoa Brown|F2F2F7 4.14 → FFFFFF 4.62|#9A7E74 · F2F2F7 3.34 → 1C1C1E 4.57|#765C52 · F2F2F7 5.51|
|`#D8C08E` Champagne Gold|1C1C1E 9.60|#D8C08E · 1C1C1E 9.60|#6B5F44 · F2F2F7 5.63|

**B) 위젯 체크 타일(원색 면) 글자색이 바뀌는 색 = 19색** — 레퍼런스 앱(진한 Material 600 ~ 800 팔레트 + 흰 글자)과 달리 우리 팔레트가 무광 파스텔이라, 흰 글자를 지키면 읽히지 않는다.

|습관색|전 잉크 · 대비|후 잉크 · 대비|
|---|---|---|
|`#E57373` Matte Red|`#F2F2F7` 2.68|`#1C1C1E` 5.70|
|`#F06292` Matte Rose|`#F2F2F7` 2.74|`#1C1C1E` 5.56|
|`#BA68C8` Matte Purple|`#F2F2F7` 3.19|`#1C1C1E` 4.78|
|`#9575CD` Matte Deep Purple|`#F2F2F7` 3.30|`#1C1C1E` 4.62|
|`#7986CB` Matte Indigo|`#F2F2F7` 3.09|`#1C1C1E` 4.93|
|`#4DB6AC` Matte Teal|`#F2F2F7` 2.19|`#1C1C1E` 6.97|
|`#A1887F` Matte Brown|`#F2F2F7` 2.97|`#1C1C1E` 5.14|
|`#90A4AE` Matte Blue Grey|`#F2F2F7` 2.32|`#1C1C1E` 6.57|
|`#8E9F80` Matte Sage|`#F2F2F7` 2.54|`#1C1C1E` 6.01|
|`#CD7F32` Matte Bronze|`#F2F2F7` 2.82|`#1C1C1E` 5.41|
|`#B5A642` Matte Brass|`#F2F2F7` 2.21|`#1C1C1E` 6.89|
|`#B87333` Matte Copper|`#F2F2F7` 3.40|`#000000` 5.54|
|`#808000` Matte Olive|`#F2F2F7` 3.76|`#000000` 5.01|
|`#E040FB` Matte Neon Purple|`#F2F2F7` 2.99|`#1C1C1E` 5.10|
|`#26A69A` Matte Persian Green|`#F2F2F7` 2.69|`#1C1C1E` 5.67|
|`#FF7043` Matte Coral|`#F2F2F7` 2.46|`#1C1C1E` 6.20|
|`#9E9D24` Matte Mustard Yellow|`#F2F2F7` 2.58|`#1C1C1E` 5.92|
|`#009688` Matte Forest Teal|`#F2F2F7` 3.29|`#1C1C1E` 4.63|
|`#8D6E63` Matte Cocoa Brown|`#F2F2F7` 4.14|`#FFFFFF` 4.62|

- 보이는 변화가 크다: 사용자 예시 «핫핑크»(Matte Rose `#F06292`) 타일 · 머리띠 글자가 흰 → 거의 검정으로 바뀐다. 코드 범위는 함수 1개라 반박하지 않고 넣었지만, **별도 커밋(되돌리기 1줄)**으로 두고 아침 캡처를 사용자가 본 뒤 유지 · 되돌리기를 고르게 한다(«사용자가 정할 것» ④).
- 순수 검정 · 흰 잉크로 가는 색 3개(`#B87333` · `#808000` → 검정 · `#8D6E63` → 흰): «순수 검정 0»은 바탕 원칙이라 면 위 잉크에는 적용하지 않았다.

**C) 아침 캡처 더함**: C2에 Matte Teal `#4DB6AC`(전 2.19 · 가장 낮던 색) 습관을 하나 더 → 그 색의 위젯 체크 타일(완료 상태) · 상세 머리띠 · 기록 수정 대화 상자의 선택된 상태 칩(채운 면)을 찍는다. 핫핑크 타일도 같이.

## 사용자가 정할 것(LC 보강 2 · 구현 0)

| # | 안 | 바뀌는 것 | 근거 수치 |
|---|---|---|---|
| ① ㉤1 색 고르기 목록 줄이기 | **안 1: 37 → 36** — Matte Light Blue `#4FC3F7` 빼기(가장 가까운 Matte Blue `#64B5F6`와 Oklab 거리 3.9 — 팔레트에서 가장 가까운 쌍). 6열이 6줄로 맞는다. **안 2: 37 → 30** — 차례로 가장 가까운 쌍에서 1개씩 7개: Light Blue `#4FC3F7`(↔ Blue 3.9) · Brass `#B5A642`(↔ Mustard `#9E9D24` 4.9) · Copper `#B87333`(↔ Bronze `#CD7F32` 5.0) · Persian Green `#26A69A`(↔ Forest Teal `#009688` 5.2) · Sand `#C2B280`(↔ 샴페인골드 `#D8C08E` 5.2) · Coral `#FF7043`(↔ Deep Orange `#FF8A65` 5.4) · Lime `#DCE775`(↔ Yellow `#FFF176` 5.6). 남는 색끼리 최소 거리 3.9 → 5.7. | 색 고르기 대화 상자 · 무작위 배정 후보만. **이미 그 색을 쓰는 습관은 그대로**(저장된 hex는 그대로 그려진다 — 팔레트는 고르기 목록일 뿐). | Oklab 거리 × 100(눈으로 겨우 구분 ≈ 2 · 확실히 다름 ≈ 5 이상 — 어림) |
| ② ㉤2 라이트 테마 오렌지 → 중립 | `LightTokens.primary` 1줄. 바뀌는 자리 = 코드에서 primary를 직접 쓰는 **19곳**(`MainScreen` 10 · `WidgetConfigActivity` 5 · `InAppUpdateBanner` 2 · `HabitDetailScreen` 로딩 1 · `BadgesScreen` 1) + 색을 안 준 M3 부품(습관 밖). 습관 화면은 이미 `HabitAccentTheme`이라 영향 0. | 12-02 사용자 «라이트 테마는 바꾸지 않는다»를 **사용자가 풀어야** 한다 — 12-04 원칙 «색은 습관에서만»과 낮/밤이 어긋나는 마지막 자리. `HabitEntity` 기본 습관색(오렌지)은 그대로 둘 수 있다(습관 폴백과 앱 강조는 이 PR로 이미 분리됨). | — |
| ③ ㉤4 상세의 💡 문장 2줄 빼기 | 원문 ⓐ «💡 EMA 점수는 최근 완료 여부에 더 가중치를 둔 습관 형성 정도(0~100점)를 나타냅니다.»(`HabitDetailScreen.kt` 349 · 11sp 2줄 + 상자 여백 10dp×2) ⓑ «💡 날짜를 누르면 과거 실행 기록을 수정할 수 있습니다.»(499 · 12sp 1줄) | 상세 화면 높이 약 **85 ~ 90dp** 줄어듦(ⓐ 상자 ≈ 50dp + 간격 12 · ⓑ ≈ 16dp + 간격 12 — 어림) — 목록 줄 하나 반 정도. 상태 · 설정 추가 0(빼기만). | 어림 |
| ④ 위젯 · 머리띠 글자색 19색 변경(§3-b B) 유지? | 유지 = 읽힘(최저 4.51) · 레퍼런스와 모양 다름(파스텔 위 검정 글자). 되돌림 = 흰 글자 모양 · 19색에서 2.2 ~ 4.1:1 | 이 PR 안 · 되돌리기 = 커밋 하나 revert | §3-b |

## 4. 위젯

- 6종 + 오늘 목록 모두 `HabitWidgets.parseThemeColor(…habit.themeColor…)` 한 색을 막대 · 점 · 달력 칸 · 연속 기록 · 고리에 쓴다(Glance 파일들에서 테마 primary 사용 0 — `grep -c primary` = 0). 이번 고침은 폴백(골드 → 습관 기본색)뿐.
- 사용자 규칙 «수치가 기준인 습관에는 연속 기록 위젯이 없다 · 매일 하는 습관에는 있다» 대조: 지금 앱은 `StatsKind.STREAK.accepts = habitType != "VALUE"`(`widget/StatsWidgetModel.kt:23`) — **수치형 제외는 같다**. 차이 1개: 우리는 «체크형이면 빈도와 무관하게»(주 3회 같은 체크형도) 연속 위젯을 고를 수 있다. 사용자 문장의 «매일»이 조건인지 예시인지는 모름 — 고치지 않고 보고만. (앱 상세의 «연속 기록» 절은 레퍼런스 상세처럼 모든 습관에 보인다.)
- 밤 보정 기준(LC 게이트 관찰): 위젯 밤 `accent` = `markColor(c, bgBase)` — **불투명 바탕** 기준. 낮 `accent`는 기존대로 **가장 나쁜 배경** 기준. 기준이 달라 생기는 차이는 3.0 미만인 `#3F51B5` 한 색뿐이다(밤 보정값 `#5267BF` 3.45:1). 위젯 바탕 투명도를 낮추면 실제 대비는 배경화면에 달린다.
- 색을 못 읽을 때의 위젯 폴백 = 오렌지(`HabitWidgets.kt` `parseThemeColor` → `HabitFallbackAccent`). **워커 의견: 그대로 둔다** — DB 기본값(`HabitEntity.DEFAULT_THEME_COLOR_HEX` `#FF9800`) · 앱 화면 폴백과 같은 색이라 같은 습관이 앱과 위젯에서 같은 색으로 보인다. 중립 회로 바꾸면 «색이 없는 습관»처럼 보여 «색은 습관에서만» 원칙과 오히려 어긋난다.

## 9. 설정 파일 되돌리기 · 주 트리 최신화 (12-04 새벽)

- 전: ` M .claude/settings.json ?? .claude/handoff-patches/` (커밋 안 된 허용 11줄 + 줄바꿈 1 = 12줄: `gh pr merge` · `gh pr close` · `gh pr view` · `git branch -d` · `git ls-remote` · 원격 가지 삭제 `gh api -X DELETE …`)
- `git checkout -- .claude/settings.json` 뒤: `?? .claude/handoff-patches/`
- `git pull --ff-only origin main` → 9e94ff7 → **3770df5**(`## main...origin/main` · 앞뒤 차 0).
- `.claude/handoff-patches/verifyReleaseKeeps-dex-20261201.patch`(6,131 B · 12-01 17:00): 12-01 «verifyReleaseKeeps dex 대조» 작업의 인계용 패치 파일로 보인다(#67로 머지된 일) — 지우지 않음.

## N4. 아침 실행 체크리스트 (08시 뒤 · LC `[HEAVY?]` → `[GO]` 한 번으로 묶음)

모두 worktree 이 가지의 worktree(`.claude/worktrees/habit-color`)에서. 먼저 `cp ../../../local.properties .`(메인 체크아웃의 것 · gitignore). `gradlew --stop` 금지(공유 데몬).

| 순서 | 명령 | 통과 기준 | 시간 |
|---|---|---|---|
| A0 | `ListAgents`로 다른 창 gradle · 에뮬레이터 여부 확인 · 여유 RAM 확인 | 다른 무거운 작업 0 | 1분 |
| A1 | `./gradlew.bat testDebugUnitTest` | BUILD SUCCESSFUL · 실패 0 · 시험 수 = 어제(#83 시점) + 4(`HabitAccentSchemeTest`) · `DefaultHabitColorTest` 4개 통과 | ~6분 |
| A2 | (실패하면) 그 시험만 `--tests` 재실행 · 원인 고침 · 커밋 | 실패 0 | — |
| B1 | **앞 크기**: 이미 origin/main 3770df5에 서 있는 worktree `.claude/worktrees/widget-style`(local.properties 복사)에서 `./gradlew.bat assembleRelease` → `app/build/outputs/apk/release/*.apk` 크기 KB | 수치 1개 | ~5분 |
| B2 | 이 가지에서 같은 명령 → 뒤 크기 | 앞뒤 차 ±5 KB 안팎(코드 몇십 줄) · 의존성 0 · 권한 0(`git diff origin/main -- app/build.gradle.kts app/src/main/AndroidManifest.xml` 빈 출력) | ~5분 |
| C1 | 에뮬레이터(API 34 AVD · RAM 여유 4GB 이상일 때) 기동 · `./gradlew.bat installDebug` | 설치 성공 | ~4분 |
| C2 | 습관 4 ~ 5개: 핫핑크(`#F06292` Matte Rose) · 초록(`#81C784`) · 샴페인골드(`#D8C08E` — 색 고르기 마지막 줄) · Matte Teal `#4DB6AC`(§3-b C) · (선택) Classic Blue `#3F51B5`(밤 보정) | 목록에 보임 | — |
| C3 | 캡처 → 레포 밖 캡처 폴더 `habit-color-20261204/`: ① 목록(밤) ② 상세 3개(밤) ③ 상세 1개(낮) ④ 만들기 화면 칩 · 포커스된 입력 칸(라벨 · 커서가 습관색) ⑤ 수치 입력 대화 상자 ⑥ 설정(스위치 · 백업 버튼이 중립 회) ⑦ 위젯 3종 이상(체크 · 달력 · 연속) ⑧ 핫핑크 · Teal 체크 타일(완료) · 기록 수정 상태 칩(채운 면) — 글자색(§3-b) | 습관 맥락에 골드 0 · 설정에 골드 0 | ~10분 |
| C4 | 비교판 1장: 기준 `…1796297261734.jpg` · `…1796297511835.jpg` 옆에 ②⑦ | PNG 1장 | 파이썬 1줄(PIL) |
| C5 | **b66b79a 비교판(LC 12-04 · 사용자가 그림으로 고름)**: 핫핑크 `#F06292` 습관 하나로 «상세 머리띠 · 채운 단추(기록 수정 선택 칩) · 위젯 체크 타일(완료)»을 ⓐ b66b79a 있는 판(가지 HEAD) ⓑ 없는 판(`git revert --no-commit b66b79a` → `installDebug` → 캡처 → `git revert --abort`로 되돌림 · 커밋 0) 두 벌로 찍어 나란히 1장 → 레포 밖 캡처 폴더 `habit-color-20261204/onaccent-compare.png` · 장마다 대비 캡션(ⓐ `#1C1C1E` 5.56 · ⓑ `#F2F2F7` 2.74) | PNG 1장 · 작업 트리 깨끗 | ~8분 |
| D1 | critic(`.claude/agents/critic.md` · effort high) → draft PR → LC `[GATE?]` | critic PASS | — |

## N4-결과. 아침 실행(12-04 11:01 ~ · LC `[GO]` · worktree에서 실행)

| 번호 | 결과 |
|---|---|
| A1 | 첫 실행 **23/203 실패** — `ExceptionInInitializerError` → `TokensKt.getDarkTokens()` null. 원인: `DarkNeutralAccent`를 `Tokens.kt` 맨 윗줄 값으로 두어 `CharcoalSets` 초기화 → `TokensKt` 초기화 → `DarkTokens = CharcoalSets.selected`(아직 null) 고리. `Color.kt`로 옮김(7577d36) → **203/203 통과**. c032c7e 뒤 다시 **203/203** |
| B1 · B2 | `assembleRelease`(미서명 · 같은 방법): main 3770df5 **3,454,738 B** → 가지 **3,454,738 B**(차 0). `classes.dex` 압축 전 3,903,400 → 3,907,464(+4,064) · 압축 후 +2,203 — zip 정렬 여백에 흡수 |
| C | AVD lc_api30 · `-gpu swiftshader_indirect` · 밤 모드 · 습관 5개(핫핑크 · 초록 · 샴페인 · Teal · #3F51B5)와 60일 기록은 sqlite3로 넣음(가짜 이름 · 사람 정보 0). 검은 화면 0 |
| 캡처 | 레포 밖 캡처 폴더 `habit-color-20261204/` — c1 홈 · c2/c3/c3b 핫핑크 상세 · c4 샴페인 상세 · c5/c5b #3F51B5 상세 · c6 핫핑크 편집 · x-with/without-top/cal 4장 · **onaccent-compare.png** |
| C5 | 비교판: ⓐ 있는 판 잉크 `#1C1C1E` 5.56:1 · ⓑ 없는 판 `#F2F2F7` 2.74:1. 머리띠와 실행 이력 완료 칸(같은 `onAccent` 규칙). ⓑ APK는 `git revert --no-commit b66b79a` → `assembleDebug` → `git revert --abort`(커밋 0 · 트리 깨끗 확인) |
| 고침 | #3F51B5 캡처에서 원색이 남은 곳 8개를 찾아 c032c7e로 고침. 글자 → `primary`(4.5): 달성률 숫자 · 기간 단추 · 기록 대화상자 저장 · 편집 저장 · 알림 시각. 선 · 조작 요소 → `markColor`(밤 3.0): EMA 고리 · 입력칸 테두리 · 스위치 길. 면은 원색 |
| critic | **PASS**(Low 2 · 정보 2). Low 1 = 수치 입력 대화상자 «저장» 글자 · 입력칸 테두리가 원색(main에도 같음) → 이 PR에서 고침(글자 `primary` · 테두리 `markColor`) — **컴파일 · 시험은 다음 LC `[GO]`(위젯 캡처 차례)에서** |
| 끝 | 에뮬레이터 끔(홈 화면으로 돌린 뒤) · `gradlew --stop` · Kotlin 데몬 PID로 끔 → java 0 · emulator 0 |

### 2차(12-04 오후 · LC `[GO]` · worktree에서 실행)

| 번호 | 결과 |
|---|---|
| 시험 | 31e6c8b에서 `./gradlew.bat testDebugUnitTest` → **207/207 통과**(203 + `TokensInitOrderTest` 4). 첫 판(부모 = `getPlatformClassLoader`)은 컴파일 실패(android.jar API에 없음) → 부모 `null`로 고침. 7577d36 앞 배치(`DarkNeutralAccent`를 `Tokens.kt`에)로 되돌리면 `charcoalSetsFirst_darkTokensReady`가 실패함을 확인 |
| 위젯 | 홈 화면(밤 · 배경 «휴대전화 설정 따름»)에 4개: 체크 핫핑크(오늘 완료 · 고리 원색) · 체크 샴페인(고리 원색 · 3.0 넘음) · 체크 #3F51B5(고리가 `markColor`로 밝아짐) · 이력 캘린더 핫핑크(이름 · 점 습관색). 위젯 처음 놓을 때 «Problem loading widget» 1회 — logcat `Failed to open APK … I/O error`(설치 직후 런처가 옛 APK 경로를 쥠) → 런처 다시 시작 뒤 정상. 앱 결함 아님 |
| 캡처 | 레포 밖 캡처 폴더 `habit-color-20261204/` — `widgets-home-dark` · `widget-check-hotpink` · `widget-check-champagne` · `widget-check-3F51B5` · `widget-stats-calendar-hotpink` · `edit-label-main` · `edit-label-branch` |
| «색» 이름표 | main(3770df5) 편집 화면도 같은 자리에서 잘림(density 360) → 이 PR 밖 |
| 끝 | 에뮬레이터 홈으로 돌린 뒤 `emu kill` · adb 서버 끔 · gradle 데몬 0 · java 0 · emulator 0 |

남은 것(이번 PR 밖 · 기록만)
- 홈 목록 줄의 도넛 호(`MainScreen.kt` `drawArc(color = themeColor)`)가 원색(밤 #3F51B5 대비 3 미만 · main에도 같음). 목록의 체크 표시는 이미 `markColor` — 목록은 여러 습관이 섞이는 화면이라 이번 범위(습관 화면) 밖. 다음 발주 후보.
- 점수 추이 그래프 마지막 날짜 이름표가 세로로 꺾임(이 가지는 그 파일을 건드리지 않음) · 편집 화면 «색» 칸 이름표 잘림(main에도 같음 · 2차 표).
- ㉤5(오늘 날짜 강조 약함) — c1 홈에서 «금 4» 열이 다른 열과 구분 안 됨 → 사용자가 정할 것에 둔다.

## N6. effort 적용 확인(REF-2026-1015 §4)

- `.claude/settings.json`(커밋본) `modelSettings.effortLevel = "medium"`(50-52줄) = 정본 «세션 medium 기본»과 같다.
- `.claude/agents/critic.md` `effort: high` · `.claude/agents/scout.md` `effort: low` = 정본 «critic high · 수집 low»와 같다. 고칠 안 없음.

## 커밋(push됨 · PR #84 draft)

- 2ad9be3 샴페인골드 → 팔레트 · 다크 강조 중립 · `HabitAccentTheme` · 폴백 · DESIGN_GUIDE · 시험
- 6882f7d 밤 3.0 미만 습관색 선 · 점 · 조작 요소 보정(`markColor`) · 위젯 면 `Colors.face` · 시험
- 1d7adac REPORT §0
- b66b79a `onAccent` 대비 큰 잉크(§3-b · 되돌리려면 이 커밋 하나만 revert)
- fefbb76 · ef27b12 · 6a1b81f REPORT(§3-b · C5)
- 7577d36 정적 초기화 고리 해소(`DarkNeutralAccent` → `Color.kt`)
- c032c7e 상세 · 편집 화면에 남은 원색 8곳(글자 `primary` · 선 · 조작 요소 `markColor`)
- d7e0e18 REPORT 아침 결과
- 94b8795 critic Low 1 — 수치 입력 대화상자 2줄 · REPORT 정리
- (LC 게이트 차단 1) 이 문서의 로컬 절대 경로 제거 · 초기화 순서 전용 시험 `TokensInitOrderTest` · 위젯 기준 · 폴백 의견
- b68485a main(d88f3b4) merge — `docs/DESIGN_GUIDE.md` 충돌 손으로 풂
- 31e6c8b `TokensInitOrderTest` 부모 로더 `null`
- (이 커밋) REPORT 재개 지점 · 2차 결과 · AGENT_STATUS · WORKLOG

## 모름(밤에 실행하지 못해 모르는 것)

> 12-04 아침 갱신: 1 = 컴파일 성공(시험 203/203) · 2 = 통과 · 3 = 편집 화면 칩 면이 습관색(c6)으로 물려받음 확인 · 4 = c1에서 «금 4» 열 강조 없음(사용자가 정할 것) · 5 = 이번에 색 고르기 화면은 찍지 않음.

1. 컴파일 성공 여부(새 import `LocalTextSelectionColors` · `TextSelectionColors` · `MaterialTheme` in Tokens.kt · `@Suppress` 붙은 표현식 함수) — A1에서 확인.
2. `HabitAccentSchemeTest`의 라이트 대비(4.5) — 파이썬 Oklab 시뮬레이션 최저 4.54로 통과 예상이나 Compose `lerp` 실측은 아침.
3. 다이얼로그(`AlertDialog`)가 `HabitAccentTheme`의 MaterialTheme을 물려받는지(컴포지션 로컬은 대화 상자 창으로 전달되는 것이 Compose 규칙) — C3 ④⑤ 캡처로 확인.
4. 오늘 날짜 강조가 사라져 보이는 정도(§2 부작용 1) — C3 ①.
5. 색 고르기 마지막 줄 1색 배치의 모양(§3) — C3 ④.
6. `WidgetPaletteTest`의 «밤에 바뀌는 색 = `#3F51B5` 하나»와 `HabitAccentSchemeTest`의 같은 단언 — 파이썬 시뮬레이션은 바탕 · 카드 모두 1색이나 Compose 실측은 A1.
7. 위젯 밤 `#3F51B5` 점 · 글자의 실제 모양 — 캡처에 그 색 습관을 하나 더 넣으면 확인(C2에 선택 추가).
