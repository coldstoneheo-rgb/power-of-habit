# REPORT — TASK-2026-1201 습관의 힘: 홈 화면 위젯 로딩 멈춤 수리 · 레퍼런스 위젯 조사

> 발주: LC `life-coordinator-8b` · origin:user(«습관의 힘 위젯이 동작하지 않아 …») · 2026-12-01 03:0x · 워커 창 `power-of-habit-01`

## 맨 위 — 사용자가 볼 것
- **고쳤습니다(새 빌드가 필요합니다).** 원인은 출시용 빌드에서만 생기는 축소(R8) 문제 2개 + 위젯 읽기 순서 문제 1개였습니다. 디버그 빌드에서는 보이지 않아 지금까지 못 잡았습니다.
- 비공개 테스터에게 닿으려면 이 PR 머지 뒤 **새 서명 빌드 → 비공개 트랙 업로드**(사용자 손 · 서명 비밀번호)가 필요합니다. 이미 멈춰 있는 위젯은 **업데이트만으로** 다시 그려집니다 — 옛 빌드에서 위젯 5개를 멈춘 뒤 데이터를 지우지 않는 덮어 설치만 했더니(앱 열기 · 위젯 다시 놓기 0) 약 6초 안에 5개 모두 그려졌습니다(캡처 13 → 14).
- 레퍼런스 위젯 조사표: `docs/WIDGET-REFERENCE-2026-12.md` — 1×1 탭 동작은 레퍼런스와 같고, 새 위젯 종류는 표를 보고 고르시면 됩니다.

## 완료 조건 체크리스트
- [x] 1. 재현 — R8 릴리스 APK(임시 키 · 코드 = main b2036d9) · 에뮬레이터 Android 16 · Pixel 런처: 1×1을 놓고 습관을 골라도 30초 넘게 로딩(캡처 `01-before-r8-stuck-30s.png`). 디버그 빌드는 돌리지 않았다 — 원인 ①②가 R8 생성자 제거라 디버그(축소 없음)에서는 생기지 않는다(음성 시험으로 규칙 1줄이 결과를 가르는 것을 확인 · 아래 4).
- [x] 2. 원인 — 아래 «원인» 3개 · logcat 근거
- [x] 3. 고친 뒤 같은 릴리스 빌드 (a)~(e) — 아래 표 · 캡처 15장((e) 재촬영 · 업데이트 회복 13 · 14 추가)
- [x] 4. 재발 방지 — `verifyReleaseKeeps`(릴리스 빌드마다 R8 seeds에서 생성자 확인 · 규칙을 빼면 빌드 실패 확인) + `WidgetSessionReadTest`(원인 ③)
- [x] 5. 레퍼런스 조사표 — `docs/WIDGET-REFERENCE-2026-12.md`(GPL-3.0 · 코드 복사 0)
- [x] 6. PR · REPORT · [DONE] 게이트 요청
- [x] 7. WorkManager 규칙이 안 먹은 까닭 — 아래
- [x] 8. 같은 까닭의 다른 길 — 아래 표

## 원인(한 문장씩)
1. **로딩 멈춤**: R8이 `androidx.work.OverwritingInputMerger`의 인자 없는 생성자를 지워, Glance가 위젯을 그리려고 넣은 WorkManager 작업이 만들어지지 못했다 — logcat `WM-WorkerWrapper: Could not create Input Merger androidx.work.OverwritingInputMerger` · `InstantiationException: … has no zero argument constructor`(3회 · 에뮬레이터 시계 18:12~18:13 GMT = 03:12~03:13 KST). 아래 logcat 시각은 모두 에뮬레이터 시계(GMT)다.
2. **체크 탭 무시**(①을 고친 뒤 드러남): R8이 `ToggleCheckAction` 생성자를 지워 탭이 버려졌다 — logcat `GlanceAppWidget: BroadcastReceiver execution failed` · `NoSuchMethodException: com.example.powerofhabit.widget.ToggleCheckAction.<init> []`.
3. **고른 습관이 안 보임**(①을 고친 뒤 드러남): `provideGlance`가 습관 선택을 `provideContent` 앞에서 읽어 세션당 한 번만 읽혔다 — 위젯을 놓는 순간 시작된 세션이 살아 있는 동안 설정 화면이 고른 값이 반영되지 않아 «습관 선택»이 남았다(캡처 `05-bug3-picked-but-stale-before-fix.png` · `CheckGlanceWidget.kt` 수정 전 `getAppWidgetState` → `provideContent`).

