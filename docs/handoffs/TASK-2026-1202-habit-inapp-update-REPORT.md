# TASK-2026-1202 — 앱을 열 때 새 판 알림 · 내려받기 진행 · 다시 시작(인앱 업데이트) REPORT

> 발주: LC `life-coordinator-78` 12-02 12:0x · origin:user «앱 업데이트가 있을때 … 자동 업데이트 알림과 진행 메시지가 출력되는지 확인해봐. 내가 보기에 지금 업데이트 알림이 안뜨는것 같은데.»
> 가지 `feature/inapp-update`(base main `71babdf`) · draft PR. 머지 · 서명 · 업로드 · 콘솔 쓰기 0.

## 결론
- 사용자 말이 맞다. main에는 인앱 업데이트 코드가 없었다(LC `git grep` 0건). `docs/RELEASE.md`의 «자동 업데이트»는 Play 스토어가 뒤에서 하는 것이고 앱이 띄우는 알림이 아니다.
- 이 PR: Play 공식 인앱 업데이트 «유연한» 흐름. 앱을 열면 새 판 확인 → 아래쪽 띠 «새 버전» [나중에][받기] → Play 동의 창 → 뒤에서 받으며 «새 버전 받는 중» 막대 → «새 버전 준비 완료» [나중에][다시 시작] → `completeUpdate()`. 띠는 앱 화면 위에 겹치지 않고 아래에 자리를 차지한다(띠가 있으면 화면이 그만큼 줄어든다).
- **실제 Play 설치본에서 뜨는지: 미확인 — 다음 판 업로드 뒤 확인.** 이 코드가 든 판(N)이 트랙에 올라가 테스터 폰에 깔린 뒤, 그보다 높은 판(N+1)을 같은 트랙에 올려야 N에서 알림이 뜬다.
  - 확인 방법 ①: N 설치 폰에서 N+1 게시 뒤 Play 스토어 앱의 «내 앱»을 한 번 열어 캐시를 새로 고치고 → 습관의 힘을 열면 아래 띠가 떠야 한다.
  - 확인 방법 ②(더 빠름 · 공식 문서의 시험 방법): 내부 앱 공유로 N을 설치 → N+1을 내부 앱 공유에 올리고 링크만 열고(설치 누르지 않음) → 앱을 런처로 열면 띠가 뜬다.

## 완료 조건 체크리스트
- [x] 1) 공식 문서(근거 주소)
  - 동작 조건: «In-app updates are only available to user accounts that own the app.» · Play에서 한 번 이상 받은 계정 · 같은 applicationId와 서명 키 · 더 높은 versionCode — https://developer.android.com/guide/playcore/in-app-updates/test (Troubleshoot). **비공개 테스트 트랙을 따로 말한 문장은 없다**(«안 된다»는 문장도 없다) → [ASK] 조건 아님. 기기: API 21 이상 · 휴대전화 · 태블릿 · ChromeOS — https://developer.android.com/guide/playcore/in-app-updates
  - 라이브러리: `com.google.android.play:app-update` · `app-update-ktx` **2.1.0**(릴리스 노트 최신 2023-05 · «Android 14 이상 타깃은 이 버전 필수») — https://developer.android.com/reference/com/google/android/play/core/release-notes-in_app_updates
  - 시험 방법: 내부 앱 공유(위 test 페이지) · 단위 시험은 라이브러리에 든 `FakeAppUpdateManager`(javap로 API 확인: setUpdateAvailable · userAcceptsUpdate · downloadStarts · setBytesDownloaded · downloadCompletes · userRejectsUpdate · setInstallErrorCode · isInstallSplashScreenVisible 등).
  - 데이터 보안: 같은 개요 페이지의 표 — 라이브러리가 «기기 메타데이터 · 앱 버전 · 설치된 모듈 · 애셋 팩 목록»을 업데이트 확인 목적으로 보냄 · 암호화 · 제3자 이전 없음 · 정해진 기간 뒤 삭제. 양식 답은 «개발자 책임»이라고 적혀 있다. 처리방침 본문을 바꾸라는 요구는 없다. **판단은 사용자 몫**(아래 «LC · 사용자에게 필요한 것»).
  - 권한: 문서에 권한 언급 0. 실제 병합 매니페스트에서도 권한 추가 0(아래 5번).
