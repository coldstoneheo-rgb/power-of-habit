# TASK-2026-1202 — #71 머지(106) · 서명 명령 · 비공개 업로드 REPORT

> 발주: LC `life-coordinator-78` 12-02 11:1x · origin:user(«둘 다 가»). 받는 창 = power-of-habit(이 창).

## 완료 조건 체크리스트
- [x] 1) 대조: #71 head `75e41be2ee9d…` · `git rev-list --count origin/main` = 105(main `f5f2ec4`).
- [x] 2) base main · draft 풀기 · `gh pr checks 71` = «no checks reported»(레포에 `.github/workflows` 없음 → 실패 0) · mergeStateStatus CLEAN · `gh pr merge 71 --squash --match-head-commit 75e41be…` 성공.
- [x] 3) 새 main `386aba24c5b7bfec4896048494c50a2558c8f101` · 트리 `cd2261f…` = 75e41be 트리(`git diff` 0줄) · rev-list 106 → versionCode 106 (1.0.106). `scripts/sign-release.sh --check-only --expect 386aba2` rc 0.
- [x] 4) 서명 명령 2줄 LC에 보냄(폴더 이동+pull 1줄 · `scripts/sign-release.sh --expect 386aba24c5b7…` 1줄 · 결과 AAB 경로 · 성공 마지막 줄).
- [x] 5) #65 · #66 · #68 · #69 · #70 닫음(코멘트 «내용은 #71 스쿼시 386aba2에 포함»). 포함 확인: 4개 head는 75e41be의 조상, #65 `daec72e`는 `git cherry 75e41be daec72e` 0줄(병합 커밋만 다름 · 그 부모 main도 조상). 원격 가지 6개 삭제(`gh api -X DELETE`) · worktree 6개 등록 해제 · 로컬 가지 6개 삭제(`-d` 1 · 나머지는 스쿼시라 `-D`). 원격 남은 가지 = 3(main · gh-pages · docs/widget-theme-types-design).
- [x] 6) #64 의견(LC에): `docs/WIDGET-DESIGN-2026-12.md` 같은 경로를 #71이 새 판(42+/86−)으로 덮었다 → 대체됨 · 닫기 권함. PR은 건드리지 않음. → 사용자 «가»(11:2x): #64 닫음(코멘트 «#71 스쿼시 386aba2의 docs/WIDGET-DESIGN-2026-12.md로 대체») · 원격 · 로컬 가지 `docs/widget-theme-types-design` 삭제 · worktree 등록 해제. 원격 남은 가지 = main · gh-pages · docs/optin-ledger-1202.
- [x] 7-b) #72 머지(`--match-head-commit 28574a8…`) → main `211c308` · 원격 가지 삭제(`gh api`) · 로컬 가지 삭제(`-D` · 스쿼시라 `-d` 거부) · 원격 남은 가지 2(main · gh-pages). 9번 뒤에 함(LC: 그 전 main 동결).
- [x] 7) OPTIN-LEDGER 12-02 줄 → PR #72.
- [x] 8) 사용자 서명(11:29 · AAB 3,331,268바이트 · sha256 `cc3146ad…257636`). 올리기 전 확인(워커):
  - AAB `base/manifest/AndroidManifest.xml`(protobuf 문자열): `versionCode` 106 · `versionName` 1.0.106 · `package` com.woodpeckerai.powerofhabit
  - `keytool -printcert -jarfile`: `SHA256: B5:C9:BE:92:8B:1E:4E:FA:BA:66:BE:29:34:24:0E:53:2C:91:F3:73:0E:7E:19:A8:C2:06:67:5E:96:4B:EC:66` = 102 업로드 때 지문(12-01 REPORT) · Play가 업로드를 받음(다른 키 · 다른 패키지면 거부)
  - 비공개 테스트 - Alpha(102와 같은 트랙) › 새 버전 만들기 › AAB 올리기 → «106 (1.0.106)» · API 24 이상 · 타깃 37 · 출시명 «106 (1.0.106)»(자동) · 출시 노트 = `UPLOAD-PREP-WIDGETS6-2026-12.md` §3 그대로(«1개의 언어로 출시 노트 제공됨»)
  - 검토: 경고 1개 «네이티브 코드 … 디버그 기호가 업로드되지 않았습니다»(102와 같은 권고) · 지원 기기 변화 0 · 신규 설치 2.71MB
  - 저장 › 게시 개요: 변경 1개 «비공개 테스트 - Alpha · 106 (1.0.106) 전체 출시 시작» · 관리형 게시 사용 중지됨 → «검토를 위해 변경사항 전송»
- [x] 9) 12-02 11:36 전송 · 11:37 확인: 게시 개요 «검토 중인 변경사항»(빠른 검사 최대 14분) · 트랙 «출시 버전 106 (1.0.106) 검토 중» · 102 «선택한 테스터에게 제공됩니다». 캡처는 레포 밖 사진 폴더 `release-106-20261202/`의 `01-publishing-overview-in-review.jpg` · `02-alpha-track-106-in-review.jpg`. 프로덕션 · 공개 트랙 · 테스터 · 가격 · 등록정보 손댐 0.

## 사용자 단계(워커가 Chrome에서 · 배포 위임 = LC origin:user «둘 다 가» · «서명 끝»)
| 누른 화면 | 화면에 보인 상태 글자 | 캡처 |
|---|---|---|
| 개발자 계정 선택 | «WoodpeckerAI» | — |
| 비공개 테스트 - Alpha › 새 버전 만들기 › AAB 올리기 | «App Bundle 1개 업로드됨» · «106 (1.0.106)» | — |
| 다음 › 검토 › 저장 › 개요로 이동 | 변경 1개 «106 (1.0.106) 전체 출시 시작» | — |
| 검토를 위해 변경사항 1개 제출 › 전송 | «검토 중인 변경사항» | 01 |
| 트랙 화면 | «출시 버전 106 (1.0.106) 검토 중» | 02 |

## 발견
- bundletool 1.18.3 jar(gradle 캐시)는 Main-Class가 없어 `java -jar`로 안 돈다 — versionCode는 AAB 매니페스트 protobuf의 문자열로 읽었다.
- 출시 노트 칸을 클릭하면 콘솔이 `<ko-KR>` 틀을 먼저 넣는다 — 전체 지운 뒤 붙여야 겹치지 않는다.
- effort: 세션 기본(올림 0).
- 레포에 CI가 없다 — «CI 전부 통과»는 0건 통과다. 검증 근거는 앞 창의 단위 시험 167/0 · bundleRelease 통과 + 트리 동일.
- worktree 4개(widgets-ref · opacity · charcoal · keeps-always)는 `Filename too long`으로 폴더 삭제가 안 돼 빌드 찌꺼기 폴더가 `.claude/worktrees/`에 남았다(git 등록은 해제됨 · gitignore).
