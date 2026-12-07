# WORKLOG — power-of-habit

> 오케스트레이터(Life Coordinator) `/project-scan`용 요약+신호 로그. **최신이 맨 위(append-only).**
> 작업 세션을 끝낼 때마다 맨 위에 아래 형식의 2-Layer 블록을 추가한다(블록 사이 `---` 구분).
> 규약 전문: https://github.com/coldstoneheo-rgb/life-coordinator/blob/main/docs/WORKLOG_PROTOCOL.md
> git이 이미 주는 diff·커밋 메시지는 재서술 금지(링크만). `progress`는 근거 필수.
> 이 repo는 이중 하네스로 구동 — Antigravity(`.agents/AGENTS.md`) + Claude Code(`CLAUDE.md`). 채택 강제 = AGENTS.md §5 Worklog Sync 배선(2026-07-24), CLAUDE.md §5(2026-09-04).

---

```yaml
date: 2026-12-08
project: power-of-habit
agent: claude-code (LC TASK-2026-1208 새벽 무인 · 본 창 + 이어받은 창)
summary: 다음 판 4건(#87 · #86 · #88 · #89) main 머지 · 판 121을 비공개 테스트 Alpha에 저장(검토 제출은 사용자 아침 한 줄 대기) · #91 신청 문서를 이 상태로 고침 · 복귀 1쪽
status: on_track
progress: "머지 cd6d33b · 0fd2b1c · 90f1907 · bfc43c4(head = 발주 SHA · --match-head-commit) · 121 업로드 받아들여짐(업로드 키 일치 · 경고 1 디버그 기호 · 오류 0) · 테스터 Google 그룹스 2 · 국가 1 변경 0 · main 단위 시험 220/0 · 에뮬 14장(잘림 2 · 겹침 0 · 옅은 글자 0) · #91 고침 f217984"
changes: ["#87", "#86", "#88", "#89", "#91(고침 · 이 PR과 함께 머지)", "이 PR(REPORT · 복귀 1쪽 · WORKLOG)"]
next: 사용자 한 줄 → 게시 개요 «검토를 위해 변경사항 1개 제출» · 다음 판 서명 · 잘림 2건(수정 화면 «색» 이름표 · 설정 1.3 말줄임) 고칠지 결정
blockers: 검토 제출 = 사용자 한 줄 대기(사용자 01:1x «무인 중 하지 않는 것: … 검토 요청»)
learning_need: 서명 AAB는 build/에 있어 main이 앞서가면 다음 bundleRelease가 덮는다 — 올리기 전 사본을 판 번호 이름으로 떼어 둔다
```
## 의미
테스터가 쓸 121은 콘솔에 올라가 제출 한 번만 남았고, 그다음 판의 코드는 이미 main에 모였다 — 사용자 손은 «제출 한 줄»과 «다음 판 서명 한 줄» 둘로 줄었다.
### 배운 것
- 서명 산출물은 build/ 한 자리를 덮어쓴다 — 판 번호 이름의 사본을 먼저 떼어 둔다.
- `git worktree remove`가 build/ 깊은 경로에서 «Filename too long»으로 폴더를 남긴다 — 등록만 지워지고 폴더는 사용자 손으로.

---

```yaml
date: 2026-12-04
project: power-of-habit
agent: claude-code (LC TASK-2026-1204 습관색 테마 · 창 마감)
summary: 습관 화면 · 위젯이 그 습관의 색을 테마로 쓰고, 샴페인골드는 앱 강조색에서 팔레트 37번째 색으로 내려갔다(다크 습관 밖 강조 = 중립 회 #D4D4D8) — PR #84 draft, 게이트 PASS 통보 대기
status: on_track
progress: "testDebugUnitTest 207/207(worktree · TokensInitOrderTest 4 포함 · 변이 확인) · 미서명 릴리스 크기 차 0 · 에뮬 캡처(상세 · 편집 · 위젯 4종 · onAccent 비교판) · critic PASS · LC 코드 차단 0 · #85 머지 d88f3b4"
changes: ["#84(draft)", "#85"]
next: LC PASS → #84 머지 · 사용자 답 ①~④ · 홈 목록 도넛 호 밤 보정
blockers: 사용자 답 대기(REPORT «사용자가 정할 것» ①~④ · CLAUDE.md:55)
learning_need: Kotlin 최상위 val과 object가 서로 읽으면 어느 클래스가 먼저 초기화되느냐에 따라 값이 null — 새 클래스로더 시험으로만 순서를 고정해 잡을 수 있다
```
## 의미
테스터가 습관 하나를 열면 화면 · 위젯 전체가 그 습관의 색으로 칠해져, 어느 습관을 보고 있는지 색만으로 안다. 금색이 «앱 색»이 아니라 고를 수 있는 한 색이 됐다.
### 배운 것
- 정적 초기화 고리는 시험 23개를 한꺼번에 깨뜨렸지만, 같은 JVM의 다른 시험이 순서를 가려 재현이 들쭉날쭉 — 부모 null 새 로더로 순서별 시험 4개.
- 공개 레포 경로 검사는 드라이브 문자 꼴과 Git Bash 꼴(/c/Users · /d/) 둘 다 센다.
- 위젯을 APK 재설치 직후 놓으면 런처가 옛 APK 경로를 쥐어 «Problem loading widget» — 런처 다시 시작으로 풀림(앱 결함 아님).

---

```yaml
date: 2026-12-03
project: power-of-habit
agent: claude-code (LC TASK-2026-1203 덧붙임 1 ~ 3 · 잔디맵 · 위젯 설정)
summary: «빈도»를 둥근 사각 잔디맵(습관색 진하기 6단계 · 상세 12달 · 위젯 6/12/18달)으로 바꾸고, 위젯마다 바탕 색상 · 투명도 · 배경 켬/끔을 고르는 «위젯 설정» 화면을 넣었다
status: on_track
progress: "#81 머지 ce351f6(189/0 · critic 델타 FAIL 1 → 고침 → PASS · LC PASS) · #82 머지 fd8652d(197/0 · LC PASS) · 에뮬 캡처 9장(heatmap-20261203 5 · widget-style-20261203 4)"
changes: ["#81", "#82", "이 PR(REPORT 체크리스트 14 · 15 · AGENT_STATUS · WORKLOG)"]
next: 사용자 캡처 확인 → LC가 다음 서명 · 업로드 발주 · 2027-01 실기기 18달 해 표시 확인
blockers: 메인 체크아웃 pull 막힘(.claude/settings.json 사용자 미커밋 변경 — 사용자 손)
learning_need: 쌓은 PR(base = 다른 PR 가지)은 아래 가지를 지우기 전에 위 PR base를 main으로 먼저 바꾼다 — 지우면 GitHub가 위 PR을 자동 CLOSED(#82가 닫혀 같은 SHA로 가지 복원 → reopen → base main으로 복구)
```
## 의미
테스터가 홈 화면에서 «언제 · 어느 요일에 잘했나»를 습관 색 진하기로 한눈에 보고, 위젯을 배경화면에 맞춰 하나씩 꾸밀 수 있게 됐다(다음 서명본부터).
### 배운 것
- 캡처가 결함을 찾는다: 12달 위젯 해 «202…» 잘림 · 첫 실행 «습관이 없습니다» 깜빡임 · 배경 끔 값 0 칸 사라짐 · 상태바 흰 아이콘 — 넷 다 시험은 통과하던 것.
- 쌓은 PR 순서: 머지 → `gh pr list --base <가지>` 0 확인(또는 위 PR base를 main으로) → 그다음 가지 삭제.

---