- [x] 2) 구현 — `update/InAppUpdateController.kt` · `update/InAppUpdateBanner.kt` · `MainActivity`(onStart 구독 · onResume 확인 · onStop 해제). 실패 경로는 모두 `runCatching` + `addOnFailureListener`로 조용히 Idle: 네트워크 없음 · Play 없는 기기 · 확인 실패 · 관리자 예외. «나중에» · Play 창 거절 · «받기»를 누른 사실은 `InAppUpdateSession`(앱 프로세스 하나에 하나)에 둔다 — 화면 회전 · 다크 모드 전환으로 Activity가 다시 만들어져도 다시 묻지 않고, 앱을 새로 열면(새 프로세스) 다시 확인한다(LC 결정 A2 = 프로세스 단위). 새 권한 0. Play 관리자 만들기도 `runCatching`(실패하면 null → 아무것도 안 함).
  - 디버그 빌드만: 실행 인텐트 `--es fake_update available|downloading|downloaded`면 가짜 관리자(`src/debug`). 릴리스는 진짜 관리자만(`src/release`).
- [x] 3) **이 head `45ca950` 전체 182/0**(실패 0 · 오류 0 · 건너뜀 0 · 결과 XML 합계). 단위 시험 `InAppUpdateControllerTest` 15개 15/0 = 네 길(새 판 → 받기 → 진행 25% → 받음 → 다시 시작 · 나중에 · 새 판 없음 · 확인 실패) + Play 창 거절 · 받아 둔 판(다시 열면 바로 «다시 시작») · 관리자 예외 · 내려받기 실패 · 비율 계산 + (재게이트) 회전 뒤 «나중에» 유지 · 회전 뒤 거절 유지 · Play 창에서 돌아올 때 «받기»로 안 되돌아감 · 다 받은 띠 «나중에»(이 프로세스만) · 관리자 null + (2차 재게이트 B) 화면 밖에서 받기 실패 뒤 «받는 중» 띠가 남지 않음. 14개 묶음은 `c29d96a`에서 14/0(update 묶음만 실행). B 재현 시험은 고치기 전 코드(`9fb8c39`의 controller)에서 **15개 중 1개 실패**(`downloadFailsWhileStopped… FAILED · AssertionError at InAppUpdateControllerTest.kt:165`)를 먼저 확인했다. 첫 수정 `59a5f4e`(FAILED/CANCELED 검사)로도 같은 줄에서 실패했다 — 가짜 관리자가 실패를 리스너에 한 번 알린 뒤 상태를 UNKNOWN으로 되돌리기 때문(javap). `45ca950`에서 «받기 시작을 본 뒤 받는 중도 받음도 아니면 끝난 것»으로 고쳐 통과.
- [x] 4) 에뮬레이터(Pixel 8 · API 36 · 디버그 + 가짜 관리자) 캡처 6장: 레포 밖 사진 폴더 `inapp-update-20261202/` — `01-available-{night,day}` · `02-downloading-42pct-{night,day}` · `03-downloaded-restart-{night,day}`. 직접 봄: 글자 잘림 0 · 위쪽 단추(+ · 🏆 · ⚙) · 가운데 빈 화면 안내 가림 0 · 내비게이션 막대 위에 뜸.
  - (재게이트) 띠 세 상태 × 낮/밤 — 목록 맨 아래 `04-list-bottom-available` · `05-list-bottom-downloading` · `06-list-bottom-downloaded`, 입력 화면 맨 아래 `07-input-bottom-downloaded`(«메모» 칸). 띠가 화면 아래에 자리를 차지해 마지막 행 · 입력 칸과 겹치는 것 0. 단, 습관 12개로는 목록이 화면을 넘치지 않았다 → «넘치는 목록 끝까지 내린» 캡처는 Gradle · 에뮬레이터 차례가 돌아온 뒤 다시 찍는다.
  - (2차 재게이트 · `45ca950` 디버그) 습관 22개 — 목록이 화면을 넘친 상태에서 끝까지 내림 + 띠: `08-list22-bottom-available-{night,day}` · `09-list22-bottom-downloaded-{night,day}` — 맨 아래 행이 띠 위에 온전히 보이고 겹침 0(맨 위는 스크롤로 밀려 Habit15부터 보임). 자동 입력 탓에 습관 이름 하나가 «HHab»로 들어갔다(시험 데이터 · 에뮬레이터 안).
  - 키보드: `10-input-keyboard-banner-folded-{night,day}` — «다 받음» 상태에서 «메모» 칸을 눌러 키보드를 올리면 띠가 접히고 키보드 위 빈 줄 0 · 메모 칸 손에 닿음. `11-input-keyboard-closed-banner-back-{night,day}` — 뒤로 키로 키보드를 내리면(`mInputShown=false`) 띠가 다시 나옴.
  - 띠 없는 입력 화면: `12-input-no-banner-{night,day}`(가짜 관리자 없이 실행 · 에뮬레이터는 확인이 조용히 실패해 띠 없음).
  - 색 고르는 칸 이름표 «색» 위쪽 잘림: 띠가 없는 `12-…`에서도 똑같이 잘린다 · 이 PR은 `AddEditHabitScreen.kt`를 건드리지 않는다 → **이 PR 밖(원래 있던 것)**. main 빌드를 따로 깔아 찍지는 않았다(설치하려면 에뮬레이터 앱 데이터를 지워야 함).
  - 첫 판은 «받기»가 낮 테마에서 옅은 금색 글자라 대비가 낮아(약 2:1) 채운 단추로 바꿨다(`792e863`) — 앱의 «첫 습관 만들기»와 같은 모양.
