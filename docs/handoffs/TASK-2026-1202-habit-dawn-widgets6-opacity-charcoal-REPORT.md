# TASK-2026-1202 — 위젯 6종 · 불투명도 · 차콜 + 골드 · 아침에 서명만 — REPORT (창 ② power-of-habit-60)

## ▶ 아침에 사용자가 할 것(맨 위)
1. **머지**(사용자 손 · 아래 «아침 머지 순서»). 권하는 길 = **#71 하나**(`feature/widgets-reference`)의 base를 main으로 바꿔 스쿼시 머지 — 이 가지에 #68 · #65 · #66 · #69 · #70이 모두 들어 있다.
2. 머지 뒤 워커가 새 main SHA를 알려 주면, 레포 루트 Git Bash에서 **명령 1줄**:
   ```
   git checkout main && git pull --ff-only origin main && scripts/sign-release.sh --expect <워커가 알려 준 main SHA>
   ```
   서명 스크립트는 main · HEAD = origin/main일 때만 서명한다(그래서 머지가 먼저). 끝 코드 0 = 업로드 키와 AAB 서명 일치. 예상 versionCode = **106 (1.0.106)**(#71 스쿼시 1회 기준).
3. **서명 뒤 워커가 할 일**(LC `origin:user` 메시지로 «배포 위임» 절이 서면 워커가 Chrome에서):
   - AAB(`app/build/outputs/bundle/release/app-release.aab`) 병합 매니페스트의 versionCode(> 102) · 패키지 `com.woodpeckerai.powerofhabit` 확인
   - Play 콘솔 › 비공개 테스트 - Alpha › 새 버전 만들기 › AAB 올리기 · 출시 노트 = `docs/store-listing/UPLOAD-PREP-WIDGETS6-2026-12.md` §3 그대로(249자)
   - 게시 선택지: (가) «검토를 위해 보내기»까지 · (나) 출시 노트까지만 두고 사용자가 보내기. 프로덕션은 하지 않는다.

## ▶ 인계 1쪽(이어받는 창이 먼저 읽을 것)
- 서명할 가지 = **`feature/widgets-reference`**(PR **#71** draft · head `690b093` 코드 + 이 문서 커밋 · worktree `.claude/worktrees/widgets-ref`). PR base = `feature/widget-opacity`(#70).
- 쌓인 사슬: main(`f5f2ec4` · 105커밋) ← #65 `daec72e` ← #66 `02e4366` ← #69 `1eaed07` ← #70 `1e13832` ← #71. #68 `2964341`은 #71에 merge(`b67587d`). #65 head는 #71의 조상은 아니지만 `git merge-tree`로 합친 트리 = #71 트리(내용 포함 · 충돌 0).
- 끝난 것: 조건 6 · 8 · 9 · 10 · 11 · 12 · 13 · 14. 남은 것: 조건 5의 «레퍼런스 앱 에뮬레이터 캡처»(아래) · critic 관찰 8건(고치지 않음).
- 에뮬레이터 상태(`lc_pixel8_api36`): R8 임시 키 빌드 versionCode 202 설치 · 홈 1쪽 체크 1×1 · 연속 2×1 · 달력 2×2 / 2쪽 목표 · 이력 · 빈도 · 점수 / 3쪽 오늘 목록 · 배경화면 = 밝은 단색(`lightwall.png`) · 불투명도 = 기본 · 시스템 낮.
- 밟은 함정: 캡처는 `adb emu screenrecord screenshot`(`exec-out screencap`은 앱 화면이 검게) · 앱 첫 그리기가 느려 탭이 무시됨 → 강제 종료 후 `am start -W` · **Glance Row/Column 자식 상한 10**(13주 격자가 앞 10주만 그려짐) · **낮/밤 tint 색에 알파가 있으면 밤에도 낮 색**(빈 칸 194 → 불투명으로 섞어 66) · 살아 있는 Glance 세션은 `update()`만으로 상태 변화 없는 컴포지션을 다시 안 그림(불투명도 → 설정 흐름 구독) · 빌드 중 소스를 고치면 `lintVitalAnalyzeRelease`가 «No fir element»로 깨짐 · 위젯 놓기 = `input draganddrop`(고르기 목록 좌표를 uiautomator로 찾음) · 한글은 `adb input text` 불가.

## 완료 조건 체크리스트(발주서 §3 번호)
- [~] 5) 위젯 설계 1쪽 = `docs/WIDGET-DESIGN-2026-12.md`(레퍼런스 6종 표 · PRD §4 대 구현 차이표 · 종별 방식 · 견적 대 실제 · «빈도는 성공만 센다» 선택 명시). **못 한 것**: 레퍼런스 앱을 에뮬레이터에 놓아 본 캡처 — Play 로그인 없는 에뮬레이터 · APK 외부 받기는 아침 판단. 우리 6종 캡처로 대신함.
- [x] 6) 불투명도 — 실측 · 캡처 10장(`widgets6-20261202/opacity/`) · 기기에서 안 먹던 것 고침(`9deddeb`) · draft #70(LC PASS-관찰).
- [x] 8) 6종 고르기 화면에 뜸(캡처 `00-picker`) · 연속 설정 = 체크형만(`01-config-streak-checkonly` · Read · Run만) · 목표 설정 = 수치형만(Water만) · 탭 = 상세(`openHabitIntent`) · 낮/밤 · 불투명도(공통 `backgroundModifier`) · 밤 = A 티타늄.
- [x] 9) 같은 습관(Run)으로: 앱 상세 «89점 EMA 점수»(`c9-detail-run-night`) = 체크 1×1 읽기 이름 «점수 89점» = 점수 위젯 «89점». 시험 `CheckScoreRingTest` · `score_lastDays_andLatestLikeDetail`.
- [x] 10) R8 구성(`assembleRelease -PversionCode=202` · 임시 키 = debug.keystore) 에뮬레이터 캡처 `widgets6-20261202/`: `r8-p1-day/night`(체크 · 연속 · 달력) · `r8-p2-day/night`(목표 · 이력 · 빈도 · 점수) · `r8-p3-today-day/night`(오늘 목록 · 머리 줄 경계선 = 10-a). 다시 그리기: 1×1 탭 → 위젯이 «점수 89점 · 완료» → «점수 74점 · 미완료»로 바뀔 때까지 **7.0초**, 되돌림 **4.6초**(uiautomator 폴링 간격 포함 상한 · `r8-p1-night-after-toggle`).
- [x] 11) verifyReleaseKeeps 전/후 · 시험 원문 · critic · 관찰 A · D
  - 전(main · #68): Manifest 구성요소 32 · 클래스 41 → 후(#71 `690b093`): **Manifest 구성요소 38 · 클래스 47**(+ TodayList · History · Streak · TargetGoal · Frequency · Score receiver 6) · Worker 5개 그대로(새 Worker 0).
  - D 원문(worktree `widgets-ref` · head `690b093` · `./gradlew.bat bundleRelease testDebugUnitTest` · 서명 없음 = keystore.properties 없음):
    ```
    > Task :app:testDebugUnitTest UP-TO-DATE
    > Task :app:verifyReleaseKeeps
    verifyReleaseKeeps: dex 1개에서 47개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 38 + application 2 + startup 4 + 손 목록 3) · Worker 5개 (Context, WorkerParameters) 생성자 확인 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]
    > Task :app:bundleRelease
    BUILD SUCCESSFUL in 5m 5s
    93 actionable tasks: 17 executed, 76 up-to-date
    ```
    `testDebugUnitTest UP-TO-DATE` = 같은 head에서 바로 앞에 돈 실행(`./gradlew.bat testDebugUnitTest` · BUILD SUCCESSFUL in 2m 2s)의 결과. 결과 XML 원문 줄:
    ```
    합계(app/build/test-results/testDebugUnitTest/*.xml): tests 167 skipped 0 fail 0
    <testsuite name="com.example.powerofhabit.widget.TodayListModelTest" tests="10" skipped="0" failures="0" errors="0"
    <testcase name="missingAtMostValue_hasSpokenText" classname="com.example.powerofhabit.widget.TodayListModelTest" time="0.001"/>
    <testcase name="skippedValueRow_hasNoValueText" classname="com.example.powerofhabit.widget.TodayListModelTest" time="0.0"/>
    ```
    (같은 명령 한 번에 시험까지 실행한 원문은 `3bf7b46`에서: `> Task :app:testDebugUnitTest` → `BUILD SUCCESSFUL in 7m 31s` · 164/0.)
  - A(`fd0aede`): `./gradlew.bat :app:verifyReleaseKeeps -PverifyReleaseKeeps.dropClasses=androidx.work.impl.workers.DiagnosticsWorker` → exit=1 «verifyReleaseKeeps: 고장 주입이 켜진 실행입니다 … 주입 실행은 통과로 끝나지 않습니다.»(판정만으로는 통과하는 주입).
  - critic(서브에이전트 · effort high — 독립 검토라 올림): **PASS-관찰 · 차단 0**. 관찰 8건(고치지 않음 · 견적): ① 점수 비트맵 ARGB 2장 ≈ 600KB → `ALPHA_8`로 1/4(20분 + R8 재확인) ② 고리 비트맵 160px 상한 없음(10분) ③ 체크 · 통계 위젯이 기록 바뀔 때마다 전체 통계 재계산(지금 규모 문제없음) ④ 이력 칸 · 빈도 점 읽기 이름 없음 → 요약 1개(20분) ⑤ 새 5종 `previewImage` 없음(30분) ⑥ 목표 «오늘» 줄 판정이 문자열 비교 → 빈도 타입으로(10분) ⑦ 주입 시험은 exit 대신 문구로 판정한다고 문서화 ⑧ 빈 칸 색이 100% 바탕에 섞여 낮은 불투명도에서 조각처럼 보일 수 있음(실기기 확인).
- [x] 12) 서명할 가지 = #71(#68 · #65 · #66 · #69 · #70 포함) · 버전 = 스쿼시 1회 **106 (1.0.106)** / 사슬 6회 **111 (1.0.111)** · 콘솔 최신 = 102(12-01 REPORT · 콘솔은 안 엶) · 출시 노트 초안 `docs/store-listing/UPLOAD-PREP-WIDGETS6-2026-12.md` §3(6종 + 오늘 목록 · 249자). #65 · #66 PR 본문의 낡은 수치 · seeds 서술 고침(12-a) · PR 본문 로컬 경로 제거.
- [x] 13) 이 문서 맨 위.
- [x] 14) 6종 모두 실림 · 커밋 경계마다 단위 시험 초록(아래 표) — 종을 빼야 하면 그 커밋 앞에서 자른다.