수정: `app/proguard-rules.pro`(keep 2줄) · `CheckGlanceWidget.kt` · `CalendarGlanceWidget.kt`(습관 선택 = `currentState`, DB = Room Flow, «오늘» = 자정마다 바뀌는 Flow — 모두 composition 안) · `HabitWidgets.todayFlow()`.

## 7 — WorkManager 자체 규칙이 왜 안 먹었나
Glance 1.2.0이 끌어오는 `work-runtime` **2.7.1**(Gradle 캐시에 이 판 하나 · `~/.gradle/caches/modules-2/files-2.1/androidx.work/work-runtime/2.7.1/…aar` 안 `proguard.txt` 2줄째)의 규칙은 `-keep class * extends androidx.work.InputMerger` — 멤버 지정이 없다. AGP **9.2.1**(`gradle/libs.versions.toml:2`)의 R8은 full mode가 기본이라 멤버 지정 없는 `-keep class`는 클래스 이름만 지키고 기본 생성자는 지키지 않는다. 그래서 클래스는 남고 생성자만 지워졌다(오류 문구 «has no zero argument constructor»와 일치). `ToggleCheckAction`도 같은 꼴이다: Glance 1.2.0 aar `proguard.txt:21`에 `-keep public class * extends androidx.glance.appwidget.action.ActionCallback`이 있지만 멤버 지정이 없어 생성자는 지켜지지 않았다(LC 검수 지적으로 고침 · 워커 재확인).

## 3 — 고친 뒤 같은 릴리스 빌드(에뮬레이터 · 캡처 `D:\사진\power-of-habit\widget-fix-20261201\`)
| 항목 | 결과 | 근거 |
|---|---|---|
| (a) 새 1×1을 놓고 고르면 3초 안 | **통과** — 설정 창이 닫히기 전에 그려짐 | logcat `notify widget update … id: 5` 18:51:16.007 < 설정 창 닫힘 18:51:16.395 · `09-new-1x1-drawn-on-pick.png` |
| (b) 체크형 탭 → 바로 바뀜 · 앱도 같은 상태 | **통과** — 2초 안 «완료» ↔ «미완료» · 앱 오늘 칸 «완료» | `03-check-tap-completed.png` · `04-app-same-state.png` |
| (c) 수치형 탭 → 입력 창 → 저장 뒤 갱신 | **통과** — «Read · 수치 (p) · 목표 10 p» 창 → 12 저장 → 위젯 «12 p»(목표 달성 색) | `06-value-tap-input.png` · `07-value-saved-widget-updated.png` |
| (d) 2×2 달력 | **통과** — «SStre 11월» 격자 · 오늘 링 | `08-calendar-widget-drawn.png` |
| (e) 재부팅 뒤 | **통과** — 홈 화면이 다 그려진 뒤(아이콘 줄 · 검색 막대 보임) 위젯 4개 모두 그려짐 · 앱 프로세스 logcat 예외 0(E 2줄은 `jdwp` · `ashmem` 시스템 안내) | `10-after-reboot.png`(12-01 재촬영 · 첫 판은 런처가 합성되기 전에 찍혀 배경뿐이었음 — LC 지적) |
| 업데이트만으로 회복 | 옛 빌드(main b2036d9 · R8) 덮어 설치(`adb install -r -d`, 데이터 유지) → 새 1×1 추가 · «Read» 고름 → 30초 뒤 위젯 5개 모두 로딩(`Could not create Input Merger` 2회) → 수정본 덮어 설치(`adb install -r`, 앱 열기 · 위젯 다시 놓기 0) → 약 6초 안에 5개 모두 그려짐 · 옛 빌드에서 고른 «Read»도 유지 · 예외 0 | `13-update-test-old-build-stuck.png` → `14-update-test-after-overlay-install.png` · 첫 관찰 `02-after-update-existing-widget.png` |
- 에뮬레이터 주의: 화면을 연 직후 · 앱을 바꿔 깐 직후의 탭 몇 번은 기기가 느려 버려졌다(`InputDispatcher` 지연 · 같은 탭을 다시 하면 동작) — 앱 쪽 오류 로그는 0.

