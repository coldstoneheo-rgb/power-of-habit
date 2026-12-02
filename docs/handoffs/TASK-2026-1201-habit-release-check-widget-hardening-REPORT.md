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
4. 6번(API 30): 이미지 `system-images;android-30;google_apis;x86_64`를 `D:\android-sdk-api30`에 받음(C: 여유 9.6GB라 C:는 안 씀). **받기 끝(4.3GB)**. AVD `lc_api30`(Pixel 4 · 2GB RAM · 데이터 4GB) = `D:\Android\avd\lc_api30.avd`(API 36 AVD와 같은 폴더) · 포인터 `~/.android/avd/lc_api30.ini` · config.ini `image.sysdir.1`은 D: 절대 경로 — `emulator -list-avds`에 보임, **한 번도 띄워 보지 않음**. 띄우기: `$SDK/emulator/emulator.exe -avd lc_api30 -no-snapshot-save`. (빈 폴더 `D:\android-avd`는 지우기 차단으로 남음 — 사용자가 지워도 됨.) 그려짐 · 스크롤 · 줄 누름 · 낮/밤 전환 뒤(31 미만은 다음 갱신 때 반영이 문서상 예상 — 지연 실측 1줄) · 7 ~ 9(«–» 이름은 `adb shell uiautomator dump` 접근성 트리로 · n/m · 경계선 전후).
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

## #68 재게이트 고침 (12-02 · 창 `power-of-habit-03`)
- **차단 1 고침**: Worker 후보를 `ctors.keys`가 아니라 dex의 모든 클래스(`allClasses`)에서 고른다. 그래서 생성자가 0개인 Worker도 후보에 들어가 실패한다. 추가로 Worker 0개이거나 `androidx.glance.session.SessionWorker`가 없어도 실패한다(`Worker 근거`).
- **증명 수단 = 고장 주입 속성**(평소 빌드에서는 비어 있음): `-PverifyReleaseKeeps.dropCtors=<클래스,…>`(R8이 생성자만 지운 꼴) · `-PverifyReleaseKeeps.dropClasses=<클래스,…>`(클래스째 없음). 옛 방식(`ctors.keys`)이었다면 `dropCtors`가 그 클래스를 후보에서 빼므로 통과했을 꼴이다.
- **① 같이 넣음(수용)**: `gradle.taskGraph.whenReady` — `:app` 그래프에 `minifyReleaseWithR8`이 있는데 `verifyReleaseKeeps`가 없으면 실패한다(결과물 태스크 이름이 바뀐 경우. `-x verifyReleaseKeeps`도 막힌다).
- **② 같이 넣음(수용 · 대안)**: `sign-release.sh`의 `-q`는 그대로 두고 통과 줄을 `logger.quiet`로 올렸다. `-q` 빌드 로그에도 «N개 확인» 줄이 남는다(아래 f).
- 문서: 49줄 제어문자 0x07 2개를 바로잡음 → `D:\Android\avd` · `D:\android-avd`.
- 시험: worktree `keeps-always`에서 `./gradlew.bat testDebugUnitTest` = 132개 · 실패 0 · 오류 0.

