# 데이터 보안 폼 답안 · 앱 콘텐츠 선언 · 권한 실측 — 습관의 힘 (2026-11)

> 상태: **답안 초안**(2026-11-02, 클라우드 세션 — 콘솔 미반영). 블록 B에서 사용자가 콘솔에 입력한다.
> 기준: **Drive 백업 v1 포함**(LC 10-03 결정). 처리방침 [`docs/privacy/privacy-policy.html`](../privacy/privacy-policy.html), 등록정보 [`LISTING-2026-11.md`](LISTING-2026-11.md)와 문장이 어긋나면 셋을 같이 고친다.
> **갱신 2026-12-02**: §1-2에 «앱 정보 및 성능 › 진단» 줄 추가(인앱 업데이트 #74). 콘솔 대조(12-02 16:3x, 변경 전): 2단계 «수집·공유 = 예 · 전송 중 암호화 = 예», 3단계 «앱 활동 5개 중 1개 선택 · 앱 정보 및 성능 3개 중 0개 · 나머지 0개» — 이 문서의 변경 전 답과 같았다.
> 판정 원칙: Play 정의상 «수집 = 앱이 데이터를 기기 밖으로 전송». 개발자 서버가 없더라도 Drive API로 보내는 것은 기기 밖 전송이므로 **수집 = 예(선택)** 로 보수 답한다.

## 1. 데이터 보안 폼 답안

### 1-1. 개요 문항
| 문항 | 답 | 근거 |
|---|---|---|
| 앱이 필수 사용자 데이터 유형을 수집하거나 공유하나요? | **예** | Drive 백업 시 습관 DB가 기기 밖(사용자 본인 Drive)으로 전송됨 — `backup/GoogleDriveBackupManager.kt`(`backupDatabase`: DB zip → `files().create/update`) |
| 수집한 모든 사용자 데이터가 전송 중에 암호화되나요? | **예** | Drive API 클라이언트가 `https://www.googleapis.com`로만 통신(`NetHttpTransport`, `GoogleDriveBackupManager.kt`). 개발자 서버 통신 없음 |
| 사용자가 데이터 삭제를 요청할 수 있는 방법을 제공하나요? | **예** | 사용자가 직접 삭제: ① 앱에서 습관 삭제 ② Google Drive 웹 → 설정 → 앱 관리 → «습관의 힘» → 옵션 → «숨겨진 앱 데이터 삭제» ③ 앱 삭제 시 기기 데이터 삭제. 처리방침 §4·§6에 같은 경로 |
| 앱에서 계정을 만들 수 있나요? | **아니요**(계정 삭제 URL 해당 없음) | 회원가입·앱 계정 없음. Google 로그인은 Drive `drive.appdata` 권한 승인용(`GoogleDriveBackupManager.kt`)이며 앱 계정을 만들지 않는다 |
| 독립 보안 검토(MASA) | 아니요 | — |

### 1-2. 데이터 유형별
| 데이터 유형(콘솔 분류) | 수집 | 공유 | 일시 처리 | 필수/선택 | 목적 | 근거·메모 |
|---|---|---|---|---|---|---|
| 앱 활동 → **기타 사용자 생성 콘텐츠**(습관·기록·뱃지 DB) | **예** | **아니요** | 아니요 | **선택**(사용자가 Drive 백업을 켤 때만) | **앱 기능**(백업·복원) | 저장 위치 = 사용자 본인 Google 계정 Drive `appDataFolder`(`GoogleDriveBackupManager.kt`). 개발자 접근 불가. 연결된 동안 기록 변경 5초 뒤 자동 백업(`:159-170`) — 처리방침 §4에 명시 |
| 개인 정보 → 이메일 주소 · 이름 · 사용자 ID, 사진 | **아니요** | 아니요 | — | — | — | 로그인은 `DEFAULT_SIGN_IN` + `requestEmail`이라(`GoogleDriveBackupManager.kt`) 이메일과 기본 프로필(이름 · 사진 · ID)을 요청한다. 앱은 그중 이메일만 쓴다. Google 로그인 결과의 이메일을 설정 화면 표시(`GoogleDriveBackupManager.kt` `signedInEmail`)에만 쓰고 앱이 기기 밖으로 보내지 않는다. 백업 zip에도 없다. 로그인 라이브러리가 이 계정 정보를 앱 SharedPreferences `com.google.android.gms.signin`에 두는 것을 확인했다(2026-11-25, 아래 ⚠ · REPORT `TASK-2026-1125-habit-prep-before-user-answers-REPORT.md` §3). ⚠ 판정이 갈릴 수 있음 — 콘솔 도움말이 «Google 로그인으로 받은 이메일»을 수집으로 본다고 하면 «예·선택·앱 기능»으로 바꾼다 |
| 앱 정보 및 성능 → **진단**(2026-12-02 추가 · #74 인앱 업데이트) | **예** | **아니요** | 아니요 | **필수**(사용자가 끌 수 없음) | **앱 기능**(새 버전 확인) | 앱을 열 때 Play 인앱 업데이트 라이브러리(`com.google.android.play:app-update` 2.1.0 · `update/InAppUpdateController.kt`)가 새 버전 확인을 위해 기기 메타데이터 · 앱 버전 등을 Google Play로 보낸다(developer.android.com 인앱 업데이트 개요의 데이터 표: 전송 중 암호화 · 제3자 이전 없음). 도움말 10787469 «라이브러리 · SDK가 기기 밖으로 보내는 데이터도 공개 대상»에 따라 보수적으로 신고(LC 가정 · 사용자 «셋 다 가» 12-02). 칸 선택(진단 vs 기타 앱 성능 데이터)은 공식 문장이 정해 주지 않는다 — 진단으로 둔다 |
| 위치·연락처·사진·건강·금융·메시지·기기 ID·앱 정보와 성능 중 비정상 종료 로그 · 기타 앱 성능 데이터·웹 기록 | 아니요 | 아니요 | — | — | — | 해당 권한·SDK 없음(§4 권한표, `app/build.gradle.kts` 의존성에 분석·광고·크래시 SDK 0) |

### 1-3. «공유 = 아니요»의 근거
- Play 예외: **사용자가 시작한 동작**으로 사용자가 예상하는 곳에 보내는 전송은 공유가 아니다. Drive 백업은 사용자가 버튼으로 켜고, 목적지가 **사용자 본인 계정**이다.
- 파일 내보내기(JSON·CSV): 시스템 파일 선택기/공유 시트에서 사용자가 대상을 고른다(`data/transfer/TransferManager.kt`, `ui/screens/HabitDetailScreen.kt:762-790`) → 앱의 전송이 아니므로 수집·공유 모두 해당 없음.
- 개발자 서버·제3자 SDK로의 전송: 0.

## 2. 앱 콘텐츠 선언표 (콘솔 «앱 콘텐츠»)

| 선언 | 답 | 근거·메모 |
|---|---|---|
| 개인정보처리방침 | GitHub Pages 주소(`docs/privacy/DEPLOY.md` §3에서 200 확인) | 꺾쇠 금지 · 배포 후 200 확인 |
| **광고** | **아니요, 광고 없음** | 광고 SDK 0(`app/build.gradle.kts` 의존성) |
| 광고 ID(AD_ID) | **사용 안 함** | 광고·분석 SDK 0. 릴리스 병합 매니페스트 `AD_ID` **0건**(2026-11-25 21:21 실측 · §4-2) → 콘솔에서 **«아니요»**를 고른다 |
| **앱 액세스** | **모든 기능을 특별한 액세스 없이 이용 가능**(제한 없음) | 로그인 없이 전 기능 사용. Drive 백업은 **아무 Google 계정**으로나 검토 가능하므로 심사용 자격 증명 불필요 |
| 콘텐츠 등급 | IARC 설문 → `LISTING-2026-11.md` §9 | 예상 전체이용가(추정) |
| 타겟층 및 콘텐츠 | 18세 이상 · 아동 관심 유도 아님 | `LISTING-2026-11.md` §10 |
| 데이터 보안 | 이 문서 §1 | |
| **뉴스 앱** | **해당 없음**(뉴스 앱 아님) | |
| **정부 앱** | **해당 없음** | |
| **금융 기능** | **해당 없음**(금융 기능 없음) | 결제·대출·투자 기능 0 |
| **건강** | **해당 없음**(건강 앱 아님) | 건강·의료 데이터·센서 0. 카테고리를 «생산성»으로 두는 이유(`LISTING-2026-11.md` §4) |
| 코로나19 접촉 추적 | 해당 없음(문항이 보이면) | |
| 포그라운드 서비스 권한 | **해당 없음** | 앱 코드에 포그라운드 서비스 0. 릴리스 병합 매니페스트(11-25)에 WorkManager의 `FOREGROUND_SERVICE`만 있고 유형별 권한(`FOREGROUND_SERVICE_*`)은 0건 |
| 정확한 알람 | 선언 대상 아님(추정) | `SCHEDULE_EXACT_ALARM`(사용자 허용형)만 사용. 제한 권한 `USE_EXACT_ALARM`은 쓰지 않음(`AndroidManifest.xml:6`) |

**갱신 2026-11-27(#55)**: 규칙 파일을 매니페스트에 연결하고 로그인 라이브러리 저장소(`com.google.android.gms.signin.xml`)만 OS 백업 · 기기 이전에서 뺐다 — #55가 들어간 빌드부터 새 OS 백업본에는 로그인 정보가 없다(그 전 빌드로 만들어진 백업본에는 남을 수 있다). 습관 DB · 앱 설정은 그대로 백업된다. 아래 문단은 #55 이전 상태 기록이다. 처리방침 §5 «Google 로그인을 했다면 4항의 로그인 정보 포함» 문장 개정은 LC가 사용자에게 보인 뒤 별도 게시.

⚠ **Android 시스템 자동 백업**: `AndroidManifest.xml:11`(11-02 `INTERNET` 추가로 :10→:11) `android:allowBackup="true"`이고 `res/xml/backup_rules.xml`·`data_extraction_rules.xml`은 매니페스트에 연결돼 있지 않다(둘 다 샘플 그대로). 따라서 사용자가 기기 Google 백업을 켜 두면 OS가 앱 DB를 사용자 계정으로 백업한다. 이 경로는 OS·Google이 처리하며 처리방침 §5에 고지했다. Google 로그인 라이브러리의 저장소(SharedPreferences `com.google.android.gms.signin` — 이메일 · 이름 · 사진 주소 · 계정 ID)도 이 OS 백업에 들어갈 수 있다(기기 안 저장소는 연결 해제 시 지워지지만, 이미 만들어진 OS 백업본은 바로 지워지지 않고 재설치 때 복원될 수 있다 — autobackup 문서 «Data is restored whenever the app is installed»). 도움말 10787469에서 OS 자동 백업을 콕 집어 다루는 문장은 찾지 못했고(2026-11-25 curl), «기기 밖으로 보내지 않는 기기 내 처리는 수집이 아니다»는 있지만, «Libraries and SDKs: … user data transmitted off device from your app by libraries and/or SDKs … irrespective of whether data is transmitted to you or a third-party server»도 있어 확정 근거는 아니다(«사용자가 자기 클라우드에 올리면 선언 불필요»는 앱이 접근하지 않는 경우라 이 경로의 주 근거로 쓰지 않는다) → 판정은 §1-2 이메일 행의 ⚠로 열어 두고 답은 바꾸지 않는다(앱 자체 Drive 백업은 이미 «수집 = 예»). 콘솔이 «Google 로그인으로 받은 이메일»을 묻는다면 §1-2 이메일 행의 ⚠대로 «예 · 선택 · 앱 기능».

## 3. 선언과 모순되면 안 되는 문구 (등록정보·처리방침 공통)
| 쓰지 않는다 | 이유 | 대신 |
|---|---|---|
| «어떤 데이터도 수집하지 않습니다» | §1 «수집 = 예(선택)»과 모순 | «개발자 서버로 보내지 않습니다» |
| «완전 오프라인 앱» | Drive 백업·로그인에 네트워크 사용 | «기록은 기기 안에 저장» |
| «Drive 전체에 백업» | 범위는 `drive.appdata`(앱 전용 숨김 공간)뿐 | «본인 Google Drive의 앱 전용 숨김 공간» |
| «암호화 저장» | 기기 DB·백업 zip은 암호화하지 않는다(전송만 HTTPS) | «암호화된 연결(HTTPS)로 전송» |

## 4. 병합 매니페스트 권한 실측표

### 4-1. 측정 방법과 한계
- 이 클라우드 VM은 그래들 빌드를 하지 않는다(HO 규약 6). 의존성 AAR 매니페스트를 직접 열어 보려 했으나 `maven.google.com`·`dl.google.com`이 프록시에서 403/연결 거부(2026-11-02 `curl` 실측) → 클라우드 세션 때는 라이브러리 기여분이 «추정»이었다. **2026-11-25 로컬 릴리스 병합 매니페스트로 실측해 §4-2를 갱신했다.**
- 실측 가능한 것: 앱 소스 매니페스트 선언 4개(11-02 `INTERNET` 추가 뒤), 의존성 선언 줄, 앱 코드의 네트워크 사용.

### 4-2. 표
| 권한 | 출처 | 근거(파일:줄) | 판정 |
|---|---|---|---|
| `RECEIVE_BOOT_COMPLETED` | 앱 선언 | `app/src/main/AndroidManifest.xml:4` · 사용처 `reminder/BootReceiver.kt` | **실측** |
| `POST_NOTIFICATIONS` | 앱 선언 | `AndroidManifest.xml:5` · 런타임 요청 `ui/screens/AddEditHabitScreen.kt` | **실측** |
| `SCHEDULE_EXACT_ALARM` | 앱 선언 | `AndroidManifest.xml:6` · `reminder/HabitReminderManager.kt`의 `scheduleReminder`(`canScheduleExactAlarms` 확인 후 `setExactAndAllowWhileIdle`, 없으면 `setAndAllowWhileIdle`) | **실측** |
| `WAKE_LOCK` | `androidx.work:work-runtime`(Glance 전이 의존) | `app/build.gradle.kts` `glance.appwidget` · `gradle/libs.versions.toml` glance 1.2.0 | **실측**(릴리스 11-25) |
| `ACCESS_NETWORK_STATE` | work-runtime(전이) | 같음 | **실측**(릴리스 11-25) |
| `FOREGROUND_SERVICE` | work-runtime(전이) | 같음 | **실측**(릴리스 11-25) · 유형별 `FOREGROUND_SERVICE_*` 0건 |
| `RECEIVE_BOOT_COMPLETED`(중복 병합) | work-runtime 2.7.1(전이) | 병합 보고서 «MERGED from androidx.work:work-runtime:2.7.1» | **실측**(릴리스 11-25) |
| `com.woodpeckerai.powerofhabit.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`(signature, 자체 정의) | `androidx.core` 1.9+ | `app/build.gradle.kts` `core.ktx` | **실측**(릴리스 11-25) |
| **`INTERNET`** | 앱 선언(명시, 11-02) — `AndroidManifest.xml:7`. play-services-auth 20.7.0(`build.gradle.kts`) · google-api-client-android 2.2.0 · google-api-services-drive가 같은 권한을 더해도 병합 시 중복은 무해 | 앱 코드는 `NetHttpTransport`로 Drive REST 호출(`GoogleDriveBackupManager.kt`) → **필요** | **선언(명시, 11-02)** — 일반 권한(위험 권한 아님)이라 데이터 보안 답 불변 |
| `GET_ACCOUNTS` | play-services-auth | `build.gradle.kts` | **실측 없음**(릴리스 11-25) — `GoogleSignIn` API는 계정 목록 권한이 필요 없고, `GoogleAccountCredential.setSelectedAccount(account.account)`로 계정을 직접 지정(`GoogleDriveBackupManager.kt`) |
| `com.google.android.gms.permission.AD_ID` | (광고 식별자 라이브러리) | 의존성에 `play-services-ads*`·`-measurement` 없음 | **실측 없음**(릴리스 11-25) |

✅ **`INTERNET` 해소(11-02)**: 소스 매니페스트에 명시 선언했다(`AndroidManifest.xml:7`, 클라우드 13건째 PR). 이전에는 저장소 이력 전체에서 `INTERNET` 0건이었고 Drive HTTP 경로는 한 번도 실행된 적이 없었다(WORKLOG 09-05·09-06 blockers). 병합 결과는 2026-11-25 릴리스로 실측했다(아래). 의존성이 바뀌면 §4-3을 다시 돌린다.

**2026-11-25 실측(디버그 병합 매니페스트 · 로컬 빌드)**: 권한 8개 = 앱 선언 4개 + `WAKE_LOCK` · `ACCESS_NETWORK_STATE` · `FOREGROUND_SERVICE` · `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`(위 «추정»과 같음). `AD_ID` **0건** · `GET_ACCOUNTS` 없음 · `FOREGROUND_SERVICE_*` 없음 → 광고 ID «아니요»로 답한다.

**2026-11-25 실측(릴리스 병합 매니페스트 · main `aaecc13` · 21:20 `:app:processReleaseMainManifest` exit 0)**: 릴리스도 같은 권한 8개 · `AD_ID` 0건(`grep -c com.google.android.gms.permission.AD_ID` = 0, 병합·패키지 매니페스트 3개 모두) · `GET_ACCOUNTS` 0건 · `FOREGROUND_SERVICE_*` 0건. **사용자가 고를 답 = 광고 ID «아니요»**(확정). `bundleRelease`(R8)는 이 확인에서 돌리지 않았다 — R8은 매니페스트 권한을 더하지 않는다.

### 4-3. 로컬 확인 명령 (블록 A 직후, Windows Git Bash)
```bash
./gradlew.bat :app:processReleaseMainManifest
```
```bash
grep -rho 'android:name="[a-zA-Z0-9_.]*permission[a-zA-Z0-9_.]*"' $(find app/build/intermediates -path '*release*' -name AndroidManifest.xml | grep -i merged) | sort -u
```
- 권한별로 어느 라이브러리가 더했는지는 `app/build/outputs/logs/manifest-merger-release-report.txt`에서 `uses-permission`을 찾으면 나온다.
- 결과로 §4-2 «추정» 칸을 «실측»으로 바꿔 커밋한다.
