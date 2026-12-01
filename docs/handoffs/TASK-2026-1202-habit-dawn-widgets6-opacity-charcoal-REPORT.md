# TASK-2026-1202 — 위젯 6종 · 불투명도 · 차콜 + 골드 · 아침에 서명만 — REPORT (창 ② power-of-habit-60)

## ▶ 아침에 사용자가 할 것(맨 위)
1. **머지**(사용자 손 · 아래 «아침 머지 순서»). 권하는 길 = 가지 하나(`feature/widgets-reference`)만 base를 main으로 바꿔 머지 — 이 가지에 #68 · #65 · #66 · #69 · #70이 모두 들어 있다.
2. 머지 뒤 워커가 새 main SHA를 알려 주면, 레포 루트 Git Bash에서 **명령 1줄**:
   ```
   git checkout main && git pull --ff-only origin main && scripts/sign-release.sh --expect <워커가 알려 준 main SHA>
   ```
   (서명 스크립트는 main · HEAD = origin/main일 때만 서명한다. 끝 코드 0 = 업로드 키와 AAB 서명 일치.)
3. **서명 뒤 워커가 할 일**(LC `origin:user` 메시지로 «배포 위임» 절이 서면 워커가 Chrome에서):
   - AAB(`app/build/outputs/bundle/release/app-release.aab`) 병합 매니페스트의 versionCode(> 102) · 패키지 이름 확인
   - Play 콘솔 › 비공개 테스트 - Alpha › 새 버전 만들기 › AAB 올리기 · 출시 노트 = `docs/store-listing/UPLOAD-PREP-WIDGETS6-2026-12.md` §3(실린 종에 맞춰 «새 위젯» 줄 정리)
   - 게시 선택지: (가) «검토를 위해 보내기»까지 · (나) 출시 노트까지만 두고 사용자가 보내기. 프로덕션은 하지 않는다.

