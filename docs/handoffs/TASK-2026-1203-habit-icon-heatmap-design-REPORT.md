# TASK-2026-1203 — 확정 아이콘(넓은 금띠) · «습관 빈도» 잔디맵 설계 · 인계 잇기 REPORT

> 발주: LC origin:user(12-03 새벽 무인 루프) · `[START]` 07:0x. 워커 창 1개.
> **이 라운드에 서명 빌드 · 업로드 · 콘솔 쓰기 · 스토어 그림 교체 · 테스터 발신 = 0.**
> 사용자 원문: «나도 넓은 금띠가 낫다고 생각해.» · «아이콘만 금색, 앱은 그대로».

## 완료 조건 체크리스트(발주서 번호)
- [x] 1) 아이콘 PR(리소스만 · 코드 변경 0 · 생성 스크립트 1)
- [x] 2) 에뮬레이터 캡처(스플래시만 없음) + 옛 아이콘 그림 쓰는 곳 목록
- [x] 3) 잔디맵 설계 1쪽(구현 0)
- [x] 4) 지난 창 인계 잇기 — 표(아래 §4)
- [x] 5) AGENT_STATUS · WORKLOG · 이 REPORT
- [~] 6) PR #78 critic(서브에이전트 · effort high — 독립 검토라 올림) **PASS-관찰 · 막는 것 0** → 관찰 b · c · d(설계 줄 번호 · 2×2 = 9주) · e(스크립트 인자 검사 · 측정값 주석) 반영 · a(mdpi 알파 1/255 픽셀 1개 · 33.23dp)는 그대로 → LC 게이트 대기

