# 다음 빌드(위젯 · 차콜 + 골드 · 불투명도) 비공개 업로드 준비 1쪽 — 2026-12-02

> 서명은 사용자가 자기 Git Bash 창에서 한다. 업로드 · 출시 노트 · «검토를 위해 보내기»는 그 뒤(사용자 또는 CLAUDE.md «배포 위임» 절의 LC `origin:user` 메시지가 있을 때 워커).
> 순서 · 명령 1줄 · 서명 뒤 할 일은 `docs/handoffs/TASK-2026-1202-habit-dawn-widgets6-opacity-charcoal-REPORT.md` 맨 위.

## 1. 이 빌드에 드는 것
| PR / 가지 | 내용 |
|---|---|
| #68 `fix/verify-release-keeps-always` | 릴리스 결과물을 만들 때마다 `verifyReleaseKeeps`(R8 결과 dex 대조)가 돈다 |
| #65 `fix/widget-theme-daynight` | 위젯이 시스템 낮/밤을 따른다 |
| #66 `feature/widget-today-list` | «오늘 습관 목록» 4×2 위젯 |
| #69 `feature/theme-charcoal-gold` | 기본 테마 = 딥 다크 차콜 + 샴페인골드(A 티타늄) · 처음 설치 값 다크 |
| #70 `feature/widget-opacity` | 위젯 바탕 불투명도(설정 1곳 · 6단계) |
| `feature/widgets-reference` | 레퍼런스 위젯 종(체크 점수 고리 · 이력 · 연속 · …) — 실린 종은 REPORT «종별 커밋 표» |

## 2. 버전
- versionCode = 서명할 때의 `git rev-list --count origin/main`(빌드 스크립트 규칙). 지금 Play 최신 = **102 (1.0.102)**(12-01 업로드 · `TASK-2026-1201-habit-merge-and-sign-prep-REPORT.md` «업로드» 표 — 콘솔은 이 밤에 열지 않았다).
- 지금 origin/main = 105 커밋. 위 PR들을 main에 넣은 뒤면 106 이상 → 102보다 크다. versionName = `1.0.<versionCode>`.

## 3. 출시 노트 초안(테스터에게 보임 · 500자 제한 안)
```
<ko-KR>
새 테마와 홈 화면 위젯이 늘었습니다.
- 기본 화면이 깊은 차콜과 샴페인골드 색으로 바뀌었어요. 설정에서 밝은 화면으로 바꿀 수 있어요.
- 위젯이 휴대폰의 밝은/어두운 화면 설정을 따라갑니다.
- 설정 › 위젯 바탕 불투명도로 위젯 바탕을 투명하게 할 수 있어요.
- 새 위젯: 오늘 습관 목록, 습관 이력, 연속 기록 등. 체크 위젯에는 습관 점수 고리가 보여요.
- 위젯을 길게 눌러 다른 습관으로 바꿀 수 있어요.
</ko-KR>
```
- «새 위젯» 줄은 실제로 실린 종만 남긴다(REPORT «종별 커밋 표»와 맞춘다).
- «길게 눌러 다른 습관»: 위젯 정보에 `reconfigurable`이 있어 런처가 «위젯 설정»을 보여 준다(런처마다 이름이 다를 수 있음).

## 4. 함께 볼 것
- 처리방침 개정 #63은 이미 main에 있다(시행일 12-01). 이 빌드에서 처리방침 문장을 바꿀 일은 없다 — 새 데이터 수집 0(위젯 설정값은 기기 안 SharedPreferences).
- 14일 비공개 테스트 세기: 같은 트랙(비공개 테스트 - Alpha)에 새 버전을 올리면 테스터 목록 · 옵트인은 그대로(`UPLOAD-PREP-WIDGET-FIX-2026-12.md` §3).