```yaml
date: 2026-12-03
project: power-of-habit
agent: claude-code (LC TASK-2026-1203 113 업로드 · 스토어 그림)
summary: 서명본 113을 비공개 Alpha에 올려 출시됐고, 새 대표 그림(금 고리 + 캘리 B)과 아이콘 512를 AI 라벨과 함께 등록정보 초안에 저장했다(검토 전송은 사용자 확인 대기)
status: on_track
progress: "제출 활동 6 · 12-03 12:50 Alpha 113 출시됨 · 110 출시됨(제출 5) · 대표 그림 검사 3종 0 · 옵트인 3일/12명 · effort PR #79 머지 e5e6f54"
changes: ["이 PR(REPORT · LISTING §6·7·11 · OPTIN 장부 · scripts/make-feature-graphic.py · make-feature-calli.py · scout.md 1줄)", "#79(effort 설정)"]
next: 스토어 등록정보 검토 전송(사용자 확인) · «빈도» 잔디맵 PR 시험 · 캡처
blockers: 없음(검토 전송은 [ASK] 대기)
learning_need: PIL에서 알파를 곱한 데이터를 'RGBA'로 크기 조절하면 가장자리 색이 커진다 — 'RGBa' 모드로 넘길 것
```
## 의미
테스터 12명이 새 아이콘과 앱 안 업데이트 띠를 처음 받는 판이 나갔고, 공개 전 스토어 얼굴(아이콘 · 대표 그림)이 앱과 같은 차콜 + 금으로 맞춰졌다.

---

```yaml
date: 2026-12-03
project: power-of-habit
agent: claude-code (LC TASK-2026-1203 아이콘 · 잔디맵 설계)
summary: 확정 아이콘(넓은 금띠) — 원본에서 고리 · 체크만 떼어 adaptive 전경 · 바탕 · 단색 · 옛 아이콘 · 스토어 512를 만들고, «습관 빈도» 잔디맵 설계 1쪽(구현 0)을 썼다
status: on_track
progress: "PR #78 · 단위 시험 184/0 · R8 임시 키 빌드 verifyReleaseKeeps 48 · 안전 원 밖 알파 합 0(5밀도) · 에뮬레이터 서랍 · 테마 아이콘 잘림 0 · critic PASS-관찰(막는 것 0)"
changes: ["#78(아이콘 리소스 · scripts/make-launcher-icon.py · docs/HEATMAP-WIDGET-DESIGN-2026-12.md · REPORT · AGENT_STATUS)"]
next: 머지 뒤 다음 서명 빌드에 아이콘 · 스토어 아이콘 512 교체(사용자) · 잔디맵 안 A/B 고르기 → 구현 PR
blockers: 없음(서명 · 업로드 · 콘솔은 사용자 복귀 뒤)
learning_need: 투명 캔버스에 PIL paste(mask=자기 자신)를 쓰면 알파가 a²로 어두워진다 — 마스크 없이 붙이거나 putalpha
```
## 의미
공개 전에 앱 얼굴이 확정 판으로 바뀌고, 테스터가 준 화면 아이디어가 고를 수 있는 설계로 남았다.

---

```yaml
date: 2026-12-02
project: power-of-habit
agent: claude-code (LC TASK-2026-1202 110 업로드)
summary: 처리방침 «새 버전 확인» 고지 게시(시행일 12-02) 뒤 110(인앱 업데이트)을 비공개 테스트 - Alpha에 올리고 설명 1줄 · 데이터 보안 «진단»과 함께 검토 전송
status: on_track
progress: "#76 → 93a5205 · gh-pages c0049eb(HTTP 200 · 3곳 화면 확인) · AAB vc 110 · 인증서 일치 · 콘솔 «검토를 위해 변경사항 3개를 전송했습니다» · 상태 «검토 중인 변경사항»"
changes: ["#76 → 93a5205(처리방침 · 설명 초안)", "REPORT TASK-2026-1202-habit-release-110"]
next: 검토 통과 확인 → 테스터 폰 110 설치 → 다음 판에서 띠 실기기 확인
blockers: 없음
learning_need: 정보 범위가 넓어지는 판은 처리방침 게시 → 업로드 순서(처리방침 9항)
```
## 의미
앱 안 업데이트 알림을 실은 첫 판이 테스터에게 가는 길에 올랐고, 처리방침 · 스토어 설명 · 데이터 보안이 같은 사실을 말한다.

---

```yaml
date: 2026-12-02
project: power-of-habit
agent: claude-code (LC TASK-2026-1202 인앱 업데이트)
summary: 앱을 열 때 새 판이 있으면 아래 띠로 알림 · 내려받기 진행 · 다시 시작(Play 인앱 업데이트 유연한 흐름) — draft PR
status: on_track
progress: "LC 게이트 3차 PASS(f34abd0) → #74 4dd1b2a · 단위 시험 182/0(45ca950 · 이후 대상 17/0) · 캡처 낮/밤 22장 · bundleRelease + verifyReleaseKeeps 통과 · AAB +17,004바이트 · 권한 추가 0"
changes: ["#74 → 4dd1b2a(인앱 업데이트)", "출시 준비 PR(데이터 보안 답안지 «진단» 줄 · 업로드 준비 1쪽)"]
next: 사용자 — 다음 테스터 빌드에 실을지 · 데이터 보안 양식 판단 → 실으면 그다음 판 업로드 뒤 실기기에서 띠 확인
blockers: 없음(실기기 확인은 이 코드가 든 판 다음 판부터 가능)
learning_need: 인앱 업데이트는 «이 코드가 든 판»이 깔린 뒤 «더 높은 판»이 올라가야 처음 보인다 — 필요하면 한 판이라도 일찍 싣는다
```
## 의미
테스터가 Play 자동 업데이트를 기다리지 않고 앱 안에서 새 판을 받게 되어, 14일 동안 고친 것이 더 빨리 시험된다.

---

```yaml
date: 2026-12-02
project: power-of-habit
agent: claude-code (LC TASK-2026-1202 #71 머지 · 서명 명령 · 비공개 업로드)
summary: 위젯 6종 · 차콜+골드 · 불투명도 묶음 #71을 main에 스쿼시 1회(versionCode 106) → 사용자 서명 → 비공개 테스트 - Alpha에 106 업로드 · 검토 보냄. 쌓인 PR 6개 닫기 · 가지 정리 · 장부 12-02
status: on_track
progress: "main 386aba2 트리 = 75e41be 트리(diff 0) · AAB versionCode 106 · 서명 지문 = 102와 같음 · 콘솔 «출시 버전 106 (1.0.106) 검토 중» 11:37"
changes: ["#71 → 386aba2", "#72 → 211c308", "#64 #65 #66 #68 #69 #70 닫음", "이 PR — REPORT · WORKLOG"]
next: 장부 12-03 «3일» 줄 · 테스터 폰 위젯 6종 확인(106 검토 통과 · 게시 = 사용자 12-02 12:0x 확인)
blockers: 없음(검토는 Google)
learning_need: 레포에 CI가 없으면 «checks 전부 통과»는 0건 통과다 — 머지 근거는 로컬 시험 · 트리 동일로 적는다
```
## 의미
테스터 12명에게 위젯 6종과 새 테마가 실린 판이 14일 카운터를 끊지 않고 같은 트랙으로 나갔다.

---