- [x] 5) **이 head `45ca950`**: `bundleRelease`(R8) 통과(8분 22초) · `verifyReleaseKeeps`: «dex 1개에서 48개 클래스 · 인자 없는 생성자 확인 … Worker 5개 (Context, WorkerParameters) 생성자 확인». AAB 크기: 106(서명) 3,331,268 → 이 가지(미서명) 3,283,204바이트 — META-INF · BUNDLE-METADATA를 빼고 압축 크기로 견주면 2,851,983 → 2,868,987 = **+17,004바이트(약 +0.60%)**, 그중 dex 2,006,392 → 2,023,182 = +16,790(앞 head 3da90ed의 +18,575보다 1,571 작음 · ktx 제거). 매니페스트 추가(앞 head에서 잰 값 · 이후 의존성은 ktx를 빼 줄기만 함) = 라이브러리의 내보내지 않는 `PlayCoreDialogWrapperActivity` 1개와 테마 2개 · **권한 추가 0**.
- [x] 6) draft PR + 이 REPORT.

## 단위 시험 출력 끝 30줄(이 head `45ca950` · 원문 · worktree `feature/inapp-update` · `./gradlew.bat :app:testDebugUnitTest --console=plain`)
```
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:packageDebugUnitTestForUnitTest UP-TO-DATE
> Task :app:processDebugUnitTestManifest UP-TO-DATE
> Task :app:generateDebugUnitTestConfig UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest UP-TO-DATE
> Task :app:kspDebugKotlin
> Task :app:compileDebugKotlin
> Task :app:processDebugJavaRes UP-TO-DATE
> Task :app:compileDebugJavaWithJavac UP-TO-DATE
> Task :app:hiltSyncDebug
> Task :app:hiltAggregateDepsDebug UP-TO-DATE
> Task :app:hiltJavaCompileDebug UP-TO-DATE
> Task :app:bundleDebugClassesToCompileJar
> Task :app:transformDebugClassesWithAsm
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:kspDebugUnitTestKotlin
> Task :app:compileDebugUnitTestKotlin
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:hiltSyncDebugUnitTest
> Task :app:processDebugUnitTestJavaRes UP-TO-DATE
> Task :app:hiltAggregateDepsDebugUnitTest UP-TO-DATE
> Task :app:hiltJavaCompileDebugUnitTest NO-SOURCE
> Task :app:transformDebugUnitTestClassesWithAsm
> Task :app:testDebugUnitTest

OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended

BUILD SUCCESSFUL in 1m 39s
36 actionable tasks: 9 executed, 27 up-to-date
Configuration cache entry reused.
```
결과 XML 합계: tests 182 · failures 0 · errors 0 · skipped 0. `InAppUpdateControllerTest` 15/0.

**182/0과 AAB 크기는 `45ca950` 기준이다.** 그 뒤 LC 3차 게이트 보정(컨트롤러 갈래 2곳 + `MainActivity.onDestroy`)은 대상 시험 `InAppUpdateControllerTest` **17/0**(새 2개)만 다시 돌렸다(LC 지시: 전체 시험 · bundleRelease · 캡처 재실행 0).

