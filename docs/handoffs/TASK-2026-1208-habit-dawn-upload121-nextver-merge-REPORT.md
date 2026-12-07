# TASK-2026-1208 — 판 121 비공개 테스트 올리기 → 다음 판 4건 머지 REPORT (초안)

> 발주: LC `TASK-2026-1208-habit-dawn-upload121-nextver-merge.md` · origin:user · 실행은 LC [GO] 뒤.
> 상태: 12-08 새벽 — 121 Alpha 저장(제출 전) · 다음 판 4건 머지 · #91 고침 · 복귀 1쪽. 이어받은 창(LC `life-coordinator-8f` 발주 B-6 ~ 8 · C-9 · 10 · 11)이 아래 체크리스트를 갱신한다.

## 체크리스트 (완료 조건)

A. 판 121 올리기
- [x] 1. 서명 파일 확인 — 아래 «서명 파일» 절(경로 · 크기 · sha256 · 판 121 · 서명 지문)
- [x] 2. 올리기 전 비공개 테스트 트랙 — «비공개 테스트 - Alpha» · «최신 출시 버전: 113 (1.0.113)» · «국가/지역 1개» · 테스터 = Google 그룹스 2개(testers 그룹 · match 그룹)
- [x] 2a. (LC 덧붙임 ⓐ) 올리기 직전 01:04:56 `sha256sum` = `04383e88…6ab1` 같음 → 올림
- [x] 2b. (LC 덧붙임 ⓑ) 저장 뒤 창 «게시 개요로 이동하시겠어요? 변경사항이 저장되었습니다. 검토를 위해 Google에 전송하려면 게시 개요로 이동하세요.» · 프로덕션 · 등록정보 단추 0
- [ ] 3. **저장됨 · 제출 전** — 121 Alpha 저장 끝(«121 (1.0.121)» · 경고 1 디버그 기호 · 오류 0 · 출시 노트 ko-KR 1). LC 답(01:2x): 제출은 사용자 아침 한 줄 뒤(사용자 01:1x «무인 중 하지 않는 것: 프로덕션 · 검토 요청 · …»). 아래 «이어받기» 절
- [x] 4. 저장 뒤 테스터 수 같음 — Google 그룹스 2개 그대로(testers 그룹 · match 그룹) · «국가/지역 1개» · 트랙 «최신 출시 버전: 121 (1.0.121)» · 121 줄 상태 «아직 검토를 위해 전송되지 않음.» · 113 «게시일: 12월 3일 오후 1:12». 목록 · 국가 · 그룹 변경 0(읽기만). 검토 제출 뒤 한 번 더 볼 것

B. 다음 판 머지(A-3 확인 뒤)
- [x] 5. #87 `9fc4472` → #86 `94c571a` → #88 `b887c3f` → #89 `2b137d1` 차례 머지 · 가지 정리 — LC 판정 «A 미룸 · B-5 먼저»(12-08 00:4x)로 A보다 먼저. 머지 `cd6d33b` · `0fd2b1c` · `90f1907` · `bfc43c4` = main
- [x] 6. 네 건이 든 main 전체 단위 시험 1회 — main `bfc43c4` **220 통과 · 실패 0 · 오류 0 · 건너뜀 0** · 4분 34초 · 캐시 복원 아님(XML 39개 시각 01:37 ~ 01:39)
- [x] 7. 에뮬레이터 화면 `<사진 폴더>/next-version-main-20261208/` **14장**(다크 1.0 · 1.3 각 3 · 라이트 1.0 · 1.3 각 4) — **잘림 2 · 겹침 0 · 옅은 글자 0** · 관찰 2(아래 «7 화면 표»). 고치지 않음(이 밤 범위 밖)
- [ ] 8. #91 프로덕션 신청 문서를 지금 상태에 맞게 고쳐 머지 — 고침 `6d1d62f` → `09be2e0` → `5f9859d` → `f217984`(main 합침 `d7a3152` 충돌 0) · critic PASS · LC PASS(f217984) · 머지는 이 PR 게이트 직후