```yaml
date: 2026-12-01
project: power-of-habit
agent: claude-code (LC TASK-2026-1201 릴리스 유지 검사 dex 대조 · 위젯 실측 보강)
summary: verifyReleaseKeeps를 R8 seeds → 결과 dex(dexdump) 대조로 바꿔 머지(#67), 재실행 · bundleRelease에서도 반드시 돌게 하는 후속 PR · #66 7 ~ 9 코드 · 에뮬레이터 실측은 인계
status: on_track
progress: "#67 → f5f2ec4 · 규칙 뺀 빌드 2회 연속 실패(2회차 R8 FROM-CACHE) · bundleRelease에서 검사 41개 + Worker 5개 통과 · 단위 시험 132/0"
changes: ["#67 → f5f2ec4", "#65 daec72e(REPORT 닫기 · main merge)", "#66 02e4366(7 ~ 9 · main merge)", "이 PR — 검사 매번 실행 · 범위 보강 · REPORT · WORKLOG"]
next: 다음 창 — 짝 빌드 → 업데이트 덮어쓰기 · API 30 · 10번 실측(REPORT «인계») → #65 · #66 게이트
blockers: 없음(서명 · 업로드는 이 묶음 밖)
learning_need: Gradle finalizedBy는 앞 태스크가 일을 안 하면(UP-TO-DATE) 건너뛸 수 있다 — 배포 검사는 결과물을 만드는 태스크의 dependsOn으로 건다
```
## 의미
테스터 12명에게 나갈 서명 빌드가 «위젯이 깨지는 결과물»이면 이제 빌드 단계에서 멈춘다 — 재실행 · 캐시 · 번들 경로 모두.

---

```yaml
date: 2026-12-01
project: power-of-habit
agent: claude-code (LC TASK-2026-1201 머지·서명 준비 · 창 power-of-habit-2f)
summary: 위젯 수리 #59 · 업로드 준비 #60 머지 → 서명 빌드 직전까지 준비(처리방침 사실 확인 · 🏆 이름 draft #61 · 사용자 손 1쪽 · 남은 worktree 폴더 정리)
status: on_track
progress: "main 666931d = origin/main · sign-release.sh --self-test EXIT=0(verifyReleaseKeeps 통과) · #61 testDebugUnitTest 132/0 · 빨강 확인"
changes: ["#59 → dddf8ff", "#60 → 666931d", "#61 draft(fa7890c)", "이 PR — REPORT · WORKLOG"]
next: 사용자 🏆 답 → (같이면 #61 게이트·머지) → 사용자 서명 → 비공개 업로드 지시 대기
blockers: 사용자 손(🏆 답 · 서명 비밀번호 · 업로드 지시)
learning_need: 스쿼시 머지 SHA는 머지 전엔 알 수 없다 — 서명 --expect 값은 마지막 머지 뒤에 정하고, 문서 PR은 서명 뒤로 미룬다
```
## 의미
테스터 12명에게 나갈 위젯 수리 빌드가 사용자 명령 한 줄과 비밀번호만 남은 상태가 됐다.

---

```yaml
date: 2026-12-01
project: power-of-habit
agent: claude-code (LC TASK-2026-1201-habit-widget-stuck-loading · 창 power-of-habit-01)
summary: 홈 위젯 로딩 멈춤 — 릴리스 R8에서 WorkManager InputMerger · Glance ActionCallback 생성자가 지워진 것 + 위젯이 습관 선택을 세션당 한 번만 읽던 것을 고침 · 레퍼런스 위젯 조사표
status: on_track
progress: "R8 릴리스 APK 에뮬레이터 재현(logcat Could not create Input Merger) → 수정 뒤 (a)~(e) 통과 · 캡처 13장 · assembleRelease + verifyReleaseKeeps exit 0 · 음성 시험 FAILED 확인 · testDebugUnitTest 131/0"
changes: ["이 PR — proguard keep 2 · 위젯 2개 composition 안 읽기 · verifyReleaseKeeps · WidgetSessionReadTest · WIDGET-REFERENCE · DEVICE-QA · REPORT"]
next: 게이트 → 머지 → 새 서명 빌드 · 비공개 업로드(사용자) → 실기기 06 · 07
blockers: 없음(업로드는 사용자 손)
learning_need: 이름으로 만들어지는 클래스(WorkManager · Glance 콜백)는 R8 full mode에서 생성자가 지워질 수 있다 — 위젯은 반드시 릴리스 빌드로 확인한다
```
## 의미
비공개 테스터 12명이 보는 위젯이 새 빌드부터 바로 그려지고 눌리며, 같은 고장은 릴리스 빌드 단계에서 멈춰 다시 나가지 않는다.

---

```yaml
date: 2026-12-01
project: power-of-habit
agent: claude-code (LC TASK-2026-1201-habit-tester-count-and-schedule · 창 power-of-habit-01)
summary: 콘솔(읽기만) 실측 — 비공개 테스트 참여자 12명 도달(«현재 1일 동안 … 12명», T0 ≈ 11-30) → 권장 신청 12-15 · 통상 공개 12-29(여유 +3일)
status: on_track
progress: "12-01 02:26 대시보드 카드 «12명 이상의 테스터가 비공개 테스트 참여를 선택» ✔ · «현재 1일 동안 참여를 선택한 테스터 12명» · 신청 버튼 비활성"
changes: ["이 PR — OPTIN-LEDGER 3줄 · RELEASE-PLAN §3-4 실제 도달 표 · REPORT · AGENT_STATUS"]
next: 장부 하루 1줄(카운터) → 카운터 14일 + 버튼 활성 다음 날(≈ 12-15) 접근 신청 → 여유 테스터 3 ~ 6명(사용자 선택)
blockers: 없음(위험 — 딱 12명, 1명 이탈 시 재시작)
learning_need: 12명이 된 뒤 콘솔이 연속 일수 카운터를 직접 보여 준다 — 수기 연속 판정 대신 그 글자를 장부 정본으로
```
## 의미
01-01 공개의 마지막 도달일(12-03)보다 사흘 먼저 12명이 차, 새해 공개 일정에 처음으로 여유 3일이 생겼다.

---

```yaml
date: 2026-11-27
project: power-of-habit
agent: claude-code (LC TASK-2026-1127-habit-pre-recruit-check-and-prep · 창 power-of-habit-bf)
summary: 모집 전 참여 경로 실측 «올려도 됨» · 12명 도달일별 일정(마지막 도달일 12-03) · 옵트인 장부 · 접근 신청 문항 대조 · 서명 스크립트 · 백업 규칙 · DEVICE-QA 미리보기 3/15
status: on_track
progress: "콘솔(읽기만) 옵트인 웹 · 상세 주소 열림 · 트랙 활성 89 · 국가 1 · 그룹 2개 누구나 가입 · 게시 개요 남은 변경 0 · testDebugUnitTest 129/0 · sign-release --self-test exit 0"
changes: ["#53 f717fa2", "#54 서명 스크립트(게이트)", "#55 백업 규칙(게이트)", "이 PR — REPORT · DEVICE-QA · AGENT_STATUS"]
next: 11-27 저녁 모집 글(사용자) → 옵트인 장부 하루 1줄 → 12명 도달일 + 15일에 접근 신청
blockers: 없음(사용자 결정 — effort 설정 · 국가 범위 · 처리방침 §5 문장)
learning_need: 콘솔 «질문 미리보기»는 도움말 문서로 연결된다 — 실제 칸 · 글자 수는 신청 버튼이 열려야 보이므로 신청 날 다시 대조
```
## 의미
모집 글이 막힘 없이 열리는 경로로 나가고, 12명이 차는 날만 정해지면 신청 · 공개 날짜와 다음 빌드 절차가 바로 나온다.

---