## 종별 커밋 표(`feature/widgets-reference` · PR #71)
| 종 | 커밋 | 단위 시험 | 고르기 화면 이름 | 크기 | 습관 유형 |
|---|---|---|---|---|---|
| ① 체크(점수 고리) | `1001660` | 159/0 | 습관 체크(기존) | 1×1 | 모두 |
| ② 이력(+ 공통 틀) | `4187747` | 162/0 | 습관 이력 | 2×2 | 모두 |
| ③ 연속 | `73704ff` | 163/0 | 습관 연속 | 2×1 | 체크형만 |
| (#68 merge) | `b67587d` | — | | | |
| (관찰 A) | `fd0aede` | — | | | |
| ④ 목표 | `3bf7b46` | 164/0 · bundleRelease 통과 | 습관 목표 | 2×2 | 수치형만 |
| (문서) | `318f195` | — | | | |
| 이력 10주 · 목표 줄 | `f59888e` | 164/0 | | | |
| ⑤ 빈도 | `b110a3f` | 165/0 | 습관 빈도 | 2×2 | 모두 |
| ⑥ 점수 | `d466132` | 166/0 | 습관 점수 | 2×2 | 모두 |
| 밤 빈 칸 · 비트맵 상한 | `690b093` | 167/0 · bundleRelease 통과 | | | |

## 아침 머지 순서(12-b)
- **권하는 길 A — #71 하나**: ① #71 base를 `main`으로 바꾼다(`gh pr edit 71 --base main`) ② #71 Ready → 스쿼시 머지 1회 → main 106커밋 ③ #65 · #66 · #68 · #69 · #70은 **머지하지 않고 닫는다**(본문에 «#71(스쿼시 SHA)에 포함되어 main에 들어감» 한 줄 · 가지 삭제는 그 뒤). main merge 필요 없음 — origin/main `f5f2ec4`가 #71의 조상(`git merge-base --is-ancestor` 확인).
- 길 B — 사슬을 하나씩(PR 단위 기록을 남기고 싶을 때): #68(base main) → #65(base main) → #66(base를 main으로) → #69(base를 main으로) → #70(base를 main으로) → #71(base를 main으로), 매번 스쿼시. 게이트가 쓰기 없는 merge-tree로 본 결과 = 스쿼시로 가면 쌓인 가지에서 add/add 충돌(#66 REPORT 1 · #69 7파일 · #70 6파일)이 나고 «가지 쪽 채택»으로 풀면 A와 같은 트리. 이 밤에 실제로 겪은 것: #70에 #69 merge 때 `HabitWidgets.kt` 1곳(같은 자리 두 변경 · 수동 합침) · #71에 #68 merge 충돌 0 — 게이트 예상과 다르지 않다. 6회 머지라 versionCode 111.

## 한 일 / 발견(요약)
- #69 게이트 관찰 11-a ~ 11-e → `1eaed07`(153/0 · LC 재게이트 PASS).
- #70: 창 ①의 불투명도가 기기에서 안 먹던 것 → 원인 · 고침 · 시험 2 · 캡처. «투명»에서 시스템 낮 + 어두운 배경화면 · 시스템 밤 + 밝은 배경화면은 글자가 약하다(`day-min-darkwall` · `night-min-lightwall`) — LC 결정으로 그대로. 대안 견적: 글자 뒤 반투명 띠 1 ~ 2시간 · 배경화면 밝기로 글자색 2 ~ 3시간 · 최소 단계 25로 10분.
- #71: 6종 · 기기에서 찾은 버그 2개(Glance 자식 상한 · 밤 tint 알파) 고침.
- 하지 않은 것: 레포 `CLAUDE.md`에 «홈 위젯 기준» 1줄(별 발주서 «다» 9) — 하네스 지침 파일이라 사용자 확인 뒤. 설계 1쪽 문서에 기준 3곳을 적어 두었다.
- effort: 세션 기본 그대로 · critic 서브에이전트만 high(독립 검토).