### 실측 출력 (worktree `keeps-always` · 원본 로그에서 해당 줄)
(a) 평소 — `./gradlew.bat :app:verifyReleaseKeeps` exit 0
```
verifyReleaseKeeps: dex 1개에서 41개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 32 + application 2 + startup 4 + 손 목록 3) · Worker 5개 (Context, WorkerParameters) 생성자 확인 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]
BUILD SUCCESSFUL in 4m 53s
```
(b) 생성자만 지운 Worker — `-PverifyReleaseKeeps.dropCtors=androidx.glance.session.SessionWorker` exit 1
```
verifyReleaseKeeps: 고장 주입 — 생성자 제거 [androidx.glance.session.SessionWorker] · 클래스 제거 []
> R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
    클래스(원래 이름) 또는 인자 없는 생성자 없음: []
    생성자가 public이 아닌 Manifest 구성요소: []
    (Context, WorkerParameters) 생성자가 없는 Worker: [androidx.glance.session.SessionWorker]
    Worker 근거: []
BUILD FAILED in 23s
```
(c) SessionWorker 없음 — `-PverifyReleaseKeeps.dropClasses=androidx.glance.session.SessionWorker` exit 1
```
verifyReleaseKeeps: 고장 주입 — 생성자 제거 [] · 클래스 제거 [androidx.glance.session.SessionWorker]
> R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
    (Context, WorkerParameters) 생성자가 없는 Worker: []
    Worker 근거: [androidx.glance.session.SessionWorker 가 dex의 Worker 목록에 없습니다]
BUILD FAILED in 11s
```
(d) Worker 0개 — `dropClasses`에 Worker 5개 전부 · exit 1
```
verifyReleaseKeeps: 고장 주입 — 생성자 제거 [] · 클래스 제거 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]
    Worker 근거: [dex에서 Worker를 0개 잡았습니다(상위 클래스 추적 · dexdump 형식 확인), androidx.glance.session.SessionWorker 가 dex의 Worker 목록에 없습니다]
BUILD FAILED in 11s
```
(e) 검사가 빠진 그래프 — `./gradlew.bat :app:bundleRelease -x verifyReleaseKeeps` exit 1
```
minifyReleaseWithR8이 실행 그래프에 있는데 verifyReleaseKeeps가 없습니다 — 결과물 태스크 이름([packageRelease, signReleaseBundle, packageReleaseBundle])이 바뀌었는지 확인하세요
BUILD FAILED in 4s
```
(f) `-q` 빌드 — `./gradlew.bat :app:bundleRelease -q` exit 0 · 출력 전문:
```
verifyReleaseKeeps: dex 1개에서 41개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 32 + application 2 + startup 4 + 손 목록 3) · Worker 5개 (Context, WorkerParameters) 생성자 확인 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]
```

### 앞 창 원본 로그 3개 (줄이지 않음 · 12-01 22:1x ~ 22:2x)

#### always-a1.log
```
Calculating task graph as no cached configuration is available for tasks: assembleRelease
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:mergeReleaseJniLibFolders
> Task :app:mergeReleaseNativeLibs

> Task :app:stripReleaseDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so. Run with --info option to learn more.

> Task :app:extractReleaseNativeSymbolTables FROM-CACHE
> Task :app:mergeReleaseNativeDebugMetadata NO-SOURCE
> Task :app:mergeReleaseArtProfile
> Task :app:kspReleaseKotlin FROM-CACHE
> Task :app:checkReleaseDuplicateClasses
> Task :app:generateReleaseResources FROM-CACHE
> Task :app:packageReleaseResources FROM-CACHE
> Task :app:processReleaseNavigationResources FROM-CACHE
> Task :app:parseReleaseLocalResources FROM-CACHE
> Task :app:generateReleaseRFile FROM-CACHE
> Task :app:expandReleaseL8ArtProfileWildcards FROM-CACHE
> Task :app:javaPreCompileRelease FROM-CACHE
> Task :app:checkReleaseAarMetadata
> Task :app:mapReleaseSourceSetPaths
> Task :app:compileReleaseNavigationResources FROM-CACHE
> Task :app:mergeReleaseResources FROM-CACHE
> Task :app:compileReleaseKotlin FROM-CACHE
> Task :app:createReleaseCompatibleScreenManifests
> Task :app:extractDeepLinksRelease FROM-CACHE
> Task :app:processReleaseMainManifest
> Task :app:processReleaseManifest
> Task :app:processReleaseManifestForPackage
> Task :app:compileReleaseJavaWithJavac FROM-CACHE
> Task :app:hiltSyncRelease UP-TO-DATE
> Task :app:hiltAggregateDepsRelease FROM-CACHE
> Task :app:hiltJavaCompileRelease FROM-CACHE
> Task :app:extractProguardFiles
> Task :app:processReleaseJavaRes
> Task :app:processReleaseResources
> Task :app:mergeReleaseJavaResource
> Task :app:mergeReleaseStartupProfile
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseAssets
> Task :app:compressReleaseAssets FROM-CACHE
> Task :app:extractReleaseVersionControlInfo
> Task :app:generateReleaseLintVitalReportModel
> Task :app:transformReleaseClassesWithAsm
> Task :app:lintVitalAnalyzeRelease
> Task :app:transformReleaseClassesWithAsm FROM-CACHE
> Task :app:expandReleaseArtProfileWildcards FROM-CACHE
> Task :app:mergeReleaseGeneratedProguardFiles
> Task :app:minifyReleaseWithR8
> Task :app:produceReleaseComposeMapping FROM-CACHE
> Task :app:reportReleaseComposeMappingErrors
> Task :app:lintVitalReportRelease
> Task :app:lintVitalRelease
> Task :app:collectReleaseDependencies
> Task :app:sdkReleaseDependencyData
> Task :app:writeReleaseAppMetadata
> Task :app:writeReleaseSigningConfigVersions
> Task :app:convertShrunkResourcesToBinaryRelease
> Task :app:mergeReleaseComposeMapping
> Task :app:optimizeReleaseResources
> Task :app:verifyReleaseKeeps FAILED
> Task :app:l8DexDesugarLibRelease

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:verifyReleaseKeeps'.
> R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
    클래스(원래 이름) 또는 인자 없는 생성자 없음: [com.example.powerofhabit.widget.ToggleCheckAction]
    생성자가 public이 아닌 Manifest 구성요소: []
    (Context, WorkerParameters) 생성자가 없는 Worker: []

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 6m 26s
54 actionable tasks: 34 executed, 20 from cache
Configuration cache entry stored.
```