```yaml
date: 2026-11-26
project: power-of-habit
agent: claude-code (LC [CLOSE] 11-26 · TASK-2026-1125-rd-habit-console-takeover 마감)
summary: 비공개 테스트 - Alpha 89 (1.0.89) 검토 제출 11:55 → 빠른 검사 문제 0 → 12:09 게시. 사용자가 품앗이 오픈채팅방 경유로 테스터 모집 시작
status: on_track
progress: "Alpha 화면 «선택한 테스터에게 제공됩니다 · 게시일: 11월 26일 오후 12:09» · 게시 개요 «앱 업데이트가 게시되었습니다»(12:11 화면 글자)"
changes: ["#51 167ac71", "이 마감 PR — TESTER-POST 부탁 문장 · CLOSED-TEST §2 실제 진행 · 위험 · AGENT_STATUS · REPORT 다음 창 인계"]
next: 12명 이상 옵트인(목표 12-03 · 늦어도 12-04) → 14일 연속 → 12-18 프로덕션 접근 신청
blockers: 없음(사용자 손 — 옵트인 모집 · 실기기 Drive 확인 · 키 사본)
learning_need: 요건은 «12명 14일 연속 옵트인»뿐이지만 연장 사유에 참여도가 있다 — 품앗이 테스터에게 사용 횟수를 부탁하지 말고 사용 기록은 본인 · 지인이 채운다
```
## 의미
예정(12-04 통과)보다 약 7일 일찍 비공개 테스트가 열려, 01-01 공개 일정에 처음으로 모집 여유가 생겼다.

---

```yaml
date: 2026-11-26
project: power-of-habit
agent: claude-code (LC TASK-2026-1125-rd-habit-console-takeover)
summary: 콘솔 등록 · Cloud 로그인 준비 · 서명 AAB 검증 → versionCode 89를 내부 테스트에 출시. 비공개 트랙은 검토용 계정(사용자 손)을 기다린다
status: at_risk
progress: "내부 테스트 «내부 테스터에게 제공됨 · 11월 26일 오전 9:50» · 앱 설정 8/11 · OAuth 동의 화면 «프로덕션 단계» · Android 클라이언트 2"
changes: ["docs/handoffs/TASK-2026-1125-habit-console-takeover-REPORT.md", "#50 951f17d 배포 위임 절"]
next: 검토용 계정 입력(사용자) → 로그인 세부정보 · 타겟층 · 데이터 보안 → 비공개 트랙 승급 → 검토 보내기
blockers: 검토용 Google 계정(사용자)
learning_need: 콘솔 섹션 사이에 순서 잠금이 있다(타겟층은 로그인 세부정보 뒤) — 답안지에 순서를 적어 둔다
```
## 의미
첫 서명 빌드가 Play에 올라가 Play 앱 서명 키로 다시 서명된 빌드를 받을 수 있고, Drive 로그인을 실기기에서 처음 확인할 수 있게 됐다.

---

```yaml
date: 2026-11-25
project: power-of-habit
agent: claude-code (LC TASK-2026-1125-habit-prep-before-user-answers)
summary: 사용자 답을 기다리는 동안 — 광고 ID «아니요» 확정, Google 로그인 정보가 앱 저장소에 남는 것을 바이트코드로 확인해 처리방침 4 · 5항 보강, 게시 명령 연습, 앱 안 주소 PR(#45 draft)
status: at_risk
progress: "testDebugUnitTest 126/0(--rerun, main aaecc13) · 릴리스 병합 매니페스트 AD_ID 0건 · 게시/콘솔/키 작업은 하지 않음"
changes: ["#45 8b902f2 앱 안 처리방침 주소", "#48 a4ce621", "gh-pages 58d7272", "#46 6e1fbc0", "#47 이름 결정 반영"]
next: 사용자 서명 빌드(9단계, main 8b902f2 · versionCode 89) → 콘솔 업로드
blockers: 키/콘솔/서명(사용자)
learning_need: 외부 라이브러리의 저장 동작은 «추정»으로 두지 말고 AAR 바이트코드로 확인할 수 있다 — 실기기 없이도 처리방침 서술의 근거가 된다
```
## 의미
콘솔 답안과 처리방침이 첫 업로드 전에 사실과 맞춰졌고, 답이 오면 8개 명령과 사용자 손 1곳으로 게시까지 간다.

---

```yaml
date: 2026-11-25
project: power-of-habit
agent: claude-code (LC HO-2026-1125-habit-newyear-launch · 마감)
summary: 비공개 테스트 전 필수 수리 머지(날짜 넘김 · 삭제 확인 · 처리방침 링크 · 알림 · 화면별 ViewModel · 한국어)와 한 바퀴 시험
status: at_risk
progress: "#42 — 92007d6에서 testDebugUnitTest 125/0, 미서명 R8 exit 0, 옛 코드로 되돌린 5곳 모두 시험 실패 확인. 실기기 · Drive 로그인 · R8 설치는 미확인"
changes: ["#41 c799f8f", "#42 5cf06cc", "#43 0bfa190"]
next: 처리방침 게시 승인 → 앱 안 주소 1줄 PR → 사용자 서명 빌드 → 11-27 비공개 «검토로 보내기»
blockers: 사용자 처리방침 게시 승인(비면 서명 번들이 막힘) · 앱 이름 결정 · 키/콘솔
learning_need: 화면마다 ViewModel을 따로 두지 않는 Navigation3 기본값은 «만들기에 옛 값이 남는» 문제를 조용히 만든다 — 되돌림 시험이 코드 판독을 사실로 바꿨다
synergy: 에뮬레이터 없이 실제 액티비티를 도는 Robolectric 한 바퀴 시험과 스크린샷 방식은 reading-diary에도 같은 꼴
monetization: 해당 없음(무료 출시)
idea: 새 시험은 머지 전에 옛 코드로 되돌려 실패하는지 1회 확인하는 것을 공통 절차로
```
## 의미
처음 쓰는 사람이 첫날 겪을 문제를 첫 빌드 전에 막았고, 남은 것은 사용자 답 2개와 손 작업이다.

---

```yaml
date: 2026-11-25
project: power-of-habit
agent: claude-code (LC HO-2026-1125-habit-newyear-launch)
summary: 새해 공개(늦어도 2027-01-01)로 출시 계획을 다시 세움 — 첫 올리기 13단계, Play/Drive 요건 사실표, 역산 일정, 등록 준비물 · 완성도 목록, 모집 글, 처리방침을 GitHub Pages 기준으로
status: at_risk
progress: "문서만(근거: Play 도움말 8개 중 7개 curl 200과 문장 대조, 이 PR이 건드린 문서에서 절대경로 0건). 앱 수리는 별도 PR(fix/newyear-prelaunch)이고 이 블록을 쓸 때 시험이 아직 돌고 있었다"
changes: ["chore/newyear-launch-docs PR"]
next: 사용자 키 · 콘솔 앱 · Cloud 프로젝트 → 처리방침 게시 승인 → 11-27 비공개 «검토로 보내기» → 12-04 옵트인 12명
blockers: 사용자 처리방침 게시 승인 · 앱 이름 결정 · 블록 A~G. 01-01은 보장선이 아님(검토 7일씩 · 모집 3일이면 01-04)
learning_need: 내부 문서의 날짜는 멈춘 23일 동안 아무도 고치지 않았다 — 날짜가 지난 계획은 상태줄에서 먼저 낡았다고 보여야 한다
synergy: reading-diary의 사실표 · 첫 올리기 순서 꼴을 재사용, 다른 점(Drive OAuth)만 새로 대조
monetization: 해당 없음(무료 출시)
idea: OAuth 지문 등록을 «검토로 보내기» 앞에 두는 순서를 안드로이드 앱 공통 절차로
```
## 의미
멈춰 있던 출시 계획을 오늘 기준 사실과 날짜로 바꾸고, 사용자가 키 만들기부터 한 단계씩 따라 할 순서를 냈다.

