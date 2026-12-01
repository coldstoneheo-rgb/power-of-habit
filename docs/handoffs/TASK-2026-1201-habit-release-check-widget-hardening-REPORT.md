# REPORT — TASK-2026-1201 릴리스 유지 검사 dex 대조 · 위젯 #65 · #66 실측 보강

> 발주서: life-coordinator `handoffs/TASK-2026-1201-habit-release-check-widget-hardening.md` (origin:lc · 새 사용자 지시 없음)
> 위젯 고를 것 5가지는 LC 가정(지금 PR 값) 그대로 · 서명 빌드 · 콘솔 · 출시 노트 · 버전 올리기 0.

## 완료 조건 체크리스트
**가. 릴리스 유지 검사 보강 — #67 (draft)**
- [x] 1. 판정 근거 = R8 결과 dex(`dexdump`). 패치는 고쳐 씀 — 손 목록이 Glance 내부 구성요소를 빠뜨려 패키징 Manifest에서 구성요소를 자동으로 뽑게 했고, AGP 9에서 `android.sdkDirectory`가 컴파일되지 않아 `androidComponents.sdkComponents`로 바꿈
- [x] 2. 규칙 1개 뺀 빌드 실패 출력 + 되돌린 빌드 통과 출력(아래 «2번 증명»)
- [x] 3. Glance `ActionTrampolineActivity` · `InvisibleActionTrampolineActivity`가 검사 목록에 있음(Manifest 자동 추출 · `MyPackageReplacedReceiver`도)
- [x] 4. 단위 시험 132 · 실패 0 · 릴리스 빌드 통과 · head `bbff6f21` → LC

