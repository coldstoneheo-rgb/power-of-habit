# TASK-2026-1201 — 위젯 수리 #59 · 업로드 준비 #60 머지 → 서명 빌드 직전까지 준비 · REPORT

- 창: power-of-habit-2f (Claude Code) · 발주: LC(life-coordinator-29) `origin:user` «습관 머지.»(12-01 12:0x)
- 이 문서는 **서명 빌드가 끝난 뒤** 머지한다 — 그 전에 머지하면 main SHA가 바뀌어 `--expect` 값이 틀어진다.

## 완료 조건 체크리스트
- [x] 1) #59 · #60 MERGED, SHA 보고, head 가지 원격·로컬 삭제
  - #59 head `cd91aa4` = 게이트 값 → main `dddf8ff82cf25ba09f1bbf269f6fad58a114bd1b`
  - #60 head `c7b3b4e` = 게이트 값 → main `666931d2692e726f108e8a0884f6acc0b21f9381`
  - 원격: `gh api -X DELETE …/git/refs/heads/fix/widget-loading` · `…/docs/upload-prep-1201` 각각 성공. 로컬 `git branch -d` 2개 삭제. `git ls-remote --heads origin` = 2(그 뒤 #61 가지 push로 3)
- [x] 2) 로컬 main = origin/main: `git rev-parse HEAD origin/main` 둘 다 `666931d…` · `git status -sb` = `## main...origin/main`(앞뒤 0)
- [x] 3) 처리방침 사실 확인 — signin.xml 밖 로그인 흔적 **0** → 후보 문장 «Google 로그인 정보(4항)는 이 백업에서 제외됩니다» 사용 가능
  - 앱이 쓰는 저장소: SharedPreferences `settings_prefs` 키 2개(`SettingsManager.kt:16·34·43`) · Room 3표에 계정 열 없음(`HabitEntity.kt:9-23` · `HabitRecordEntity.kt:21-25` · `BadgeEntity.kt:9-11`) · Glance DataStore `habit_id`(`HabitWidgets.kt:46`)
  - 계정 메일은 메모리 StateFlow만(`MainScreenViewModel.kt:178-191`), 매번 `GoogleSignIn.getLastSignedInAccount`로 읽음(`GoogleDriveBackupManager.kt:87-96`)
  - 로그인 상태를 저장하는 의존성은 play-services-auth의 `com.google.android.gms.signin`뿐 → `backup_rules.xml` · `data_extraction_rules.xml`(cloud-backup·device-transfer)에서 exclude
  - 한계: 실기기 로그인 뒤 `shared_prefs` 목록을 직접 본 것은 아님(코드·의존성 판독)
- [x] 4) 🏆 이름 draft PR #61(head `fa7890c`) — `clearAndSetSemantics { contentDescription = "업적 배지 보관함" }` + `TrophyButtonLabelTest`
  - 고치기 전 코드로 시험 → failures=1(ComposeTimeoutException) · 고친 뒤 `./gradlew.bat testDebugUnitTest` EXIT=0, tests=132 failures=0 errors=0 · `git diff --check` 통과(worktree `trophy-label`)
- [x] 5) «사용자 손 1쪽» LC 전송 — A(🏆 없음) `scripts/sign-release.sh --expect 666931d2692e726f108e8a0884f6acc0b21f9381` · versionCode 101 / B(🏆 같이) #61 머지 SHA로 다시 보냄 · versionCode 102
  - 사전 확인: main `666931d`에서 `scripts/sign-release.sh --self-test` EXIT=0 · `verifyReleaseKeeps: 2개 생성자 유지 확인` · 같은 키 일치 · 다른 키 불일치 · AAB 3,276,535바이트(임시 키 · 삭제됨)
- [x] 6) `tester-1201`(빈 폴더) · `old-main`(2,303항목): `.git/worktrees`에 등록 없음 · ReparsePoint 0 확인 뒤 `Remove-Item -LiteralPath '\\?\…' -Recurse -Force`로 삭제. 이번 창 `widget-fix`(긴 경로로 `git worktree remove` 실패한 폴더, 4,724항목 · ReparsePoint 0)도 같은 방법으로 삭제

## 추가(같은 날 · 사용자 «🏆 같이» · LC 게이트 PASS head `fa7890c`)
- [x] #61 → main `2466418161c100b39745167bdca93daabf5296bb` · 원격 가지 `gh api DELETE` · 로컬 가지 · worktree 폴더 삭제
- [x] 서명 명령 확정(위 5의 A줄은 폐기): `scripts/sign-release.sh --expect 2466418161c100b39745167bdca93daabf5296bb` · versionCode 102
  - 보내기 전 확인: 가지 main · HEAD=origin/main · 빌드 파일 미커밋 0 · `--check-only --expect 2466418…` → «[커밋] 확인 끝» EXIT=0

- [ ] 처리방침 개정 PR #63(head `7885c4e` · LC PASS-관찰): **머지 = 콘솔에서 versionCode 102 테스터 게시(검토 통과) 확인 직후** → `docs/privacy/DEPLOY.md` §5로 gh-pages 게시. 그날이 12-01이 아니면 시행일 고쳐 push → 재게이트. 89는 로그인 파일을 백업에서 빼지 않으므로 그 전 게시 금지.

## 멈춘 곳(발주서 «멈출 곳»)
- (a) 콘솔 쓰기 · AAB 업로드 · 검토 보내기 · 처리방침 게시 — 하지 않음(사용자 지시 전)
- (b) #61 머지 — 사용자 «🏆 같이» 답 + LC 게이트 대기
- (c) 릴리스 빌드 실패 — 해당 없음(self-test 통과)

## effort
- 이 레포에 `.claude/agents/`가 없다 → 역할별 서브에이전트 정의 `effort:` 0. **TASK 1건**: REF-2026-1015 §4대로 역할 정의(상태 수집 low · 구현 medium · critic/검수 high)를 이 레포에 만든다. 이번 빌드는 미루지 않았다.
- 이번 창 세션 effort는 기본(올린 곳 없음).

## 사용자 · LC에게 필요한 것
- 사용자: 🏆 같이 싣는지 답 → 서명 명령 1줄(위 5) 실행 · 비밀번호 입력
- LC: #61 게이트(사용자가 «🏆 같이»일 때) · 이 REPORT PR은 서명 뒤 머지