---

```yaml
date: 2026-11-02
project: power-of-habit
agent: claude-code (cloud 세션, LC HO origin:lc 클라우드 13건째 — #39 게이트 후속)
summary: #39 게이트 관찰 후속 4건 — INTERNET 권한 명시 선언(매니페스트 1줄), README 목표 위젯 문구를 코드 기준으로 정정, 9건째 REPORT 모델 줄 사유 보정, AGENT_STATUS last_commit 자기참조 해소·allowBackup 결정 항목 추가
status: at_risk
progress: "매니페스트 INTERNET 1줄 + 문서 보정 (근거: xmllint --noout OK·python xml 파서 권한 4개, git diff --stat origin/main -- app/src/main/java 빈 출력). 그래들 빌드 미실행(클라우드 VM maven 403)"
changes: ["cloud/habit-followup PR — fix(manifest): INTERNET 명시 + docs 보정"]
next: 사용자 allowBackup 결정 1줄(블록 A 전) → 블록 A(키스토어, 권장 11-06) → 직후 병합 매니페스트 실측(DATA-SAFETY §4-3)
blockers: 사용자 손 블록 A~G 전부. allowBackup 정책 미결정
learning_need: «의존성이 병합해 줄 것» 같은 미확정 가정은 확인 비용(로컬 빌드 1회)보다 명시 선언 1줄이 싸다 — 일반 권한은 중복 병합이 무해하므로 확인을 기다리지 않고 닫는다
synergy: 같은 패턴(네트워크 쓰는데 INTERNET 미선언)을 reading-diary·baby 매니페스트 점검 체크리스트 1행으로
monetization: 해당 없음(무료 출시)
idea: 출시 문서 묶음 템플릿에 «소스 매니페스트 권한 ↔ 코드 사용처» 대조표를 기본 칸으로
```
## 의미
#39가 «블록 A 뒤 확인»으로 남긴 INTERNET 위험을 확인 대기 없이 명시 선언으로 닫아, 블록 D 뒤 첫 Drive 백업이 권한 때문에 실패할 경로를 없앴다.
README의 오래된 목표 위젯 설명도 코드(단일 바 2개) 기준으로 맞췄다. allowBackup은 결정하지 않고 블록 A 전 사용자 1줄 항목으로 올렸다.

---

```yaml
date: 2026-11-02
project: power-of-habit
agent: claude-code (cloud 세션, LC HO origin:lc 클라우드 9건째 — 코드 0)
summary: 무료 프로덕션 출시(12-31 게시) 문서 묶음 — 출시 계획(DoD 9·블록 A~G·11-02 재역산), 등록정보 10항, 처리방침 html+Vercel 배포 문서, 데이터 보안·앱 콘텐츠·권한표, Drive OAuth 블록 D, 실기기 QA 15행, README 목적·F6
status: at_risk
progress: "문서 9개 신설·README 보강, app/ 변경 0 (근거: git diff --stat origin/main -- app/ 빈 출력). 10-03 계획 뒤 흔적 0 → 11-02 착수. 블록 A~G 전부 미착수(사용자 손), 최종 마감 경로 여유 0일"
changes: ["#39 docs(release): 무료 프로덕션 출시 문서 묶음 — RELEASE-PLAN·LISTING·DATA-SAFETY·처리방침·DRIVE-OAUTH·DEVICE-QA"]
next: 사용자 블록 A(키스토어, 권장 11-06) → 직후 병합 매니페스트 INTERNET 확인 → B(처리방침 배포·앱 만들기·선언, 11-09) → C(내부 업로드, 11-11) → D(OAuth, 11-16) → E(비공개 T0, 11-20) → F(신청, 12-05) → G(게시 12-21~24 목표)
blockers: 사용자 손 블록 A~G 전부. 비공개 12명×14일 요건 적용 여부는 콘솔 과제 표시 뒤 확정. 병합 매니페스트 INTERNET 미확인(없으면 Drive 백업 실패 — 코드 PR 1줄)
learning_need: 코드를 0줄 바꾸는 문서 세션도 «주장마다 파일:줄» 규율을 걸면 README의 오래된 기능 설명(목표 위젯 주/월/분/연 탭)과 매니페스트의 빠진 권한 후보(INTERNET) 같은 실제 결함이 드러난다. 클라우드 VM은 maven.google.com 403이라 AAR 매니페스트 실측이 불가 — 권한표는 «추정»으로 정직하게 표기
synergy: baby-naming-ai 출시 문서(처리방침 html·프로덕션 액세스 3부 답안·등록정보 원칙·AI 애셋 선언)를 틀로 재사용 — 두 번째 앱부터 출시 문서 묶음이 반나절 작업이 됨. L2C «두 번째 앱 출시는 틀 재사용으로» 원재료
monetization: 수익 0(무료 출시 결정 10-03). F6 재검토 = 게시+90일 설치≥300 ∧ 평점≥4.0 → 회의(«추가 없음» 상시)
idea: 출시 문서 묶음(계획·등록정보·데이터 보안·처리방침·QA 틀)을 LC 공용 템플릿으로 올려 reading-diary 출시에 그대로 쓰기
```
## 의미
10-03 LC 계획 뒤 한 달 가까이 아무 흔적이 없던 출시 트랙을 문서로 착수했다. 12-31 게시에서 거꾸로 세면 비공개 테스트는 늦어도
11-27에 시작해야 하고(원계획 10-31 대비 +27일), 그 경로는 여유가 0일이라 권장 일정(11-20 시작)으로 움직여야 한다. 데이터 보안은
Drive 백업 포함 기준으로 «수집 = 예(선택)·공유 = 아니요»로 보수 답했고, 그 과정에서 Drive HTTP 경로가 한 번도 실행된 적이 없어
INTERNET 권한 유무를 블록 A 직후 확인해야 한다는 것이 드러났다.

---