**나. #65 · #66 실측 보강**
- [ ] 5. (인계) 업데이트 덮어쓰기(102 같은 코드 → #66 head, 같은 키) 전후 캡처
- [ ] 6. (인계 · 이미지 · AVD 준비됨) API 30 에뮬레이터 릴리스 빌드: 그려짐 · 스크롤 · 줄 누름 · 낮/밤 전환 뒤 + 지연 실측 1줄
- [~] 7. 건너뜀 «–» 화면 읽기 이름 «건너뜀» · 건너뜀 수치형 줄은 값을 비움(코드 `4d20555` · 단위 시험) — 접근성 트리 확인 대기
- [~] 8. n/m = 건너뜀 분자 · 분모 제외(앱 통계 NEUTRAL 규칙 — 앱 메인에는 하루 완료 수 표시가 없음) — 코드 · 시험 완료, 캡처 대기
- [~] 9. 머리 줄 아래 1dp 경계선 + 간격 — 전후 캡처 대기
- [ ] 10. (인계) 앱이 죽어 있을 때 줄 누름 · 건너뜀 줄 누름 · 화면 읽기 순서
- [x] 11. #65 PR 본문에 첫 릴리스 빌드 원인 미상 실패 1줄 · #65 REPORT «진행 중» 닫음(`21cf8dd`)
- [~] 12. head SHA는 보냄 · 캡처 · #66 빌드 수치는 인계 — 캡처 `D:\사진\power-of-habit\widget-hardening-20261201\` · 시험 · 빌드 수치 · 새 head SHA

**다. 마감**
- [~] 13. #67 머지 · 가지 정리 끝 · #65 · #66은 실측 뒤 — LC 게이트 PASS 받은 PR만 머지(가 → #65 → #66 base main → #66) · 가지 정리
- [x] 14. (이 PR) REPORT · 인계 · `AGENT_STATUS` · WORKLOG

## 2번 증명(worktree `.claude/worktrees/keeps-dex`)
- `proguard-rules.pro`의 `-keep class * implements androidx.glance.appwidget.action.ActionCallback { <init>(); }` 주석 처리 → `./gradlew.bat assembleRelease` exit 1
  ```
  > Task :app:verifyReleaseKeeps FAILED
  > R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
      클래스(원래 이름) 또는 인자 없는 생성자 없음: [com.example.powerofhabit.widget.ToggleCheckAction]
      생성자가 public이 아닌 Manifest 구성요소: []
  BUILD FAILED in 4m 31s
  ```
- 되돌린 뒤 `./gradlew.bat assembleRelease testDebugUnitTest` exit 0
  ```
  verifyReleaseKeeps: dex 1개에서 34개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 32 + 손 목록 2)
  ```

## 머지 · 가지 (13번 진행분)
- #67 → main `f5f2ec4888c028c25203bdb3b31dd50470a3ecd7`(LC 게이트 PASS-관찰 · head `bbff6f21` 일치 · `gh pr checks` = 체크 없음). 원격 · 로컬 가지 삭제.
- #65 · #66 가지에 `git merge origin/main`(#66 `build.gradle.kts` 충돌 = 옛 seeds 5줄 블록 → #67 쪽 택함 · 블록 밖 #66 변경 0). 새 head: #65 `daec72e5` · #66 `02e43664`(7 ~ 9 코드 `4d20555` 포함 · 빌드 확인 전).

## 인계 — 다음 창 첫 일(에뮬레이터 실측 5 · 6 · 10 + #66 빌드 확인)
1. 무거운 작업은 LC에 «빌드 시작» → «가» 뒤.
2. 짝 빌드: 스크립트 사본은 아래 «빌드 짝». 102와 같은 코드 = `2466418`(versionCode = `git rev-list --count` = 102 · 그 뒤 main은 문서 · 검사만) — worktree `.claude/worktrees/v102`(detached)에 있음. #66 = `.claude/worktrees/today-list`. 둘 다 임시 키 = `~/.android/debug.keystore`(POH_* 환경변수 · 업로드 키 아님) · `-PversionCode=102` / `105`.
3. 5번(업데이트 덮어쓰기): `lc_pixel8_api36`에서 기존 앱 지우기 → v102 설치 → 습관 2개(체크 1 · 수치 1) → 1×1 · 2×2 놓기 → `adb shell screenrecord`를 켠 채 `adb install -r pr66.apk` → 프레임(ffmpeg 있음)으로 «엉뚱한 그림» 구간 확인 · 전후 캡처. `MyPackageReplacedReceiver`(Glance)가 다시 그리는 주체 — 검사 목록에 들어 있음.
4. 6번(API 30): 이미지 `system-images;android-30;google_apis;x86_64`를 `D:\android-sdk-api30`에 받음(C: 여유 9.6GB라 C:는 안 씀). **받기 끝(4.3GB)**. AVD `lc_api30`(Pixel 4 · 2GB RAM · 데이터 4GB) = `D:\Androidvd\lc_api30.avd`(API 36 AVD와 같은 폴더) · 포인터 `~/.android/avd/lc_api30.ini` · config.ini `image.sysdir.1`은 D: 절대 경로 — `emulator -list-avds`에 보임, **한 번도 띄워 보지 않음**. 띄우기: `$SDK/emulator/emulator.exe -avd lc_api30 -no-snapshot-save`. (빈 폴더 `D:ndroid-avd`는 지우기 차단으로 남음 — 사용자가 지워도 됨.) 그려짐 · 스크롤 · 줄 누름 · 낮/밤 전환 뒤(31 미만은 다음 갱신 때 반영이 문서상 예상 — 지연 실측 1줄) · 7 ~ 9(«–» 이름은 `adb shell uiautomator dump` 접근성 트리로 · n/m · 경계선 전후).
5. 10번: 앱 강제 종료(`am force-stop`) 뒤 줄 누름 · 건너뜀 줄 누름 · 화면 읽기 순서(uiautomator dump 순서).
6. 캡처는 `D:\사진\power-of-habit\widget-hardening-20261201\`. 깨지면 고치기 전에 캡처 · logcat 요지 1줄 LC로.

### 빌드 짝(이 창이 쓴 스크립트 사본 — 실행 전 경로 확인)
```bash
set -u
S=<스크래치 폴더>
WT=/c/Users/colds/AI/antigravity/power-of-habit/.claude/worktrees
export POH_STORE_FILE="C:/Users/colds/.android/debug.keystore" POH_STORE_PASSWORD=android POH_KEY_ALIAS=androiddebugkey POH_KEY_PASSWORD=android
mkdir -p "$S/apk"
build() { # $1 worktree  $2 versionCode  $3 label
  ( cd "$WT/$1" && ./gradlew.bat assembleRelease -PversionCode=$2 > "$S/build-$3.log" 2>&1 ); local rc=$?
  echo "$3 exit=$rc"; grep -E "verifyReleaseKeeps|BUILD|What went wrong" -A1 "$S/build-$3.log" | head -6
  [ $rc -eq 0 ] && cp "$WT/$1/app/build/outputs/apk/release/"*.apk "$S/apk/$3.apk"
  return $rc
}
build "${1:-v102}" 102 v102 || exit 1
build "${2:-today-list}" 105 pr66 || exit 1
ls -la "$S/apk"
```
- 7 ~ 9 코드(`4d20555`)는 단위 시험 · 릴리스 빌드로 **아직 확인되지 않았다** — 짝 빌드의 #66 빌드가 첫 확인이다(시험은 `testDebugUnitTest`도 함께).
- 실측할 head: #65 `daec72e5` · #66 `02e43664`. 후속 PR이 먼저 머지되면 두 가지에 `git merge origin/main` 뒤 그 head로.

## 후속 — 검사가 반드시 돈다 · 범위 보강(fix/verify-release-keeps-always · LC #67 관찰 1 ~ 5)
- (a) 규칙(`ActionCallback { <init>(); }`) 뺀 `./gradlew.bat assembleRelease --console=plain` 두 번 — 2회차는 R8 FROM-CACHE인데도 검사가 돌아 실패:
```
# 1회차 exit=1 (6m26s)
> Task :app:minifyReleaseWithR8
> Task :app:verifyReleaseKeeps FAILED
Execution failed for task ':app:verifyReleaseKeeps'.
> R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
    클래스(원래 이름) 또는 인자 없는 생성자 없음: [com.example.powerofhabit.widget.ToggleCheckAction]
    (Context, WorkerParameters) 생성자가 없는 Worker: []
BUILD FAILED in 6m 26s
# 2회차 exit=1 (28s)
> Task :app:minifyReleaseWithR8 FROM-CACHE
> Task :app:verifyReleaseKeeps FAILED
Execution failed for task ':app:verifyReleaseKeeps'.
> R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
    클래스(원래 이름) 또는 인자 없는 생성자 없음: [com.example.powerofhabit.widget.ToggleCheckAction]
    (Context, WorkerParameters) 생성자가 없는 Worker: []
BUILD FAILED in 28s
```
- (b) 되돌린 뒤 `./gradlew.bat :app:bundleRelease testDebugUnitTest --console=plain` exit 0 — 업로드 경로(`scripts/sign-release.sh`의 bundleRelease)에서 검사가 번들 서명 앞에 돈다:
```
> Task :app:minifyReleaseWithR8
> Task :app:verifyReleaseKeeps
verifyReleaseKeeps: dex 1개에서 41개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 32 + application 2 + startup 4 + 손 목록 3) · Worker 5개 (Context, WorkerParameters) 생성자 확인 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]
> Task :app:packageReleaseBundle
> Task :app:signReleaseBundle
BUILD SUCCESSFUL in 5m 5s
```
- 단위 시험 132 · 실패 0 · 건너뜀 0. Worker 5개 = Glance `AsyncRequestWorker` · `SessionWorker` · WorkManager `CombineContinuationsWorker` · `ConstraintTrackingWorker` · `DiagnosticsWorker`.
- 넣은 범위의 이유: 이름으로 만들어지는 것 중 Manifest · startup meta-data · Room `_Impl` · WorkManager 기본 팩토리는 기기에서 리플렉션으로 만들어져 디버그 · 단위 시험으로 보이지 않는다. 이 앱에 Hilt Worker가 없어 Worker 전수 검사에 오탐이 없다(생기면 그 Worker는 이 검사에서 뺄 것).
- 12-01 낮 «첫 실행 원인 미상 실패 → 재실행 통과»가 «재실행에서 검사 건너뜀»이었는지는 확정하지 못했다(그 출력이 남지 않음). 이제는 재실행해도 검사가 돈다.
