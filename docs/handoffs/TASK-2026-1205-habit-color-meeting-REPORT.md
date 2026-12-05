# TASK-2026-1205 습관의 힘 — 회의 «빼서 나아지는 3건 + 습관색 면 위 글자 색» · 다음 판 PR 준비 · 서명 빌드 준비 — REPORT

> 이 창 = 회의 PM. 회의 문서: `docs/MEETING-2026-1205-habit-color-4items-pm-facts.md`(사실표 → 종합 회전 → 재반박). 사용자용 1쪽: `docs/USER-RETURN-2026-1206.md`.
> 범위: 문서 · draft PR 쓰기만. gradle · 에뮬레이터 · node · 브라우저 0(K-FACE 끝 전) · 코드 PR 머지 0 · 서명 · 업로드 · 콘솔 0.

## 재개 지점

- 서명 대상 = **이 문서를 담은 PR이 머지된 직후의 main**(코드는 `cd77b91`과 같음 — 이 PR은 문서만). 그 SHA는 머지 직후 PR 마지막 댓글 + LC 메시지로 알린다. 그 뒤 서명까지 main 머지 0.
- 다음 판 draft PR 4개(모두 머지 0 · 로컬 실행 0회): #86 안내 줄이기 · #87 30색 + 맨 앞 1칸 · #88 오늘 날짜 막대 · #89 라이트 중립(사용자 «중립» 답 전 고정).
- K-FACE 끝 알림(LC `[GO]`) 뒤 → 아래 «K-FACE 뒤 순서표».

## 체크리스트(발주서 완료 조건)

- [x] 1 회의 문서 PR(문서만) → critic → `[GATE?]`
- [x] 2 «돌아와서 누를 것» 1쪽(같은 PR)
- [x] 3 다음 판 PR 4개 draft(#86 · #87 · #88 · #89 · 시험 포함 · 실행 0)
- [x] 4 K-FACE 뒤 순서표(아래)
- [ ] 5 `[GO]` 대기 → 순서표 실행

## 다음 판 PR

| PR | 가지 | 무엇 | 시험(새로) | 사용자 한마디로 바뀌는 것 |
|---|---|---|---|---|
| #86 | `feature/detail-hint-trim` | 점수 설명 상자 → «최근 기록일수록 크게 반영» 한 줄(도넛 줄 바로 밑 전체 폭) · «EMA 점수» → «점수» · 달력 안내 «날짜를 눌러 기록 고치기» | `DetailHintsTest` 2 | «안내 그대로» → 닫음 |
| #87 | `feature/palette-30` | 커밋 1 = 팔레트 밖 저장 색 맨 앞 1칸(지금 결함 수리) · 커밋 2 = 37 → 30색 · 스토어 그림 시드 식 | `ColorPickerEntriesTest` 3 · `PaletteThirtyTest` 4 | «37색 둔다» → 커밋 2만 되돌림 |
| #88 | `fix/today-date-bar` | 목록 머리 오늘 = 색 대신 숫자 밑 14 × 3dp 막대 · 4칸 같은 잉크 · «오늘 N일» 읽기 | `TodayMarkerTest` 2 | — |
| #89 | `feature/light-neutral-accent` | 라이트 습관 밖 강조 오렌지 → `#545458` | `DefaultHabitColorTest` 고침 | «오렌지 둔다» → 닫음 |

- 겹치는 파일: #87 · #89가 `Color.kt` · `docs/DESIGN_GUIDE.md`를 서로 다른 줄에서 고친다 — 뒤에 머지하는 쪽이 main을 merge해 풀 것(작은 충돌 예상).
- 자리 변경 1(LC 판정과 다름 · LC 수용 통보함): 점수 한 줄은 도넛 칸 폭 68dp에 한 줄로 안 들어갈 수 있어 도넛 줄 바로 밑 전체 폭에 둠.

## K-FACE 뒤 순서표(한 창씩 · RAM 16GB)

먼저 `ListAgents`로 다른 창의 gradle · 에뮬레이터가 없는지 본다. `gradlew --stop` 금지(공유 데몬 — 자기 데몬만 PID로). ⚠ = 메모리 무거움.

| 순서 | 어디서 | 명령 · 할 일 | 통과 기준 | 시간(어림) |
|---|---|---|---|---|
| 0 | 각 worktree | `cp ../../../local.properties .` | 파일 있음 | 1분 |
| 1 ⚠ | #86 worktree | `./gradlew.bat testDebugUnitTest` | 실패 0 · +2 | 6분 |
| 2 ⚠ | #87 worktree | 같음 | 실패 0 · +7 | 6분 |
| 3 ⚠ | #88 worktree | 같음 | 실패 0 · +2 | 6분 |
| 4 ⚠ | #89 worktree | 같음 | 실패 0 | 6분 |
| 5 ⚠ | 묶음 가지(로컬만 · push 0) | main + #86 · #87 · #88 · #89 merge → `installDebug` · 에뮬레이터(API 30 · swiftshader) | 설치 성공 · 충돌 풀림 | 10분 |
| 6 | 에뮬레이터 | 캡처: ① 상세 위(밤) 1 · ② 색 대화 상자 1(새 습관 · 6 × 5) + 팔레트 밖 색 습관 1 · ③ 홈 머리 다크 1 · 라이트 1 · ④ 라이트 설정 2(스위치 켬/끔 · 백업 단추) | 레포 밖 캡처 폴더 `habit-meeting-20261205/` · 7장 | 10분 |
| 7 | 에뮬레이터 끔 | 홈 화면으로 돌린 뒤 `emu kill` · adb 서버 끔 · 자기 gradle 데몬 PID로 끔 | java · emulator 0 | 2분 |
| 8 ⚠ | 메인 체크아웃 main | `./gradlew.bat testDebugUnitTest --tests com.example.powerofhabit.StoreShotsTest` → `app/build/outputs/store-shots/` 4장 | 4장 생성 | 6분 |
| 9 | — | 8의 4장을 12-03에 콘솔에 올린 스토어 그림과 나란히 1장(파이썬 PIL) · 다른 점 표로 | 비교판 1장 | 5분 |
| 10 | — | critic(각 PR) → LC `[GATE?]` · **머지 0 · 콘솔에 올리기 0**(사용자 확인 뒤) | critic PASS | — |

- 8은 #87 머지 전 main 기준(지금 앱 = 이번 서명 빌드의 스토어 그림). #87 · #86 · #88을 실은 다음 판 그림은 그 PR들이 머지된 뒤 다시.

## 사용자 단계

| # | 단계 | 누가 | 근거 |
|---|---|---|---|
| 1 | `git pull --ff-only origin main` → `scripts/sign-release.sh --expect <머지 직후 SHA>` | 사용자 | `docs/USER-RETURN-2026-1206.md` ① |
| 2 | 비공개 테스트 업로드 · 출시 노트(같은 문서 ④) | 워커(배포 위임 · LC `origin:user` 발주) | — |
| 3 | 라이트 강조 «중립 / 오렌지 둔다» · 싫은 것 한마디 | 사용자 | 같은 문서 ② ③ |