```yaml
date: 2026-09-06
project: power-of-habit
agent: claude-code (harness-loop-engine, 야간 자율 루프 — 사용자 사전 승인 1~6)
summary: 야간 루프 6항목 — 옛 앱 DB 파일 가져오기(#34), 뱃지 스트릭 빈도 인지형(#35), 수치 입력 필드 공용화(#36), Drive 연결 해제(#37), primary 토큰화(#38), 릴리스 번들 점검
status: on_track
progress: "PR #34~#38 5건 머지 (근거: 각 PR 자체 리뷰 반영 후 testDebugUnitTest 116/116, assembleDebug 성공; bundleRelease 미서명 R8 AAB 성공 — 첫 콜드 빌드는 Gradle TimeoutException으로 실패했고 증분 재실행에서 25초 성공, 코드 문제 아님). 실기기 재검증은 사용자가 Drive apk/로 복사한 빌드로"
changes: ["#34 feat(transfer): 옛 앱 DB 파일 가져오기 — SQLite(.db+-wal/-shm)를 JSON과 같은 병합 경로로", "#35 feat(badges): 스트릭 뱃지를 빈도 인지형으로 — 통계 엔진의 연속 MET 기간, 규칙은 BadgeRules로 분리", "#36 refactor(ui): 수치 입력 필드·파싱·목표 안내를 ValueInput/ValueInputField로 공용화", "#37 feat(backup): Drive 연결 해제 — Google signOut", "#38 refactor(theme): 브랜드 primary를 디자인 토큰으로"]
next: 실기기 재검증(옛 앱 DB 가져오기 실제 파일·-wal 경고, 뱃지 보관함 10종, 이하 습관, 색 필드, 앱 이름) → 사용자: adb run-as로 옛 DB 추출(debug 빌드면) → 사용자: OAuth 클라이언트 등록 후 Drive 로그인·연결 해제 확인 → 후보: GoogleDriveBackupManager Hilt 주입(테스트 더블), 라이트 테마 오렌지 글자 대비(2.1:1) 디자인 결정, 같은 날짜 중복 기록 정리
blockers: Drive 백업/복원·연결 해제는 OAuth 클라이언트 미등록(사용자 작업). 옛 앱이 release 빌드면 DB 추출 불가(루팅 없이)
learning_need: 소스 문자열에 NUL 제어문자를 그대로 넣으면 git이 파일을 바이너리로 취급해 diff·grep·커밋 메시지가 모두 깨진다 — 이스케이프(\u0000)로 쓰고 공용 헬퍼로 모아야 한다. Room suspend DAO 호출부에서 withContext(IO)를 겹치면 테스트 디스패처가 결과를 기다리지 못한다
synergy: "리뷰 10건 → 표로 반영 기록 → 머지" 루프가 5회 연속 안정 동작. L2C "야간 자율 루프 6 PR 회고" 콘텐츠 원재료(결정 기록 2건 포함)
monetization: 아직 0원. 출시 준비는 키스토어·Play Console·OAuth 클라이언트(사용자 몫) 대기
```
## 의미
사용자가 잠든 사이 사전 승인된 6항목만 순서대로 처리했다. 옛 앱 데이터 이전은 "덮어쓰기 복원" 대신 JSON과 같은 병합 경로로 구현해
현재 데이터를 지키고, 뱃지 스트릭은 통계 엔진의 숫자와 일치시키며 받을 수 없던 뱃지 5종을 보관함에서 걷어냈다. 각 PR은 자체 리뷰
(8~10건)를 전부 또는 기록과 함께 반영한 뒤 머지했고, 결정이 갈리는 두 지점(스트릭 단위·보관함 카탈로그)은 결정 기록으로 남겼다.

---

```yaml
date: 2026-09-06
project: power-of-habit
agent: claude-code (harness-loop-engine, 사용자 동석 세션)
summary: 이하 목표(AT_MOST) 수치 습관 부활 — DB v5 targetType, RecordOutcomes 방향 인지 판정(0=성공·초과=PARTIAL·미기록=미수행), 등록 화면 이상/이하 칩, 상세·입력 다이얼로그 표기, JSON 이전 필드
status: on_track
progress: "PR #33 머지 (근거: testDebugUnitTest 90/90, assembleDebug 성공, 자체 리뷰 10건 전부 반영). 실기기 재검증은 사용자가 Drive apk/로 복사한 빌드로 진행"
changes: ["#33 feat(habit): 이하 목표(AT_MOST) 유형 부활 — DB v5 targetType, 방향 인지 판정, 등록 화면 이상/이하 칩"]
next: 실기기 재검증(기존 설치 위 v4→v5 업데이트·이하 습관 등록·0 입력 성공·초과 PARTIAL 색·위젯) → #32 항목(앱 이름·아이콘·색 필드·Drive 로그인) 재검증 → 사용자 OAuth 클라이언트 등록 후 Drive 백업 확인 → 옛 앱 DB 가져오기 또는 BadgeManager 스트릭 빈도 인지형
blockers: Drive 백업/복원은 OAuth 클라이언트 미등록(사용자 작업). 옛 com.example 앱 데이터 이전 미구현
learning_need: "미기록=성공"이 편해 보여도 통계를 조용히 부풀린다 — 이하 목표는 0을 직접 적게 하고 UI가 그것을 안내하는 쪽이 데이터 신뢰성 면에서 맞다. 판정 함수 하나에 매개변수 하나를 더하면 렌더러·저장 경로 12곳이 한 번에 따라오는 구조가 이번에 값을 했다
synergy: "의미 충돌을 표로 정리하고 역할별 최강 반대를 적은 뒤 결정"하는 결정 기록 형식이 두 번째로 재사용됨 — L2C "제품 의미 설계를 에이전트 회의로" 콘텐츠 원재료
monetization: 아직 0원. 출시 준비는 키스토어·Play Console·OAuth 클라이언트(사용자 몫) 대기
```
## 의미
지난 세션이 "의미 설계 선행"을 조건으로 보류했던 이하 목표를, 사용자 결정 뒤 3인 역할 의견으로 규칙을 확정하고 구현했다.
핵심은 이상 목표의 "0=미수행"과 이하 목표의 "0=성공"을 한 함수 안에서 방향 매개변수로 가르고, 기록하지 않은 날은 어느 방향에서도
성공으로 치지 않는 것이다. DB는 v5로 올렸지만 기본값이 AT_LEAST라 기존 습관·통계는 한 줄도 달라지지 않는다.

---

```yaml
date: 2026-09-05
project: power-of-habit
agent: claude-code (harness-loop-engine, 사용자 동석 세션)
summary: 실기기 피드백 2차(스크린샷 4장+위젯 녹화) 반영 — 앱 이름 '습관의 힘'·벡터 아이콘·위젯 미리보기, 색 필드/랜덤 기본색, 링 게이지 0점, Drive 백업/복원에 Google 로그인 요청 배선(+복원 안전화), 이전 버튼 정렬
status: on_track
progress: "PR #32 머지 (근거: testDebugUnitTest 77/77, assembleDebug 성공, 자체 리뷰 10건 중 9건 반영·1건(PR 크기)은 기록). 실기기 재검증은 사용자가 Drive apk/로 복사한 빌드로 진행"
changes: ["#32 fix(ux): 실기기 피드백 2차 — 앱 이름·아이콘, 색 필드/랜덤 색, 링 게이지, Drive 로그인 요청, 이전 버튼 정렬"]
next: 실기기 재검증(위젯 선택기에 '습관의 힘' 1개만 뜨는지·색 필드·링 0점·버튼 정렬) → 사용자가 Cloud Console OAuth 클라이언트 등록(docs/RELEASE.md §0-4) 후 Drive 백업/복원 로그인 흐름 확인 → 결정 ②(AT_MOST 부활) 구현 PR
blockers: Drive 백업/복원은 OAuth 클라이언트 미등록 상태에서 코드 10으로 실패(사용자 작업). 옛 com.example 앱 데이터 이전은 여전히 미구현
learning_need: "위젯 선택기에 같은 앱이 두 개"는 코드 버그가 아니라 applicationId만 바꾼 두 설치본의 라벨·아이콘 충돌 — 영상 속 설정 화면의 습관 목록(새 앱에 없는 습관)이 결정적 단서였다. 복원은 '검증 후 교체' 순서가 아니면 깨진 다운로드가 빈 DB가 된다
synergy: 스크린샷 주석(빨간 박스+번호 메모) → 원인표 → PR 표 형식은 다른 앱 프로젝트 QA 회차에 그대로 재사용 가능. L2C "실기기 피드백을 PR로 닫는 루프" 원재료
monetization: 아직 0원. 출시 준비는 키스토어·Play Console·OAuth 클라이언트(사용자 몫) 대기
```
## 의미
사용자가 실기기에서 표시한 문제 6건 중 5건은 코드로 닫았고, "위젯 선택기에 앱 두 개"는 옛 앱과 이름·아이콘이 같아서라는 진단 뒤
런처 이름과 아이콘으로 구분되게 했다. 사용자가 "백업하려면 구글 인증이 필요하다고 안내하면 납득한다"고 결정해 로그인 화면을 따로 만들지
않고 버튼 시점에 인증을 요구하는 방식으로 배선했다. 자체 리뷰가 잡은 복원 중 DB 선삭제(깨진 파일 → 빈 DB), 수동·자동 백업 동시 실행,
회전 시 진행 상태 유실은 뮤텍스·검증 후 교체·ViewModel 이관으로 머지 전에 닫았다.