## 1) 아이콘
- 생성: `scripts/make-launcher-icon.py <원본.png> app/src/main/res <출력 폴더>` (원본 그림은 레포 밖 · 인자로만 받음 · 스크립트에 로컬 경로 0).
- 떼는 법: 원본 바탕색(#26211D, 귀퉁이 안쪽 측정)에서 합성을 되돌려 알파를 구하고(`a = max_c (C−B)/(255−B)`), 고리 중심(512, 512) 반지름 366 ~ 374px에서 0으로 흐리게 자른다.
  - 버린 것과 범위: 번쩍임 빛살(반지름 ≈ 400 ~ 450px) · 흰 귀퉁이 · 둥근 네모 바깥 · 생성 도구 표식(965, 970 · 반지름 ≈ 642px). **그림 본체 위를 덮어 지운 픽셀 0** — 지우기가 아니라 반지름 자르기다. 고리 위 작은 빛 번짐(반지름 ≈ 353px)은 고리의 일부로 남겼다.
  - 원본 대비 재합성 오차(스토어판을 같은 배율로 맞춰 비교): 평균 3.96/255.
- adaptive: 바탕 = `@color/ic_launcher_background`(#FF26211D) · 전경 = `@mipmap/ic_launcher_foreground`(투명 바탕 webp · 고리 지름 108dp의 58% = 62.6dp) · 단색 = `@mipmap/ic_launcher_monochrome`(흰 실루엣).
- 안전 원 수치(5개 밀도 전부): 전경 알파>0 최대 반지름 32.5 ~ 33.2dp · 단색 31.4 ~ 31.8dp · 반지름 33.5dp(지름 67dp) 밖 알파 합 0 · 모서리 알파 0.
- API 24 ~ 25 옛 아이콘(`ic_launcher` 둥근 네모 · `ic_launcher_round` 원): adaptive의 보이는 72dp를 44dp 모양 안에.
- 스토어 512(레포 밖): 사용자 사진 폴더 `power-of-habit/icon-20261203/applied/icon-512.png`(고리 70% · 불투명 RGB) · 확인판 `check-sizes.png`(원 · 둥근 네모 192/96/64/48 · 단색 · 스토어).
- 지운 파일: `drawable/ic_launcher_background.xml`(오렌지 그라데이션) · `drawable/ic_launcher_foreground.xml`(흰 링 게이지) — 참조처는 adaptive XML 둘뿐이었다(`grep`).
- 앱 안 색: 바꾸지 않음(테마 · 위젯 파일 변경 0).

### 검증(worktree `icon-gold` · head 아이콘 커밋 `1cb1f50` 위)
```
./gradlew.bat testDebugUnitTest assembleDebug   → BUILD SUCCESSFUL in 4m 30s · 결과 XML 합계 tests 184 skipped 0 fail 0 err 0
POH_*=debug.keystore(임시 키) ./gradlew.bat assembleRelease -PversionCode=203
  → verifyReleaseKeeps: dex 1개에서 48개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 39 …) · Worker 5개 … 확인
  → BUILD SUCCESSFUL in 7m 39s
adb install -r app-release.apk → Success · versionCode=203
```
- 에뮬레이터 `lc_pixel8_api36`(Pixel 런처 · 원 꼴 · 테마 아이콘 켜짐) 캡처 — 사용자 사진 폴더 `power-of-habit/icon-20261203/applied/`:
  - `02-drawer.png` 앱 서랍(금색 원 꼴 · 약 158px): 고리 잘림 0 · 흰 귀퉁이 0 · 표식 0 · 고리 둘레에 어두운 바탕 테.
  - `05-home-themed.png` 홈(테마 아이콘 = 단색 층): 고리 · 체크 구분됨 · 잘림 0.
  - `01-home.png`(놓기 전 홈) · `03-app-open.png` · `04-recents.png`(API 36 최근 앱 카드에는 앱 아이콘이 그려지지 않음).
  - `06-widgets-loading-after-forcestop.png`: 강제 종료 직후 위젯 자리에 **런처가 새 아이콘을 회색으로** 그림(위젯 로딩 자리표시) — 새 아이콘이 쓰이는 곳 하나 더.
  - 스플래시: 두 번 시도했으나 찍히는 시점을 못 잡음 → 캡처 없음.
  - 금색 판 홈 캡처: 테마 아이콘 끄기는 런처 설정 제공자가 셸 접근을 막음(`requires android.permission.BIND_WALLPAPER`) → 서랍 캡처로 대신.
- 임시 키 R8 빌드(versionCode 203)는 점검 전용 — 업로드 · 배포에 쓰지 않는다. 산출물은 `app/build/`(`app/.gitignore:1` `/build`) 안이라 커밋 대상 아님.
- 관찰(고치지 않음 · LC 판정): 테마(단색) 판은 고리가 원의 약 85%를 채워 다른 앱의 테마 그림(약 55%)보다 굵고 크게 보인다. 줄이려면 스크립트에서 단색만 비율을 낮추면 된다(10분 + 빌드).

### LC 게이트 델타(PASS-관찰 c822c56 뒤)
- 테마(단색) 층 고리: 108dp의 58% → **44%**(보이는 원 72dp의 66% · 지름 47.5dp) — LC 판정 «다른 앱 단색 그림 55 ~ 65%에 맞춤». 단색 webp 5개만 바뀜(전경 · 옛 아이콘 바이트 그대로). 재확인: R8 임시 키 빌드 `-PversionCode=204` BUILD SUCCESSFUL in 3m 50s · verifyReleaseKeeps 48 · 설치 Success · 캡처 `08-home-themed-66.png`.
- `docs/store-listing/LISTING-2026-11.md` §6 아이콘 출처 · §11 AI 애셋 선언을 새 아이콘 사실로(생성형 AI 이미지에서 떼어 다듬음 · 옛 벡터 삭제).

## 사용자 손
- 콘솔에서 스토어 아이콘(512)을 바꿀 때 **AI 애셋 선언 답을 다시 본다**(LISTING §11 — 새 아이콘은 «생성형 AI 이미지» 쪽). 선언 칸의 콘솔 위치는 레포 문서에 실제 경로 기록이 없다 — LISTING §11은 이름(«AI 애셋 선언»)만 적고 «블록 B에서 선언 대화상자 문구를 읽고 확정»이라 했다(위치는 추정 불가 · 그래픽 업로드 때 콘솔이 묻는 대화상자로 보임 = 추정).
- 머지 뒤 서명 빌드 → 비공개 트랙 업로드(아이콘은 그 빌드부터) · 대표 그림 1024×500 교체 여부.

## 2) 옛 아이콘 그림을 쓰는 곳(바꿀지는 LC 판정 · 구현 0)
| 곳 | 지금 | 아이콘 PR로 바뀌나 |
|---|---|---|
| 런처 · 서랍 · 최근 앱 · 설정 앱 정보 | `@mipmap/ic_launcher` · `_round` | 바뀜 |
| 위젯 로딩 자리표시(앱이 막 죽었을 때 런처가 그림) | 런처가 앱 아이콘을 회색으로 | 바뀜(캡처 06) |
| Android 12+ 시작 화면(스플래시) | `res/values/themes.xml:6-8` — `windowSplashScreen*` 지정 없음 → 시스템이 런처 아이콘(adaptive)을 씀 · 바탕 `windowBackground` = `@color/app_window_bg`(:7) | 바뀜(바탕은 앱 색 그대로 · 캡처 없음) |
| 알림 작은 아이콘 | `drawable/ic_widget_check`(`HabitReminderReceiver.kt:79`) | 그대로(단색 체크 — 상태 표시줄 규칙상 실루엣이라 금색과 무관) |
| 위젯 고르기 미리보기 | `widget_preview_check/calendar/today`(day · night) | 그대로(위젯 화면 그림이지 앱 아이콘 아님) |
| 스토어 아이콘 512 | 사진 폴더 `store-20261125/icon-512.png`(옛 오렌지) | 새 판 준비만 · 교체는 사용자 복귀 뒤 콘솔 |
| 스토어 대표 그림 1024×500 | `store-20261125/feature-1024x500.png` — **옛 흰 링 게이지 + 오렌지 바탕** | 그대로 — 새 아이콘과 모양이 달라진다(LC 판정 필요) |

## 3) 잔디맵 설계
- `docs/HEATMAP-WIDGET-DESIGN-2026-12.md`(구현 0). 요지: 테스터가 말한 «잔디»에 가장 가까운 건 지금 «이력» 위젯(칸 = 하루 · 10주) — 권고는 **안 A를 이력에 먼저**(정사각 칸 · 농도 4단계 · 요일 · 달 이름 · 4×2에서 약 22주), «빈도»(달 × 요일 점)는 남김. 안 B(모든 습관 합산 잔디)는 그 뒤. 어림 약 3시간(안 B +2시간).

## 4) 인계 잇기
가장 최근 REPORT(110 업로드)에는 «인계» 절이 없고, 그 앞 인계(12-02 새벽 · #71 서명)는 #71 머지 · 106 · 110 업로드로 이미 끝났다. AGENT_STATUS · WORKLOG의 «next» 가운데 남은 것:

| 항목 | 결과 | 멈춘 곳 |
|---|---|---|
| #71 서명 가지 · 버전 · 출시 노트(12-02 새벽 인계) | 이미 끝남 — #71 `386aba2`(106) · #74 → 110 검토 전송 | — |
| 옵트인 장부 12-03 «3일» 줄 | 못 함 | Claude in Chrome 확장 미연결(07:1x «Browser extension is not connected») — 콘솔 읽기는 사용자 손 · 또는 연결 뒤 다음 창 |
| 110 검토 통과 확인 | 못 함 | 같음(LC 몫 · 콘솔 읽기) |
| critic 관찰 8건(12-02) | 코드 변경 0 — ④ 읽기 이름 · ⑤ previewImage · ⑧ 빈 칸 색은 잔디맵 구현 묶음에 넣음(설계 §4 · §5) · 나머지(① ② ③ ⑥ ⑦)는 그대로 후보 | 사용자 «한꺼번에 너무 많은 워커 작업 돌리지마» — 작은 PR을 늘리지 않음 |
| 스토어 자세한 설명의 위젯 문단(1×1 · 2×2만 적힌 옛 글 · 110 REPORT 발견) | 손대지 않음 | 스토어 글은 사용자에게 문장을 보인 뒤 — 아이콘 교체 콘솔 작업 때 함께 묶을 후보 |
| AGENT_STATUS(as_of 12-01) | 이 PR에서 갱신 | — |