### 대상 시험 출력 끝 15줄(`./gradlew.bat :app:testDebugUnitTest --tests "com.example.powerofhabit.update.InAppUpdateControllerTest" --console=plain`)
```
> Task :app:transformDebugClassesWithAsm
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:kspDebugUnitTestKotlin
> Task :app:compileDebugUnitTestKotlin
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:hiltSyncDebugUnitTest
> Task :app:processDebugUnitTestJavaRes UP-TO-DATE
> Task :app:hiltAggregateDepsDebugUnitTest UP-TO-DATE
> Task :app:hiltJavaCompileDebugUnitTest NO-SOURCE
> Task :app:transformDebugUnitTestClassesWithAsm
> Task :app:testDebugUnitTest

BUILD SUCCESSFUL in 2m 4s
36 actionable tasks: 11 executed, 25 up-to-date
Configuration cache entry reused.
```

## 발견
- (게이트 1차 차단 1 · 정정) 첫 head `3da90ed`는 띠가 화면 아래 내용 위에 겹쳐 그려져, 목록을 끝까지 내려도 마지막 행이 띠 밑에 남았다(받는 중 · 다 받은 띠는 닫을 수도 없었다). 앞 REPORT의 «스크롤로 볼 수 있다»는 틀린 말이었다. → `c29d96a`에서 띠를 아래에 자리를 차지하게 바꿨다(MainActivity `Column` = 화면 `weight(1f)` + 띠).
- (게이트 1차 차단 2) «나중에»가 Activity 필드라 회전 · 다크 모드 전환에서 사라졌다 → 프로세스 단위 세션으로.
- «받기» 뒤 Play 창에서 돌아오는 순간 `onResume → check()`가 아직 내려받기 전의 «새 판 있음»을 받아 띠가 «받기»로 되돌아가는 길이 실제로 있었다(`onInfo`가 `pendingInfo`를 다시 채움) → 세션의 `accepted`로 막았다(시험 `returningFromPlayDialog_beforeDownloadStarts_doesNotShowAcceptAgain`).
- 화면 읽기(TalkBack): 알림 영역을 띠 전체가 아니라 제목에만 걸었다 — 상태가 바뀔 때만 읽고, 진행률 숫자가 바뀔 때마다 읽지 않는다.
- 쓰지 않던 `app-update-ktx` 의존성을 뺐다.
- Play 동의 창 자체는 가짜 관리자로는 그려지지 않는다(문서 · javap: 가짜는 «창이 보이는 상태» 값만 바꾼다). 진짜 창 모양은 실기기 확인 몫.
- «다시 시작»의 실제 설치 화면도 가짜로는 그려지지 않는다(`isInstallSplashScreenVisible` = true만 시험에서 확인).
- 에뮬레이터는 `-gpu swiftshader_indirect -no-snapshot-load`로만 부팅됐다(기본 옵션은 이미지 찾은 뒤 멈춤). 앞 창이 깔아 둔 시험용 앱(versionCode 202)은 디버그로 덮어쓸 수 없어 지웠다(에뮬레이터 안 시험 데이터만).
- effort: 세션 기본(올림 0).

## 의도(2차 재게이트 3)
- 다 받은 띠에서 «나중에»를 누르면 이 실행(프로세스)에서는 «다시 시작» 길이 없다. 앱을 다음에 열면 `check()`가 받아 둔 판을 보고 «다시 시작» 띠를 다시 세운다(시험 `downloadedLater_hidesRestartThisProcessOnly`). Play도 받아 둔 판을 앱이 쉬는 동안 스스로 설치할 수 있다.
- 받는 중 띠에 닫기를 두지 않은 까닭: 받기는 Play가 뒤에서 하므로 띠는 진행 표시일 뿐이고 앱 사용을 막지 않는다. 받기가 끝나면 «다 받은» 띠(나중에 있음)로, 실패 · 취소면 사라지거나 새 판 띠로 바뀐다 — 화면 밖에서 실패한 경우도 포함(B 수정).