C. 복귀 1쪽
- [x] 9. 사용자 복귀 1쪽 `docs/USER-RETURN-2026-1208.md`(이 PR · 15줄): 올라간 것(저장 · 제출 전) · 누를 단추 + 확인 3가지 · 다음 판 서명 한 줄 · 신청 날 남은 것

D. LC 보강
- [x] 10. REPORT + WORKLOG.md 맨 위 블록을 넣는 PR(이 PR)
- [x] 11. worktree 찌꺼기 4곳 표 — LC 메시지로만 보냄(공개 레포라 경로 표는 커밋 0). 요지: 정션 0 · `.git` 없음 · `git worktree list`에 없음 · 지우기 0(사용자 손)

## 이어받기 (12-08 01:2x · 다음 창 · 낮 창)

- 상태: 판 121 = 비공개 테스트 Alpha에 **저장됨 · 검토 제출 전**. 콘솔은 그대로 둠(다른 칸 변경 0 · 제출 0).
- 게시 개요 글자(12-08 01:1x): 절 제목 «변경사항이 아직 검토를 위해 제출되지 않음» · 든 것 1건 = «비공개 테스트 - Alpha» · «121 (1.0.121)» · 단추 «검토를 위해 변경사항 1개 제출»(자동 검사 뒤 활성). 트랙 121 줄 «아직 검토를 위해 전송되지 않음.»
- 사용자 한 줄(제출 허락)이 온 뒤 누를 단추: Play Console › 습관의 힘 › 게시 개요 › **«검토를 위해 변경사항 1개 제출»**.
- 누르기 전 확인 3가지(하나라도 다르면 누르지 않고 [ASK]):
  1. 든 변경이 «비공개 테스트 - Alpha · 121 (1.0.121)» 1건뿐(단추 글자가 «1개»).
  2. 진행 중 검토를 취소한다는 경고가 없음.
  3. 다른 트랙(프로덕션 · 공개 · 내부) 선택지 · 체크가 없음.