#### always-a2.log
```
Reusing configuration cache.
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:mergeReleaseJniLibFolders UP-TO-DATE
> Task :app:mergeReleaseNativeLibs UP-TO-DATE
> Task :app:stripReleaseDebugSymbols UP-TO-DATE
> Task :app:extractReleaseNativeSymbolTables UP-TO-DATE
> Task :app:kspReleaseKotlin UP-TO-DATE
> Task :app:mergeReleaseNativeDebugMetadata NO-SOURCE
> Task :app:checkReleaseDuplicateClasses UP-TO-DATE
> Task :app:mergeReleaseArtProfile UP-TO-DATE
> Task :app:expandReleaseL8ArtProfileWildcards UP-TO-DATE
> Task :app:generateReleaseResources UP-TO-DATE
> Task :app:packageReleaseResources UP-TO-DATE
> Task :app:javaPreCompileRelease UP-TO-DATE
> Task :app:processReleaseNavigationResources UP-TO-DATE
> Task :app:parseReleaseLocalResources UP-TO-DATE
> Task :app:generateReleaseRFile UP-TO-DATE
> Task :app:checkReleaseAarMetadata UP-TO-DATE
> Task :app:mapReleaseSourceSetPaths UP-TO-DATE
> Task :app:compileReleaseNavigationResources UP-TO-DATE
> Task :app:mergeReleaseResources UP-TO-DATE
> Task :app:compileReleaseKotlin UP-TO-DATE
> Task :app:compileReleaseJavaWithJavac UP-TO-DATE
> Task :app:hiltSyncRelease UP-TO-DATE
> Task :app:hiltAggregateDepsRelease UP-TO-DATE
> Task :app:hiltJavaCompileRelease UP-TO-DATE
> Task :app:extractDeepLinksRelease UP-TO-DATE
> Task :app:createReleaseCompatibleScreenManifests UP-TO-DATE
> Task :app:extractProguardFiles UP-TO-DATE
> Task :app:processReleaseJavaRes UP-TO-DATE
> Task :app:mergeReleaseJavaResource UP-TO-DATE
> Task :app:mergeReleaseStartupProfile UP-TO-DATE
> Task :app:processReleaseMainManifest UP-TO-DATE
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:processReleaseManifest UP-TO-DATE
> Task :app:processReleaseManifestForPackage UP-TO-DATE
> Task :app:mergeReleaseAssets UP-TO-DATE
> Task :app:compressReleaseAssets UP-TO-DATE
> Task :app:extractReleaseVersionControlInfo UP-TO-DATE
> Task :app:generateReleaseLintVitalReportModel UP-TO-DATE
> Task :app:processReleaseResources UP-TO-DATE
> Task :app:transformReleaseClassesWithAsm UP-TO-DATE
> Task :app:expandReleaseArtProfileWildcards UP-TO-DATE
> Task :app:mergeReleaseGeneratedProguardFiles UP-TO-DATE
> Task :app:lintVitalAnalyzeRelease UP-TO-DATE
> Task :app:produceReleaseComposeMapping UP-TO-DATE
> Task :app:reportReleaseComposeMappingErrors
> Task :app:lintVitalReportRelease UP-TO-DATE
> Task :app:lintVitalRelease
> Task :app:collectReleaseDependencies UP-TO-DATE
> Task :app:sdkReleaseDependencyData UP-TO-DATE
> Task :app:writeReleaseAppMetadata UP-TO-DATE
> Task :app:writeReleaseSigningConfigVersions UP-TO-DATE
> Task :app:minifyReleaseWithR8 FROM-CACHE
> Task :app:convertShrunkResourcesToBinaryRelease UP-TO-DATE
> Task :app:optimizeReleaseResources UP-TO-DATE
> Task :app:mergeReleaseComposeMapping
> Task :app:verifyReleaseKeeps FAILED
> Task :app:l8DexDesugarLibRelease

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:verifyReleaseKeeps'.
> R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)
    클래스(원래 이름) 또는 인자 없는 생성자 없음: [com.example.powerofhabit.widget.ToggleCheckAction]
    생성자가 public이 아닌 Manifest 구성요소: []
    (Context, WorkerParameters) 생성자가 없는 Worker: []

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 28s
54 actionable tasks: 5 executed, 1 from cache, 48 up-to-date
Configuration cache entry reused.
```