## ▶ 인계 1쪽(이어받는 창이 먼저 읽을 것 · 종이 끝날 때마다 고친다)
- 서명할 가지 = **`feature/widgets-reference`**(worktree `.claude/worktrees/widgets-ref`). base(PR) = `feature/widget-opacity`(#70).
- 쌓인 사슬: main ← #65 `daec72e` ← #66 `02e4366` ← #69 `1eaed07` ← #70 `1e13832` ← 위젯 가지. #68(`2964341`)은 위젯 가지에 merge로 들어옴(`b67587d`).
- 다음 할 일: ⑤ 빈도 → ⑥ 점수 꺾은선 → 에뮬레이터에 6종 + 오늘 목록 놓기(R8 빌드) · 캡처(`widgets6-20261202/`) · 조건 9 대조 → 설계 1쪽 문서(`docs/WIDGET-DESIGN-2026-12.md`) → critic.
- 밟은 함정: 위젯 화면 캡처는 `adb emu screenrecord screenshot`(`exec-out screencap`은 앱 화면이 검게 나옴) · 앱 첫 화면 그리기가 느려(스위프트셰이더) 탭이 무시될 수 있음 → 강제 종료 후 `am start -W` · 불투명도는 위젯이 설정 흐름을 구독해야 살아 있는 세션이 다시 그림(#70 `9deddeb`).

## 완료 조건 체크리스트(발주서 §3 번호)
- [x] 5) 위젯 설계 1쪽 — **일부**: 종별 방식은 코드 · 커밋 메시지에. 레퍼런스 앱 에뮬레이터 캡처 · 문서 1쪽은 아직.
- [x] 6) 불투명도 — 실측 · 캡처 10장 · 고침(`9deddeb`) · draft #70(LC 게이트 PASS-관찰).
- [ ] 8) 6종 — 끝난 종(코드 · 시험): ① 체크 점수 고리 · ② 이력 · ③ 연속 · ④ 목표. 남은 종: ⑤ 빈도 · ⑥ 점수. 기기 렌더 확인 전.
- [ ] 9) 체크 점수 = 상세 점수(시험은 있음 · 기기 대조 전)
- [ ] 10) R8 빌드 에뮬레이터 캡처 · 다시 그리기 실측
- [ ] 11) verifyReleaseKeeps 전/후 · 시험 원문 · critic · 관찰 A · D — **A · D · 전/후 됨**, critic 남음
  - 전(main · #68): Manifest 구성요소 32 · 클래스 41 → 후(이 가지 `3bf7b46`): **Manifest 구성요소 36 · 클래스 45**(+ TodayList · History · Streak · TargetGoal receiver) · Worker 5개 그대로(새 Worker 0).
  - D 원문(worktree `widgets-ref` · `./gradlew.bat bundleRelease testDebugUnitTest` · 서명 없음 = keystore.properties 없음):
    ```
    > Task :app:testDebugUnitTest
    > Task :app:verifyReleaseKeeps
    verifyReleaseKeeps: dex 1개에서 45개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 36 + application 2 + startup 4 + 손 목록 3) · Worker 5개 (Context, WorkerParameters) 생성자 확인 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]
    > Task :app:packageReleaseBundle
    > Task :app:signReleaseBundle
    > Task :app:bundleRelease
    BUILD SUCCESSFUL in 7m 31s
    93 actionable tasks: 51 executed, 4 from cache, 38 up-to-date
    ```
    결과 XML 합계 = **164 tests · 0 failures · 0 errors** · #66 `4d20555`의 시험이 돈 것: `TodayListModelTest.skippedValueRow_hasNoValueText` · `TodayListModelTest.missingAtMostValue_hasSpokenText`(testcase 줄 확인). 첫 시도는 빌드 중 소스를 고쳐 `lintVitalAnalyzeRelease`가 «No fir element was found»로 깨졌고, 편집을 멈춘 뒤 다시 돌려 위가 나왔다.
  - A(`fd0aede`): `./gradlew.bat :app:verifyReleaseKeeps -PverifyReleaseKeeps.dropClasses=androidx.work.impl.workers.DiagnosticsWorker` → exit=1 «고장 주입이 켜진 실행입니다 … 주입 실행은 통과로 끝나지 않습니다.»(이 주입은 판정만으로는 통과하는 경우 — 사슬 밖 Worker를 후보에서 뺌).
- [ ] 12) 서명 가지 · 버전 안 · 출시 노트 초안(초안은 있음: `docs/store-listing/UPLOAD-PREP-WIDGETS6-2026-12.md`)
- [ ] 13) 이 문서 맨 위(초안 있음)
- [ ] 14) 끝난 종까지만 싣는 상태(지금: 커밋마다 시험 초록 · 매니페스트에 든 종 = 끝난 종)

## 종별 커밋 표(`feature/widgets-reference`)
| 종 | 커밋 | 단위 시험 | 고르기 화면 이름 | 크기 | 습관 유형 |
|---|---|---|---|---|---|
| ① 체크(점수 고리) | `1001660` | 159/0 | 습관 체크(기존) | 1×1 | 모두 |
| ② 이력 | `4187747` | 162/0 | 습관 이력 | 2×2 | 모두 |
| ③ 연속 | `73704ff` | 163/0 | 습관 연속 | 2×1 | 체크형만 |
| (#68 merge) | `b67587d` | — | — | — | — |
| (관찰 A) | `fd0aede` | — | — | — | — |
| ④ 목표 | `3bf7b46` | 164/0 · bundleRelease 통과 | 습관 목표 | 2×2 | 수치형만 |

## 아침 머지 순서(12-b)
(서명 가지를 모은 결과로 채운다 — 아래 «한 일»의 merge 기록 참조)

## 한 일 / 발견
- #69: 게이트 관찰 11-a ~ 11-e → `1eaed07`(153/0) · LC 재게이트 PASS.
- #70: 창 ①의 불투명도가 기기에서 안 먹던 것 → 원인(살아 있는 Glance 세션은 `update()`만으로 다시 안 그림) · 고침 · 시험 2 · 캡처 10장. «투명»에서 시스템 낮 + 어두운 배경화면 · 시스템 밤 + 밝은 배경화면은 글자가 약하다(캡처 `day-min-darkwall` · `night-min-lightwall`) — 고치지 않음(LC 결정). 대안 견적: 글자 뒤 반투명 띠 1 ~ 2시간 · 배경화면 밝기로 글자색(`WallpaperManager.getWallpaperColors`) 2 ~ 3시간 · 최소 단계 25로 10분.
- effort: 세션 기본 그대로(올린 곳 없음).