- 누른 뒤: 검토 상태 글자 · 테스터(Google 그룹스 2 · 국가/지역 1) 다시 읽어 이 REPORT A-3 · A-4에 옮김.
- 판 121 파일: 원본 `app/build/outputs/bundle/release/app-release.aab` + 사본 `app/build/outputs/bundle/release-121-signed/app-release-121.aab`(sha256 같음). 이미 Play에 올라가 있으므로 다시 올릴 일은 없음.
- 남은 번호: A-3(제출) · B-6 · B-7 · B-8(#91 `657c658` — «121 = Alpha에 저장 · 제출 전»으로 적기) · C-9. main = `bfc43c4` · 열린 PR = #91뿐(01:2x 시점 — 이어받은 창 기록 절이 그 뒤).

### WORKLOG 블록 초안 (main을 더럽히지 않으려고 여기 둠 — REPORT를 넣는 PR에 WORKLOG.md 맨 위로 함께)

```yaml
date: 2026-12-08
project: power-of-habit
agent: claude-code (LC TASK-2026-1208 새벽 무인 1라운드 · 본 창)
summary: 다음 판 4건(#87 · #86 · #88 · #89) main 머지 · 판 121을 비공개 테스트 Alpha에 저장(검토 제출은 사용자 아침 한 줄 대기)
status: on_track
progress: "머지 cd6d33b · 0fd2b1c · 90f1907 · bfc43c4(head = 발주 SHA · --match-head-commit) · 121 업로드 받아들여짐(업로드 키 일치 · 경고 1 디버그 기호 · 오류 0) · 테스터 Google 그룹스 2 · 국가 1 변경 0"
changes: ["#87", "#86", "#88", "#89"]
next: 사용자 한 줄 → 게시 개요 «검토를 위해 변경사항 1개 제출» · main 전체 단위 시험 · 에뮬 캡처 · #91 · 복귀 1쪽
blockers: 검토 제출 = 사용자 한 줄 대기(사용자 01:1x «무인 중 하지 않는 것: … 검토 요청»)
learning_need: 서명 AAB는 build/에 있어 main이 앞서가면 다음 bundleRelease가 덮는다 — 올리기 전 사본을 판 번호 이름으로 떼어 둔다
```

## 이어받은 창 기록 (12-08 01:2x ~ · LC `life-coordinator-8f`)

- 01:20 수신 · 발주서 · 이 REPORT 읽음. 계획(문서 먼저 → 6 → 7) LC 수용 · [HEAVY?]는 MLP 전체 시험 뒤로 «아직».
- 11: `dir /s /b /al` 0줄 × 4 · `.git` 없음 × 4 · 파일 2054 ~ 2070 · `git worktree list`에 넷 다 없음 → LC로 표 전송.
- 8: #91 가지에 `origin/main` 합침(`d7a3152` · 충돌 0) → 사실 고침 `6d1d62f`(3파일 +15 −12) · `git diff --check` 0 · 경로 grep 0 · PR 본문 갱신.
- 9 · 10: 새 가지 `docs/dawn-1208-report` — 복귀 1쪽 · 이 REPORT · WORKLOG 맨 위 블록.
- 8 게이트: critic PASS(관찰 4 반영 `09be2e0`) → LC 조건부 PASS(고칠 곳 5) → `5f9859d`(그룹 2개 · 잔디맵 설명 = 구현 정의 · 옛 줄 정리 · 사용자 확인 2줄 · 프로덕션 출시 조건 1줄).
- 6: 첫 실행(01:28 · 백그라운드)은 Claude Code가 «시스템 메모리 부족 · 세션 쉬는 중»으로 셸을 꺼 결과 0(실패 아님). LC 다시 «가» → 메인 체크아웃 포그라운드 `./gradlew.bat testDebugUnitTest --rerun --max-workers=1 --no-parallel -Dorg.gradle.jvmargs="-Xmx2g -Dfile.encoding=UTF-8"` 01:34:53 ~ 01:39:30 rc=0 · 220/0/0/0. 끝난 뒤 java 2개 남음(내리기 0).
- 서명 121 사본 `app/build/outputs/bundle/release-121-signed/app-release-121.aab`는 건드리지 않음(읽기 · 쓰기 0).
- 7: LC «가» 01:47 → 01:48 에뮬레이터 · 01:50 APK · 01:53 부팅 · 01:55 ~ 01:58 캡처 14장 · 01:59 끔.

## 7 화면 표 (main `bfc43c4` · 에뮬레이터 API 30 · 1080×2280 · debug 빌드 `adb install -r`)

| 장 | 화면 | 다음 판 변경이 보이는 곳 |
|---|---|---|
| 01 · 04 · 08 · 11 | 홈 다크/라이트 × 1.0/1.3 | #88 오늘(월 7) 숫자 밑 짧은 막대 |
| 02 · 05 · 09 · 12 | 상세 다크/라이트 × 1.0/1.3 | #86 점수 한 줄 · «점수» 이름표 · 💡 안내 없음 · 습관색 머리 위 어두운 글자 |
| 03 · 06 · 10 · 13 | 색 고르기 다크/라이트 × 1.0/1.3 | #87 30색 + 팔레트 밖 현재 색(#FF9800) 맨 앞 1칸(접근성 이름 «현재 색 #FF9800» + «색 #…» 30) |
| 07 · 14 | 설정 라이트 × 1.0/1.3 | #89 라이트 스위치 · 백업 단추 = 중립 진회(오렌지 0) |

| 구분 | 수 | 어디 · 무엇 |
|---|---|---|
| 잘림 | 2 | ① 습관 수정 화면 «색» 칸의 테두리 이름표 «색»이 위쪽이 잘려 글자 아래 반만 보임 — 4장 모두(03 · 06 · 10 · 13, 다크 · 라이트 · 1.0 · 1.3 같음 → 크기 무관 · 이번 4건 전부터 있던 것인지는 미확인). ② 설정 1.3(14): «연결된 Google 계정 없음 — 백업/복원 버튼을 누르면 로그인을 요…» 한 줄 말줄임 — 뜻이 끝까지 안 읽힘(1.0에서는 다 보임) |
| 겹침 | 0 | 상세 1.3(05 · 12) 점수 추이 가로 날짜 7개는 붙었지만 겹치지 않음 |
| 옅은 글자 | 0 | 글자 아닌 것만 옅음(홈 미완료 × · 고리 바탕 · 라이트 «현재 연속» 0일 점) — 디자인 그대로로 봄 |
| 관찰 | 2 | ① 색 고르기 31칸(현재 색 1 + 30)이 6열이라 마지막 줄에 1칸(#D8C08E)만 홀로 남음 — 현재 색이 팔레트 안이면 30칸 5줄. ② 라이트 설정의 «위젯 기본 불투명도» 슬라이더 오른쪽 트랙이 연보라 — 중립 회 밖 색 1곳(07 · 14) |

- 방법: 에뮬레이터 `lc_api30`(swiftshader · 스냅샷 없이 부팅) · `assembleDebug`(낮춘 데몬 설정) 뒤 `adb install -r`(시험 데이터 유지) · 테마는 앱 설정 «다크 모드 적용» · 글자 크기는 `settings put system font_scale`(끝나고 1.0으로 되돌림) · 캡처 `adb emu screenrecord screenshot`. 부팅 직후 «System UI isn't responding» 1회 → «Wait». 서명 121 사본 · `bundleRelease` 0.
- 끝난 뒤: 에뮬레이터 `adb emu kill` · 이 창 gradle 데몬 PID로 내림 · java 0.

## 서명 파일 (완료 조건 1)

- 경로: 레포 `app/build/outputs/bundle/release/app-release.aab` (메인 체크아웃 · 가지 main · HEAD `5fab819` = origin/main)
- 크기 3,528,534바이트 · 만든 때 2026-12-07 18:05:35 +0900 (사용자 «habit 빌드 완료» 18:0x와 맞음)
- sha256 `04383e88e16d09ada289ff462f8c5ba0541f0a7b726867821bec835691ac6ab1`
- 판: `git rev-list --count origin/main` = 121 · AAB `base/manifest/AndroidManifest.xml` 문자열 `1.0.121` · 패키지 `com.woodpeckerai.powerofhabit`
- 서명: `keytool -printcert -jarfile` SHA256 `B5:C9:BE:92:…:4B:EC:66` = 102 · 106 · 113 업로드 때와 같은 지문(12-01 · 12-02 · 12-03 REPORT)
- «[대조] 일치»: 사용자 터미널 출력이라 파일 기록 없음 — 근거는 사용자 «habit 빌드 완료»(LC 전달) + 위 지문 일치. Play가 받아들이면 업로드 키 일치가 최종 확인.

## 다음 판 PR (12-07 밤 `gh pr list` 확인)

| PR | head | 발주 SHA | 상태 |
|---|---|---|---|
| #87 | `9fc4472` | 같음 | draft · base main |
| #86 | `94c571a` | 같음 | draft · base main |
| #88 | `b887c3f` | 같음 | draft · base main |
| #89 | `2b137d1` | 같음 | draft · base main |
| #91 | `657c658` | 같음 | draft · base main (맨 뒤) |

## 사용자 단계

| # | 화면 · 누른 것 | 누가 | 화면 글자 | 캡처 |
|---|---|---|---|---|
| 1 | 콘솔 홈 → 개발자 계정 선택 | 워커(배포 위임) | «WoodpeckerAI» · 앱 대시보드 패키지 `com.woodpeckerai.powerofhabit` | 캡처 0(콘솔 화면 캡처가 30초 시간 초과 — 접근성 트리 글자로 기록) |
| 2 | 비공개 테스트 › Alpha › 테스터 탭(읽기만) | 워커 | 위 A-2 글자 | — |
| 3 | 새 버전 만들기 → AAB 업로드 → 출시 노트(ko-KR 3줄) → 다음 → 저장 | 워커(배포 위임) | «App Bundle 1개 업로드됨» · «121 (1.0.121)» · «경고 1개» · «1개의 언어로 출시 노트 제공됨» | — |
| 4 | 게시 개요(읽기만) | 워커 | «검토를 위해 변경사항 1개 제출»(제출 전 비활성) · 변경 = Alpha 121 1건 | — |

출시 노트(ko-KR, 입력 그대로):
```
• 잔디맵: 상세 화면과 위젯에서 기록한 날을 습관 색 진하기 6단계로 보여 줍니다(위젯은 6 · 12 · 18달).
• 위젯 꾸미기: «위젯 설정» 화면에서 위젯마다 바탕 색상 · 투명도 · 배경 켬/끔을 바꿀 수 있습니다.
• 습관색 테마: 습관 화면과 위젯이 그 습관의 색으로 칠해집니다.
```
- 입력 실수 1: 첫 입력은 «type»이 기본 자리글자 뒤에 붙어 «3행: </ko-KR> 태그가 필요합니다» 경고 → 필드 값을 통째로 바꿔 «1개의 언어»로 바로잡음. 저장된 값은 위 3줄뿐.

## 기록

- 12-07 밤: 수신 · 발주서 · USER-RETURN-2026-1206 · sign-release.sh 읽음 · 서명 파일 확인 · 계획 REPLY.
- 12-07 밤: LC REPLY — 계획 수용 · 조건 1 근거 수용 · 덧붙임 ⓐⓑ(2a · 2b로 넣음). [GO] 대기.
- 12-08 새벽(새 창): [GO] 받음. 다시 잼 — `stat` 3,528,534 B · 2026-12-07 18:05:35 · `sha256sum` `04383e88e16d09ad…6ab1`(같음) · `git rev-list --count origin/main` 121. `gh pr list` head #87 `9fc4472` · #86 `94c571a` · #88 `b887c3f` · #89 `2b137d1` · #91 `657c658`(모두 발주와 같음 · draft).
- 12-08 새벽: **[BLOCKED] A-2** — Claude in Chrome 미연결. `tabs_context_mcp` 2회 «Browser extension is not connected» · `list_connected_browsers` = `[]`. 다른 길은 `publishReleaseBundle`뿐 → 발주 «멈출 곳»대로 실행 0. B는 A-3 뒤라 머지 0. 콘솔 쓰기 · 머지 · gradle 0.
- 12-08 새벽: LC REPLY «A 미룸 · B-5 먼저»(판 121 파일은 5fab819에서 이미 만들어져 머지와 무관). #91은 A-3 뒤라 안 건드림.
- B-5: 넷 다 머지 전 `gh pr view` MERGEABLE · CLEAN · head = 발주 SHA. `git merge-tree` #87+#89(Color.kt · Tokens.kt · DESIGN_GUIDE 겹침) 충돌 0. 차례마다 `gh pr ready` → `gh pr merge N --squash --match-head-commit <전체 SHA>` → `gh pr view` MERGED → `gh pr list --base <가지>` 0 → `gh api -X DELETE …/git/refs/heads/<가지>`.
  - 실수 1: #87 첫 시도에 전체 SHA를 짐작해 넣음 → GitHub «Head branch was modified» 거절(머지 0) → 실제 전체 SHA로 다시. 결과 영향 없음.
  - #87 → `cd6d33b` · #86 → `0fd2b1c` · #88 → `90f1907` · #89 → `bfc43c4`. head 변화 0 → critic 재검 불필요.
- 정리: 메인 `git pull --ff-only` 5fab819 → bfc43c4(18파일 +306 −51) · `git diff --check 5fab819 bfc43c4` 통과. `git worktree remove` 4개는 git 등록은 지워졌으나 폴더 삭제가 «Filename too long»(build/ 깊은 경로) — gitignore 찌꺼기 폴더로 남김(앞 창들 폴더와 같은 처지). 로컬 가지 4개 `git branch -d` 지움. `git ls-remote --heads origin` = 3(main · gh-pages · docs/production-apply-prep).
- 주의: main 커밋 수가 이제 125. 메인 체크아웃에서 `bundleRelease`를 돌리면 서명된 121 파일이 덮인다 → 사본 `app/build/outputs/bundle/release-121-signed/app-release-121.aab`(sha256 같음 `04383e88…6ab1`)을 만들어 둠. 올릴 때는 이 사본 또는 원본(둘 다 같은 해시)을 쓴다.