#### always-b.log
```
Calculating task graph as no cached configuration is available for tasks: :app:bundleRelease testDebugUnitTest
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:extractReleaseVersionControlInfo UP-TO-DATE
> Task :app:mergeReleaseArtProfile UP-TO-DATE
> Task :app:expandReleaseL8ArtProfileWildcards UP-TO-DATE
> Task :app:checkReleaseDuplicateClasses UP-TO-DATE
> Task :app:generateReleaseResources UP-TO-DATE
> Task :app:processReleaseNavigationResources UP-TO-DATE
> Task :app:packageReleaseResources UP-TO-DATE
> Task :app:parseReleaseLocalResources UP-TO-DATE
> Task :app:generateReleaseRFile UP-TO-DATE
> Task :app:javaPreCompileRelease UP-TO-DATE
> Task :app:kspReleaseKotlin UP-TO-DATE
> Task :app:checkReleaseAarMetadata UP-TO-DATE
> Task :app:mapReleaseSourceSetPaths UP-TO-DATE
> Task :app:compileReleaseNavigationResources UP-TO-DATE
> Task :app:mergeReleaseResources UP-TO-DATE
> Task :app:compileReleaseKotlin UP-TO-DATE
> Task :app:compileReleaseJavaWithJavac UP-TO-DATE
> Task :app:hiltSyncRelease UP-TO-DATE
> Task :app:hiltAggregateDepsRelease UP-TO-DATE
> Task :app:hiltJavaCompileRelease UP-TO-DATE
> Task :app:extractDeepLinksRelease UP-TO-DATE
> Task :app:createReleaseCompatibleScreenManifests UP-TO-DATE
> Task :app:extractProguardFiles UP-TO-DATE
> Task :app:processReleaseJavaRes UP-TO-DATE
> Task :app:processReleaseMainManifest UP-TO-DATE
> Task :app:processReleaseManifest UP-TO-DATE
> Task :app:mergeReleaseJavaResource UP-TO-DATE
> Task :app:processReleaseManifestForPackage UP-TO-DATE
> Task :app:mergeReleaseStartupProfile UP-TO-DATE
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseJniLibFolders UP-TO-DATE
> Task :app:mergeReleaseNativeLibs UP-TO-DATE
> Task :app:stripReleaseDebugSymbols UP-TO-DATE
> Task :app:processReleaseResources UP-TO-DATE
> Task :app:writeReleaseAppMetadata UP-TO-DATE
> Task :app:collectReleaseDependencies UP-TO-DATE
> Task :app:transformReleaseClassesWithAsm UP-TO-DATE
> Task :app:expandReleaseArtProfileWildcards UP-TO-DATE
> Task :app:mergeReleaseGeneratedProguardFiles UP-TO-DATE
> Task :app:configureReleaseDependencies
> Task :app:produceReleaseComposeMapping UP-TO-DATE
> Task :app:reportReleaseComposeMappingErrors
> Task :app:extractReleaseNativeSymbolTables UP-TO-DATE
> Task :app:generateReleaseLintVitalReportModel
> Task :app:minifyReleaseWithR8
> Task :app:lintVitalAnalyzeRelease
> Task :app:lintVitalReportRelease UP-TO-DATE
> Task :app:lintVitalRelease
> Task :app:parseReleaseIntegrityConfig FROM-CACHE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:generateDebugResources FROM-CACHE
> Task :app:packageDebugResources FROM-CACHE
> Task :app:processDebugNavigationResources FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :app:generateDebugRFile FROM-CACHE
> Task :app:kspDebugKotlin FROM-CACHE
> Task :app:compileDebugKotlin FROM-CACHE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:compileDebugJavaWithJavac FROM-CACHE
> Task :app:hiltSyncDebug UP-TO-DATE
> Task :app:hiltAggregateDepsDebug FROM-CACHE
> Task :app:hiltJavaCompileDebug FROM-CACHE
> Task :app:checkDebugAarMetadata
> Task :app:mapDebugSourceSetPaths
> Task :app:compileDebugNavigationResources FROM-CACHE
> Task :app:mergeDebugResources FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :app:processDebugMainManifest FROM-CACHE
> Task :app:processDebugManifest FROM-CACHE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :app:processDebugResources FROM-CACHE
> Task :app:transformDebugClassesWithAsm
> Task :app:transformDebugClassesWithAsm FROM-CACHE
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:packageDebugUnitTestForUnitTest
> Task :app:processDebugUnitTestManifest
> Task :app:generateDebugUnitTestConfig
> Task :app:processDebugJavaRes
> Task :app:bundleDebugClassesToCompileJar
> Task :app:mergeReleaseComposeMapping

> Task :app:verifyReleaseKeeps
verifyReleaseKeeps: dex 1개에서 41개 클래스 · 인자 없는 생성자 확인 (Manifest 구성요소 32 + application 2 + startup 4 + 손 목록 3) · Worker 5개 (Context, WorkerParameters) 생성자 확인 [androidx.glance.appwidget.AsyncRequestWorker, androidx.glance.session.SessionWorker, androidx.work.impl.workers.CombineContinuationsWorker, androidx.work.impl.workers.ConstraintTrackingWorker, androidx.work.impl.workers.DiagnosticsWorker]

> Task :app:kspDebugUnitTestKotlin FROM-CACHE
> Task :app:compileDebugUnitTestKotlin FROM-CACHE
> Task :app:processDebugUnitTestJavaRes
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:hiltSyncDebugUnitTest UP-TO-DATE
> Task :app:hiltAggregateDepsDebugUnitTest FROM-CACHE
> Task :app:hiltJavaCompileDebugUnitTest NO-SOURCE
> Task :app:transformDebugUnitTestClassesWithAsm FROM-CACHE
> Task :app:testDebugUnitTest FROM-CACHE
> Task :app:l8DexDesugarLibRelease
> Task :app:compileReleaseArtProfile FROM-CACHE
> Task :app:buildReleasePreBundle
> Task :app:packageReleaseBundle
> Task :app:signReleaseBundle
> Task :app:bundleRelease
> Task :app:produceReleaseBundleIdeListingFile
> Task :app:createReleaseBundleListingFileRedirect

BUILD SUCCESSFUL in 5m 5s
93 actionable tasks: 25 executed, 27 from cache, 41 up-to-date
Configuration cache entry stored.
```