---

```yaml
date: 2026-09-05
project: power-of-habit
agent: claude-code (harness-loop-engine, 사용자 부재 자율 세션 ~4h)
summary: 실기기 관찰 3건 수정(위젯 갱신 신뢰성·삭제 습관 딥링크) + 전문가 3인 회의 결정 3건 구현 — 수치형 3상태(성공/기준미달/미수행), 수치형 위젯 탭 → 투명 입력 액티비티+성공 폭죽, 로컬 JSON 내보내기/가져오기
status: on_track
progress: "위젯·3상태·이전 기능 머지 완료 (근거: #28 ba2de36 · #29 f0c3206 · #30, testDebugUnitTest 73/73, 자체리뷰 3회 총 26건 반영). 실기기 검증은 사용자 귀가 후"
changes: ["#28 fix(widget): 위젯 갱신 신뢰성 + 수치형 3상태 표현 + 삭제 습관 딥링크 안내", "#29 feat(widget): 수치형 1x1 탭 → 투명 입력 액티비티 + 성공 폭죽, 입력 다이얼로그 공용화", "#30 feat(transfer): 로컬 JSON 내보내기/가져오기 — 기기 이전·백업용"]
next: 실기기 확인(위젯 설정 즉시 반영·1x1 탭 즉시 색 변화·수치형 입력 다이얼로그·삭제 후 위젯 탭·JSON 내보내기/가져오기) → 결정 기록의 사용자 결정 3건(기준미달 부분 점수·AT_MOST·옛 앱 debug 여부) → 옛 앱 DB 파일 가져오기
blockers: 옛 com.example 앱 데이터 이전은 아직 불가(DB 파일 가져오기 미구현) — 예전 앱 삭제 금지
learning_need: Glance updateAll()이 내부 리시버→위젯 매핑에 의존해 첫 배치 위젯을 놓치는 동작 — AppWidgetManager id 나열로 우회(재사용 가능한 패턴)
synergy: docs/decisions 의 3인 회의 기록 형식(찬성/최강 반대/합의/근거)은 다른 프로젝트 의사결정에 재사용 가능 — L2C "에이전트 회의로 제품 결정" 콘텐츠 원재료
monetization: 아직 0원. Play 내부 테스트 업로드는 키스토어·Console 준비(사용자) 대기
```
## 의미
사용자 부재 중 "결정이 필요한 것"과 "그냥 고칠 것"을 분리했다. 갱신 버그·삭제 오류는 바로 고쳤고, 3상태 모델·위젯 탭 방식·데이터 이전
수단은 아키텍트/디자이너/QA 역할 3인의 의견서를 받아 합의점과 근거를 `docs/decisions/2026-09-05-…md`에 남긴 뒤 구현했다.
공통 합의였던 "DB 스키마 변경 금지·옛 앱 건드리지 않기"를 지켰고, 파생 상태 함수 하나(RecordOutcomes)로 4개 렌더러와 2개 저장
경로를 통일했다. 자체 리뷰가 잡은 캘린더 빈 날 실패 표시 회귀·자정 경계 이중 기록·트랜잭션 누락 같은 결함은 머지 전에 닫았다.

---

```yaml
date: 2026-09-05
project: power-of-habit
agent: claude-code (harness-loop-engine)
summary: 출시 준비 — applicationId com.woodpeckerai.powerofhabit 확정, 릴리스 서명 설정, versionCode 자동 증가, R8 minify, Play 내부 테스트 업로드(GPP) 배선, RELEASE.md
status: on_track
progress: "Play 내부 테스트 업로드 직전 단계 (근거: #27, testDebugUnitTest 통과, bundleRelease R8 빌드 성공). 키스토어 생성·Play Console 앱 생성은 사용자 작업으로 남음"
changes: ["#27 chore(release): 출시 준비 — applicationId·서명·versionCode·R8·Play 업로드 배선"]
next: 사용자가 release.jks 생성 + Play Console 앱/내부 테스터 등록 → 첫 AAB 수동 업로드. 병행 후속: Google 로그인 흐름 부재로 백업/복원이 동작하지 않음(자체 리뷰 발견) → 로컬 ZIP 내보내기/가져오기 또는 로그인 UI
blockers: 키스토어 비밀번호·Play Console 설정은 사용자 직접 수행(docs/RELEASE.md §0). 기존 com.example 앱 데이터 이전 수단 없음 — 예전 앱 삭제 금지
synergy: 릴리스 파이프라인(서명·버전·R8·GPP)은 baby-naming 등 다른 앱에 그대로 이식 가능 — L2C "Play 내부 테스트 자동화" 콘텐츠 원재료
monetization: 아직 0원. 내부 테스트 → 프로덕션 → 결제 모델은 이후 결정
```
## 의미
"드라이브에 APK 던지기"에서 "Play 내부 테스트로 올리기"로 배포 경로를 바꾸는 전제 작업이다. applicationId는 되돌릴 수 없는
결정이라 브랜드(WoodpeckerAI) 역도메인으로 확정했고, 코드 패키지는 그대로 둬 diff를 최소화했다. versionCode를 커밋 수로 자동화해
업로드마다 손으로 올리는 실수를 없앴고, R8을 켜 출시 빌드에서만 터지는 문제를 지금부터 매 빌드에서 잡는다.
Drive 복사는 옵트인으로 낮췄다. 남은 것은 비밀(키스토어·서비스 계정)을 쥔 사용자 손에서만 끝나는 단계다.

---

```yaml
date: 2026-09-05
project: power-of-habit
agent: claude-code (harness-loop-engine)
summary: 홈 화면 위젯 2종(1x1 체크·2x2 캘린더 글랜스, Jetpack Glance) + DB 관찰 기반 위젯 자동 갱신 + 체크 토글 트랜잭션 단일화
status: on_track
progress: "PRD §1.1.4·§4-1 홈 위젯 구현 완료 (근거: #26, testDebugUnitTest 48/48, assembleDebug 성공, 자체리뷰 10건 반영). 실기기 배치·탭은 미검증"
changes: ["#26 feat(widget): 홈 화면 위젯 — 1x1 체크 + 2x2 캘린더 글랜스 (Glance)"]
next: 실기기에서 위젯 추가·탭·자정 갱신 확인 → 문제 없으면 출시 준비(패키지명·서명·minify) 또는 목표/연속/점수 2x2 위젯 확장
blockers: 에뮬레이터/실기기 미확인 — Glance 렌더링·런처 배치·재설정 흐름은 기기 테스트 필요
synergy: RecordSideEffects·toggleCompletion 트랜잭션·WidgetRefreshObserver는 향후 알림 "완료" 액션·임포트 등 어떤 쓰기 경로에도 재사용
monetization: 아직 0원(Play 배포·수익모델 미설계)
```
## 의미
PRD에서 유일하게 비어 있던 "홈 화면과의 유기적 연결"을 채웠다. 위젯을 붙이면서 기록 쓰기 경로가 화면·위젯 두 갈래가 되므로,
토글 규칙은 DAO 트랜잭션 한 곳으로, 뱃지·백업은 RecordSideEffects 한 곳으로, 위젯 갱신은 Room 무효화 Flow를 관찰하는
옵저버 한 곳으로 모았다. 자체 리뷰가 잡은 회전 시 딥링크 재발화·연타 중복 행·자정 이후 잘못된 날짜 기록·삭제된 습관의
죽은 위젯 같은 실사용 결함도 같이 막았다. 앞으로 어떤 경로로 기록이 바뀌어도 위젯이 따라온다.