## 2차 재게이트에서 고친 것 · 관찰
- B(회귀): «받기» 뒤 앱이 화면 밖에 있는 동안 받기가 실패 · 취소되면 «받는 중» 띠가 남았다(`session.accepted`가 `onInfo`를 막음). → 재현 시험을 먼저 커밋(`9fb8c39`) · 고치기 전 코드에서 실패 확인. 첫 수정 `59a5f4e`(installStatus FAILED/CANCELED 검사)는 **같은 줄에서 여전히 실패** — 가짜 관리자의 `downloadFails()`는 리스너에 5(FAILED)를 한 번 알린 직후 상태를 0(UNKNOWN)으로 되돌린다(javap), 그래서 `check()`는 FAILED를 못 본다. 실기기 Play도 같을 수 있다고 보고 `45ca950`에서 «받기 시작(PENDING/DOWNLOADING)을 본 뒤 지금 받는 중도 받음도 아니면 끝난 것»(`session.downloadSeen`)으로 바꿔 새 판 띠로 돌아가게 했다(앞 head와 같은 결과) → 통과.
- (3차 게이트 보정 2 · 닫음) Play가 동의(RESULT_OK) 뒤 받기를 시작하지 않고 UNKNOWN만 돌려주는 경우: 동의 시각을 세션에 두고 **30초(`GIVE_UP_MS`) 안에 Play 소식(PENDING/DOWNLOADING/DOWNLOADED)이 없으면 띠를 내리고 이 실행에서는 다시 묻지 않는다**(다음 실행에서 다시 확인). 예약은 컨트롤러(= Activity) 것이라 `stop()` · `dispose()`(= `onDestroy`)에서 지우고 `start()`에서 남은 시간으로 다시 건다 — 회전으로 새 화면이 열리면 이어받은 동의 시각으로 정리한다. 예약된 일은 리스너를 붙이지 않는다(상태 값만 바꿈). 시험 `consentWithoutNews_dropsBannerAfterGrace_butProgressIsFollowed`(소식 없음 → 유예 뒤 띠 없음 · 소식 있음 → 진행을 따름 · dispose 뒤 예약 없음 · 회전 뒤 정리).
- (3차 게이트 보정 1) `onInfo` 끝 갈래: 받기가 끝났다고 판정했는데 새 판 띠로도 갈 수 없을 때(가용성 바뀜 · 유형 불허) `Downloading`도 Idle로 내린다. 시험 `downloadEnded_andNoUpdateOffered_dropsDownloadingBanner`.
- 키보드: 입력 화면은 `imePadding`으로 키보드 높이 전체를 비우므로, 띠가 자리를 차지한 채면 키보드 위에 띠 높이만큼 빈 줄이 생긴다(검수 추정 · 코드로 확인). → 키보드가 보이는 동안 띠를 접는다(`WindowInsets.isImeVisible`). 캡처 10 · 11로 확인.
- 색 고르는 칸 위 이름표(«색») 위쪽 잘림: 이 PR은 `AddEditHabitScreen.kt`를 건드리지 않는다(`git diff --name-only origin/main`). 띠 없는 캡처 12에서도 같다 → 이 PR 밖.
- 회전 뒤 단언을 `assertEquals(Idle)`로 강화(새 컨트롤러는 진행 소식을 받을 때까지 띠를 비워 둔다).

## 띠 문구 원문(재게이트 · 합쇼체)
| 상태 | 제목 | 본문 | 단추 |
|---|---|---|---|
| 새 판 있음 | 새 버전 | 새 버전이 나왔습니다. | 나중에 · 받기 |
| 받는 중 | 새 버전 받는 중 | N% 받았습니다. (크기 모를 때: 받기를 준비하고 있습니다.) | — |
| 다 받음 | 새 버전 준비 완료 | 다시 시작하면 새 버전이 적용됩니다. | 나중에 · 다시 시작 |

## 다음 몫(이 PR 밖)
- 습관 만들기 화면의 색 고르는 칸 이름표 «색» 위쪽이 잘려 보인다(띠 없는 화면에서도 같음 · `AddEditHabitScreen.kt`).

## LC · 사용자에게 필요한 것
1. 이 기능을 다음 테스터 빌드에 실을지(A4).
2. 데이터 보안 양식: 공식 표에 따르면 업데이트 확인을 위해 기기 메타데이터 · 앱 버전이 Google Play로 간다. 이것을 양식에 «앱이 수집하는 데이터»로 적어야 하는지는 이 문서들만으로는 정해지지 않는다(문서: «개발자 책임»). 권고: 실을 때 Play 콘솔 도움말의 데이터 보안 양식 안내와 한 번 대조한 뒤 정한다(이 창은 양식 항목 이름을 확인하지 않았다). 처리방침 본문 변경 요구는 문서에 없다.