## 8 — 같은 까닭으로 릴리스에서만 깨질 수 있는 다른 길(같은 릴리스 빌드)
| 길 | 결과 | 예외(`InstantiationException` · `ClassNotFoundException` · `NoSuchMethodException`) |
|---|---|---|
| 알림 예약 → 울림 | 19:00 예약 → 19:01:11 알림 표시(`habit_reminder_channel`) · `11-reminder-fired.png` | 0 |
| 재부팅 뒤 알림 복원 | 부팅 뒤 `HabitReminderReceiver` 알람 다시 등록(12-01 19:00) | 0 |
| JSON 내보내기 · 가져오기 | 1,753바이트 파일(`formatVersion 1` · 습관 2) → 가져오기 «기존 일치 2 · 건너뜀 2» · `12-json-import-done.png` | 0 |
| 위젯 설정 화면 | 3번 열고 고름(1×1 둘 · 2×2 하나) | 0 |
| Drive 백업 · 복원 | **미확인** — Google 로그인 필요(발주대로 건너뜀) | — |

## 로컬 검사 기록(worktree `.claude/worktrees/widget-fix` · 보정 뒤 다시 실행: assembleRelease + testDebugUnitTest exit 0 · 131/0)
- `./gradlew.bat assembleRelease`(임시 키) exit 0 · `> Task :app:verifyReleaseKeeps` «2개 생성자 유지 확인»
- 음성 시험: InputMerger 규칙을 잠시 빼고 `assembleRelease` → `verifyReleaseKeeps FAILED` «R8이 생성자를 지웠습니다 … OverwritingInputMerger()» · 규칙 복원
- `./gradlew.bat testDebugUnitTest` exit 0 · 131 tests / 0 failures(새 2)
- `git diff --check` exit 0

## 남은 약점(LC 검수 관찰)
- `verifyReleaseKeeps`가 예전 seeds 파일로 통과할 수 있던 점 → **고침**: R8 직전에 seeds를 지운다(`app/build.gradle.kts` `minifyReleaseWithR8` `doFirst`). 고친 뒤 `assembleRelease` 통과 확인.
- 위젯 첫 읽기 전 한 프레임은 빈 타일이다(`data == null` — 로딩 고리 아님). 에뮬레이터에서는 눈에 띄지 않았다(고르는 즉시 그려짐). 남김.
- 에뮬레이터의 덮어 설치는 versionCode가 같은 빌드끼리였다(둘 다 99 — 커밋 수 기준). Play 업데이트는 versionCode가 커지는 설치라 같은 길(패키지 교체 → 위젯 갱신)을 탄다고 보지만 실기기는 미확인.

## 한 일 / 발견 / 필요한 것
**발견**
- 1×1 위젯 접근성: 상단 🏆 버튼 이름 없음은 #58에 적은 그대로(이 PR 범위 밖).
- 런처가 위젯을 처음 놓을 때 Glance 세션이 먼저 시작된다 — 앞으로 위젯 코드는 `provideContent` 안에서만 읽는다(시험이 지킨다).
- 서명 스크립트(`scripts/sign-release.sh`)는 `bundleRelease`를 부르므로 `verifyReleaseKeeps`가 자동으로 따라 돈다(`minifyReleaseWithR8` 뒤).
**LC · 사용자에게 필요한 것**: PR 게이트 → 머지 → 새 서명 빌드 · 비공개 트랙 업로드(사용자 손) → 실기기 DEVICE-QA 06 · 07.

## effort
세션 medium 그대로 — 올린 곳 없음. 서브에이전트 1(레퍼런스 공개 저장소 읽기 · web-fetch).