---

```yaml
date: 2026-09-05
project: power-of-habit
agent: claude-code (harness-loop-engine)
summary: 빈도 인지형 통계 엔진(#24) + 레퍼런스 역설계 디자인 가이드·토큰 코드화·핵심 화면 적용(#25)
status: on_track
progress: "PRD 통계 정확성 결함 해소 + 디자인 시스템 v1 (근거: #24 머지 fce371d·testDebugUnitTest 44/44, #25 assembleDebug 성공·자체리뷰 2회 반영)"
changes: ["#24 feat(stats): 빈도 인지형 통계 엔진 — 주기별 스트릭·EMA·달성률", "#25 feat(design): 디자인 가이드(레퍼런스 역설계 + 토큰) + 토큰 코드화·핵심 화면 적용"]
next: 홈 화면 위젯(AppWidget/Glance, PRD §1.1.4·§4-1) — 통계 엔진·토큰을 재사용해 1x1 체크 칩·캘린더 글랜스 뷰
blockers: 실기기 스크린샷 미확인 — 다크/라이트 대비는 토큰 값(AA 계산)으로만 검증
synergy: docs/DESIGN_GUIDE.md는 다른 앱(baby-naming 등)에 이식 가능한 토큰 표 — L2C "디자인 시스템 역설계" 콘텐츠 원재료
monetization: 아직 0원(Play 배포·수익모델 미설계). 출시 준비(패키지명·서명·minify)는 후보 #5로 대기
```
## 의미
"예쁘지만 틀린 숫자"를 먼저 고쳤다. 주 n회·월 n회 습관이 매일 기준으로 채점되던 결함을 기간 단위 판정으로 바꾸고,
계산을 Composable 밖 순수 Kotlin으로 빼 테스트 가능하게 했다. 자체 리뷰에서 홈 도넛의 창(window) 불일치·오늘 실패 미반영·
창 위상 이동 같은 실사용 버그가 추가로 잡혔다. 디자인은 레퍼런스의 문법(무채 85-12-3·톤 계단·텍스트 셀)만 추출하고
곡률·배경·타입·층 구조를 새로 정해 토큰으로 코드화했다. 두 산출물 모두 홈 위젯 작업의 재료가 된다.

---

```yaml
date: 2026-09-04
project: power-of-habit
agent: claude-code (harness-loop-engine)
summary: Claude Code 하네스 이중화 + codebase-memory-mcp 인덱싱(power-of-habit, 660 nodes/2076 edges)
status: on_track
progress: "하네스 이중화 완료 — 두 에이전트가 동일 규약 공유 (근거: #23, 메인 체크아웃에서 testDebugUnitTest 11/11 통과, index_repository status=indexed)"
changes: ["#23 chore(harness): Claude Code 하네스 구성 + codebase-memory 인덱싱"]
next: 그래프 기반 탐색으로 다음 기능/이슈 선정(PRD 기준) → 하네스 루프 첫 실작업 PR
synergy: L2C devlog Stop 훅을 이 머신의 Claude Code 로컬 설정에 옵트인(커밋 대상 아님) — 두 에이전트 모두 콘텐츠 원재료를 자동 생성
monetization: 아직 0원(Play 배포·수익모델 미설계)
```
## 의미
Antigravity 전용이던 하네스를 Claude Code에서도 같은 규약으로 구동할 수 있게 했다. 코드 그래프 인덱스가 생기면서
이후 세션은 grep 대신 호출관계로 탐색 비용을 줄인다. 자체 리뷰에서 worktree의 local.properties 부재·detect_changes 사각지대를
찾아 CLAUDE.md에 우회법을 명시했다. 실기능 변경은 없고 다음 세션부터 루프 실작업에 들어간다.

---

```yaml
date: 2026-07-24
project: power-of-habit
agent: antigravity(round9) — 엔트리는 LC catch-up(세션 self-report 전, git 증거 기반)
summary: 비주얼 배치 라운드9(UI 개선·테마 수정) + Antigravity 하네스 L2C 캡처 통합 재작성
status: on_track
progress: "라운드9 완료 (근거: PR#21 머지 db364bd — CheckWidget·MainScreen·BadgesScreen UI 개선·테마 수정 + .agents L2C 캡처 통합 재작성 3파일)"
changes: ["#21 visual batch round 9 improvements and theme fixes"]
next: 다음 세션부터 Stage B [Worklog Sync]로 self-report (AGENTS.md §5 배선 완료)
synergy: L2C 캡처 하네스 통합 완성 — Antigravity 세션이 devlog 원재료를 직접 생성(l2c_capture skill)해 L2C 콘텐츠 파이프에 공급
monetization: 아직 0원(Play 배포·수익모델 미설계)
---
## 의미
LC 오케스트레이터 catch-up 엔트리다. 라운드9 세션이 self-report 전(AGENTS.md에 Worklog 미배선)이라 git 증거로 대신 기록했다.
이번에 AGENTS.md §5에 Worklog Sync를 배선했으므로 다음 세션부터 Antigravity가 직접 append한다. 라운드9는 UI 폴리시 지속 +
Antigravity의 L2C 캡처 하네스 통합을 함께 담았다.

---

```yaml
date: 2026-07-24
project: power-of-habit
agent: claude-code (LC 오케스트레이터 부트스트랩)
summary: WORKLOG 추적 시작 — A1 보고갭 해소로 오케스트레이터가 시드 생성(git 증거 기반, 실작업 세션 아님)
status: on_track
progress: "실기기 피드백 반영 UI 폴리시 단계 (근거: PR#16~19 백업/복원 시스템 + 비주얼 배치 라운드1~8 머지, 최신 커밋 7f27993 HabitDetailScreen 컴파일에러 수정, 현재 CheckWidget·MainScreen·BadgesScreen 미커밋 WIP 존재)"
changes: ["#19 비주얼 배치 라운드5~8", "#18 2차 실기기 피드백(팝업 모달·수치목표 필드)", "#16 백업/복원 자동화", "7f27993 컴파일에러 수정"]
next: 미커밋 UI 변경(CheckWidget·MainScreen·BadgesScreen) 마무리·커밋 → 다음 작업 세션이 이 블록 위에 실 엔트리 append
synergy: L2C 콘텐츠 승수 후보 — 습관앱 개발과정(실기기 피드백 루프·비주얼 배치·백업복원) 자체가 블로그 소재. Wiki Assets Legacy 곳간의 "습관수익어플" 아이디어 원형
monetization: 아직 0원(Play 배포·수익모델 미설계). baby-naming의 Play Billing 자산이 발효 후 참고 가능
```
## 의미
오케스트레이터 부트스트랩 시드다. A1 점검(2026-07-24)에서 power-of-habit이 활발히 개발되는데(최근 커밋 07-22)
LC 대면 보고 산출물이 없어 `/project-scan`이 cold git 폴백에 의존함이 드러나 시드를 심었다. 실제 작업 흔적은
git(PR#16~19)과 미커밋 WIP에 있으며, 여기서 재서술하지 않는다. 앞으로 이 파일 맨 위에 세션 종료 시 실 엔트리를
append하면 스캔이 델타로 빠르게 읽고, 신호 필드(synergy·monetization 등)가 브리핑 인사이트에 직결된다.
