import java.util.Properties
import java.io.ByteArrayOutputStream
import java.io.FileInputStream
import javax.inject.Inject
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import org.gradle.process.ExecOperations
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.hilt.android)
  alias(libs.plugins.ksp)
  alias(libs.plugins.play.publisher)
}

// ---------------------------------------------------------------------------
// 버전 (release 변형에만 적용, debug는 고정값이라 커밋마다 구성 캐시가 깨지지 않는다)
//   versionCode = origin/main 커밋 수(스쿼시 머지 1 PR = +1) — -PversionCode=N 으로 덮어쓰기.
//   git이 없거나 값이 숫자가 아니면 조용히 1로 떨어지지 않고 빌드를 실패시킨다.
//   Play 업로드 시에는 GPP resolutionStrategy=AUTO가 스토어 최대값+1로 다시 맞춘다.
// ---------------------------------------------------------------------------
// 구성 캐시 규칙: 아래 Provider 람다들은 스크립트 멤버를 캡처하면 안 된다(리터럴만 사용). 버전 접두 "1.0"은 두 곳에 리터럴로 적는다.
abstract class MainCommitCountSource : ValueSource<Int, MainCommitCountSource.Params> {
    interface Params : ValueSourceParameters { val override: Property<String> }
    @get:Inject abstract val execOperations: ExecOperations
    override fun obtain(): Int {
        val override = parameters.override.orNull
        if (override != null) {
            return override.trim().toIntOrNull() ?: throw GradleException("-PversionCode 는 정수여야 합니다: '$override'")
        }
        val out = ByteArrayOutputStream()
        execOperations.exec {
            commandLine("git", "rev-list", "--count", "origin/main")
            standardOutput = out
            isIgnoreExitValue = true
        }
        return out.toString().trim().toIntOrNull()
            ?: throw GradleException("versionCode 를 계산할 수 없습니다 (git rev-list --count origin/main 실패). -PversionCode=N 으로 지정하세요.")
    }
}
val releaseVersionCode: Provider<Int> = providers.of(MainCommitCountSource::class) {
    parameters.override.set(providers.gradleProperty("versionCode"))
}
val releaseVersionName: Provider<String> = releaseVersionCode.map { "1.0.$it" }

// ---------------------------------------------------------------------------
// 릴리스 서명: 루트 keystore.properties(gitignore) 또는 환경변수 POH_*. 네 값이 모두 있어야 서명한다.
// 일부만 있으면 어떤 값이 빠졌는지 알려주며 실패한다. 전부 없으면 미서명 빌드(R8 검증용)이고 publish 태스크는 실패한다.
// 생성 절차는 docs/RELEASE.md 참조.
// ---------------------------------------------------------------------------
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}
fun signing(key: String, env: String): String? =
    keystoreProps.getProperty(key)?.takeIf { it.isNotBlank() } ?: System.getenv(env)?.takeIf { it.isNotBlank() }
val signingValues = mapOf(
    "storeFile" to signing("storeFile", "POH_STORE_FILE"),
    "storePassword" to signing("storePassword", "POH_STORE_PASSWORD"),
    "keyAlias" to signing("keyAlias", "POH_KEY_ALIAS"),
    "keyPassword" to signing("keyPassword", "POH_KEY_PASSWORD")
)
val missingSigning = signingValues.filterValues { it == null }.keys
val hasReleaseSigning = missingSigning.isEmpty()
if (missingSigning.size in 1..3) {
    throw GradleException("릴리스 서명 설정이 불완전합니다. 빠진 값: $missingSigning (keystore.properties 또는 POH_* 환경변수)")
}

android {
    // namespace(R 클래스·코드 패키지)는 그대로 두고 applicationId(스토어 식별자)만 브랜드로 바꿨다.
    namespace = "com.example.powerofhabit"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.woodpeckerai.powerofhabit"
        minSdk = 24
        targetSdk = 37
        // debug 기본값. release는 아래 androidComponents.onVariants 에서 git 기반 값으로 덮어쓴다.
        versionCode = 1
        versionName = "1.0-dev"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(signingValues.getValue("storeFile")!!)
                storePassword = signingValues.getValue("storePassword")
                keyAlias = signingValues.getValue("keyAlias")
                keyPassword = signingValues.getValue("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
      compose = true
      aidl = false
      buildConfig = false
      shaders = false
    }

    packaging {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
      }
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
            isIncludeAndroidResources = true // Robolectric
        }
    }
}

kotlin {
    jvmToolchain(17)
}

// Robolectric이 java.io.tmpdir 아래 robolectric-nativeruntime*(수십 ~ 수백 MB) · robolectric-<시험>* 폴더를 풀고,
// Windows에선 DLL이 잡혀 있어 JVM 안 deleteOnExit가 못 지운다 → 실행마다 %TEMP%에 쌓였다.
// 시험 JVM의 tmpdir을 작업마다 전용 폴더로 돌리고, JVM이 끝난 뒤(doLast · 잠금 풀림) 그 폴더만 지운다.
// 폴더는 build 아래가 아니라 %TEMP% 아래 짧은 이름이다: Robolectric 시험 폴더(시험 이름 + 19자리 수) · dataDir · DB 이름이
// 붙으면 그 꼬리만 170자라, build 아래(worktree 깊이 75자 + build 경로)에 두면 Windows 260자를 넘어 SQLITE_CANTOPEN이 난다
// (12-13 실측: build/tmp/test-jvm-tmp 아래 263 ~ 290자 · 시험 5건 실패 · 첫이름 #322의 build/jt/<변형>도 worktree에서 260자).
// %TEMP%\poh-<체크아웃 경로 해시>-<변형> = 체크아웃마다 따로(다른 창 · 다른 worktree와 안 겹침) · 깊이와 무관하게 223자.
// %TEMP%의 다른 폴더는 건드리지 않는다. 경로는 @Internal이라 빌드 캐시 키에 안 들어간다.
val testTmpRoot = providers.systemProperty("java.io.tmpdir").get()
val testTmpKey = Integer.toHexString(rootProject.projectDir.absolutePath.hashCode())
tasks.withType<Test>().configureEach {
    val testTmp = File(testTmpRoot, "poh-$testTmpKey-" + name.removePrefix("test").removeSuffix("UnitTest"))
    jvmArgumentProviders.add(TestTmpDirArg(testTmp))
    doFirst { testTmp.deleteRecursively(); testTmp.mkdirs() }
    doLast { if (!testTmp.deleteRecursively()) logger.warn("시험 tmpdir 일부를 지우지 못함: $testTmp") }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.outputs.forEach { output ->
            output.versionCode.set(releaseVersionCode)
            output.versionName.set(releaseVersionName)
        }
    }
}

// 업로드(외부 효과)는 반드시 서명된 산출물이어야 한다 — 미서명이면 R8 빌드를 시작하기 전에 실패시킨다.
gradle.taskGraph.whenReady {
    val wantsPublish = allTasks.any { it.project == project && it.name.startsWith("publish") }
    val requireSigning = wantsPublish || providers.gradleProperty("requireSigning").isPresent
    if (requireSigning && !hasReleaseSigning) {
        throw GradleException("릴리스 서명이 설정되지 않았습니다. keystore.properties 또는 POH_* 환경변수를 준비하세요 (docs/RELEASE.md §0-1).")
    }
    val buildsSignedBundle = hasReleaseSigning && allTasks.any { it.project == project && it.name == "bundleRelease" }
    if ((requireSigning || buildsSignedBundle) && file("src/main/java/com/example/powerofhabit/ui/legal/PrivacyPolicy.kt").readText().contains("const val URL = \"\"")) {
        throw GradleException("앱 안 개인정보처리방침 주소가 비어 있습니다. PrivacyPolicy.URL을 채운 뒤 업로드용 빌드를 만드세요 (docs/privacy/DEPLOY.md).")
    }
}

// ---------------------------------------------------------------------------
// Play 내부 테스트 업로드 (Gradle Play Publisher). 서비스 계정 JSON은 루트 play-service-account.json(gitignore).
//   ./gradlew.bat publishReleaseBundle   → 내부 테스트 트랙에 AAB 업로드
// 파일이 없으면 publish 태스크만 실패하고 일반 빌드는 영향 없다.
// ---------------------------------------------------------------------------
play {
    val credentials = rootProject.file("play-service-account.json")
    if (credentials.exists()) serviceAccountCredentials.set(credentials)
    track.set("internal")
    defaultToAppBundles.set(true)
    // 스토어에 이미 있는 최대 versionCode + 1 로 맞춰 "already used" 거절을 막는다.
    resolutionStrategy.set(com.github.triplet.gradle.androidpublisher.ResolutionStrategy.AUTO)
}

dependencies {
  coreLibraryDesugaring(libs.desugar.jdk.libs)
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.core)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation("org.mockito:mockito-core:5.8.0")
  // 실제 액티비티·화면을 JVM에서 돌리는 한 바퀴 시험과 스크린샷(에뮬레이터 없음)
  testImplementation(libs.robolectric)
  testImplementation(composeBom)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.test.core)
  testImplementation(libs.androidx.test.ext.junit)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Home screen widgets (Glance)
  implementation(libs.androidx.glance.appwidget)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // 인앱 업데이트(유연한 흐름) — 새 판이 있으면 앱 안에서 알림 · 진행 · 다시 시작
  implementation(libs.play.app.update)

  // JSON 내보내기/가져오기 (data/transfer)
  implementation(libs.kotlinx.serialization.json)

  // Room
  implementation(libs.room.runtime)
  implementation(libs.room.ktx)
  ksp(libs.room.compiler)

  // Hilt
  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  implementation(libs.hilt.navigation.compose)

  // Google Play Services Auth & API client for Drive
  implementation("com.google.android.gms:play-services-auth:20.7.0")
  implementation("com.google.apis:google-api-services-drive:v3-rev20230822-2.0.0") {
      exclude(group = "org.apache.httpcomponents")
  }
  implementation("com.google.api-client:google-api-client-android:2.2.0") {
      exclude(group = "org.apache.httpcomponents")
  }
}

// ---------------------------------------------------------------------------
// (옵트인) 빌드 산출물을 Google Drive 동기화 폴더로 복사. local.properties에
//   google.drive.apk.dir=<경로>
// 가 있을 때만 동작한다. 실기기 확인은 adb install 또는 Play 내부 테스트를 우선한다.
// ---------------------------------------------------------------------------
tasks.register("copyApkToGoogleDrive") {
    val buildDir = layout.buildDirectory
    val localPropertiesFile = rootProject.file("local.properties")
    val releaseLabel = releaseVersionName
    doLast {
        val versionLabel = runCatching { releaseLabel.get() }.getOrDefault("1.0-dev")
        val localProperties = Properties()
        if (localPropertiesFile.exists()) {
            FileInputStream(localPropertiesFile).use { stream ->
                localProperties.load(stream)
            }
        }
        val customPath = localProperties.getProperty("google.drive.apk.dir") as? String
        if (customPath.isNullOrBlank()) {
            return@doLast // 옵트인 아님 — 조용히 건너뜀
        }
        val destDir = File(customPath)
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Seoul")
        }.format(Date())
        try {
            if (destDir.exists() || destDir.mkdirs()) {
                val apkFile = buildDir.file("outputs/apk/debug/app-debug.apk").get().asFile
                if (apkFile.exists()) {
                    val targetName = "power-of-habit-v${versionLabel}_${timestamp}-debug.apk"
                    apkFile.copyTo(File(destDir, targetName), overwrite = true)
                    println("APK copied to Google Drive: ${destDir.absolutePath}/$targetName")
                }
                // 서명 여부에 따라 이름이 다르다: app-release.apk(서명) / app-release-unsigned.apk(미서명)
                val releaseApk = listOf("app-release.apk", "app-release-unsigned.apk")
                    .map { buildDir.file("outputs/apk/release/$it").get().asFile }
                    .firstOrNull { it.exists() }
                if (releaseApk != null) {
                    val suffix = if (releaseApk.name.contains("unsigned")) "release-unsigned" else "release"
                    val targetName = "power-of-habit-v${versionLabel}_${timestamp}-$suffix.apk"
                    releaseApk.copyTo(File(destDir, targetName), overwrite = true)
                    println("Release APK copied to Google Drive: ${destDir.absolutePath}/$targetName")
                }
            } else {
                println("Google Drive directory not accessible: ${destDir.absolutePath}")
            }
        } catch (e: Exception) {
            println("Failed to copy APK to Google Drive: ${e.message}")
        }
    }
}

tasks.matching { it.name == "assembleDebug" || it.name == "assembleRelease" }.all {
    finalizedBy("copyApkToGoogleDrive")
}

// ---------------------------------------------------------------------------
// 재발 방지(2026-12-01 위젯 로딩 멈춤): 릴리스 R8 뒤에 «이름으로 만들어지는 클래스»가 결과물에 살아 있는지 확인한다.
// WorkManager InputMerger · Glance ActionCallback · Manifest 구성요소(액티비티 · 리시버 · 서비스 · 프로바이더)는
// 클래스 이름 → 인자 없는 생성자로 만들어진다. 생성자가 지워지면 기기에서 위젯이 로딩 고리에서 멈추거나 탭이
// 무시된다(디버그 빌드 · 단위 시험으로는 보이지 않는다).
// 판정 근거 = R8이 실제로 내놓은 dex(2026-12-01 밤 보강). 예전에는 -printseeds 목록을 읽었는데 seeds는 «keep 규칙에
// 걸렸다»는 기록일 뿐, 결과물에 그 생성자가 있다는 증거가 아니다. 그래서 R8 출력 dex를 build-tools `dexdump`로 읽는다.
// Manifest 구성요소는 손 목록 대신 패키징되는 Manifest에서 직접 뽑는다 — Glance 내부 액티비티(ActionTrampolineActivity ·
// InvisibleActionTrampolineActivity) · 업데이트 뒤 위젯을 다시 그리는 MyPackageReplacedReceiver까지 빠짐없이 들어간다.
// ---------------------------------------------------------------------------
val releaseR8DexDir = layout.buildDirectory.dir("intermediates/dex/release/minifyReleaseWithR8")
val releasePackagedManifest = layout.buildDirectory.file(
    "intermediates/packaged_manifests/release/processReleaseManifestForPackage/AndroidManifest.xml"
)
// Manifest 밖에서 이름으로 만들어지는 클래스(손 목록) — 인자 없는 생성자
val requiredReleaseNoArgCtorsExtra = listOf(
    "androidx.work.OverwritingInputMerger",
    "com.example.powerofhabit.widget.ToggleCheckAction",
    // Room은 데이터베이스 구현을 «이름 + _Impl»로 찾아 인자 없는 생성자로 만든다
    "com.example.powerofhabit.data.local.AppDatabase_Impl"
)
val dexdumpExe = androidComponents.sdkComponents.sdkDirectory.map { sdk ->
    sdk.asFile.resolve("build-tools/${android.buildToolsVersion}")
        .resolve(if (System.getProperty("os.name").startsWith("Windows")) "dexdump.exe" else "dexdump")
}
val verifyReleaseKeeps = tasks.register("verifyReleaseKeeps") {
    description = "R8 결과 dex에 이름으로 만들어지는 클래스와 그 생성자가 남았는지 확인(dexdump)"
    val dexDir = releaseR8DexDir.get().asFile
    val manifestFile = releasePackagedManifest.get().asFile
    val dexdump = dexdumpExe.get()
    val extra = requiredReleaseNoArgCtorsExtra
    val namespaceName = android.namespace ?: ""
    fun listProp(n: String) = (project.findProperty(n) as String?).orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
    val dropCtors = listProp("verifyReleaseKeeps.dropCtors")
    val dropClasses = listProp("verifyReleaseKeeps.dropClasses")
    // 출력이 없는 태스크라 UP-TO-DATE가 되지 않는다 — 불릴 때마다 돈다.
    // 순서: R8 · 패키징 Manifest 뒤. 결과물을 만드는 쪽(packageRelease · bundle)이 이 태스크에 의존한다(아래).
    dependsOn("minifyReleaseWithR8", "processReleaseManifestForPackage")
    doLast {
        if (!dexdump.exists()) throw GradleException("dexdump가 없습니다: $dexdump (build-tools 설치 확인)")
        if (!manifestFile.exists()) throw GradleException("패키징 Manifest가 없습니다: $manifestFile")
        val dexFiles = dexDir.walkTopDown().filter { it.isFile && it.name.endsWith(".dex") }.sortedBy { it.path }.toList()
        if (dexFiles.isEmpty()) throw GradleException("R8 결과 dex가 없습니다: $dexDir")

        // 1) Manifest에서 이름으로 만들어지는 것: 구성요소(activity-alias 제외) · <application name · appComponentFactory>
        //    · androidx.startup Initializer(InitializationProvider 아래 meta-data, value = "androidx.startup")
        val androidNs = "http://schemas.android.com/apk/res/android"
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }.newDocumentBuilder().parse(manifestFile)
        fun full(raw: String) = if (raw.startsWith(".")) namespaceName + raw else raw
        val components = sortedSetOf<String>()
        for (tag in listOf("activity", "receiver", "service", "provider")) {
            val nodes = doc.getElementsByTagName(tag)
            for (i in 0 until nodes.length) {
                val raw = (nodes.item(i) as org.w3c.dom.Element).getAttributeNS(androidNs, "name")
                if (raw.isNotBlank()) components += full(raw)
            }
        }
        val appLevel = sortedSetOf<String>()
        (doc.getElementsByTagName("application").item(0) as? org.w3c.dom.Element)?.let { app ->
            for (attr in listOf("name", "appComponentFactory")) {
                val raw = app.getAttributeNS(androidNs, attr)
                if (raw.isNotBlank()) appLevel += full(raw)
            }
        }
        val initializers = sortedSetOf<String>()
        val metas = doc.getElementsByTagName("meta-data")
        for (i in 0 until metas.length) {
            val el = metas.item(i) as org.w3c.dom.Element
            if (el.getAttributeNS(androidNs, "value") == "androidx.startup") initializers += full(el.getAttributeNS(androidNs, "name"))
        }
        // Manifest에서 아무것도 못 뽑으면(경로 · 형식이 바뀐 것) 손 목록만으로 통과하지 않는다
        if (components.isEmpty()) throw GradleException("패키징 Manifest에서 구성요소를 0개 뽑았습니다 — 검사 근거가 비었습니다: $manifestFile")

        // 2) dex: 클래스별 생성자(서명 → public 여부) · 상위 클래스 · abstract 여부
        val ctors = HashMap<String, HashMap<String, Boolean>>()
        val allClasses = HashSet<String>() // 생성자 유무와 상관없이 dex에 든 모든 클래스
        val superOf = HashMap<String, String>()
        val abstractClasses = HashSet<String>()
        val nameRe = Regex("""^name\s*:\s*'(.*)'$""")
        val typeRe = Regex("""^type\s*:\s*'(.*)'$""")
        fun cls(desc: String) = desc.substringAfter("'L").substringBefore(";'").replace('/', '.')
        for (dex in dexFiles) {
            val proc = ProcessBuilder(dexdump.absolutePath, dex.absolutePath).redirectErrorStream(true).start()
            var current: String? = null
            var inClassHeader = false
            var state = 0 // 0 평소 · 1 <init> 이름 봄 · 2 타입 봄(다음 access 줄 대기)
            var sig = ""
            proc.inputStream.bufferedReader().forEachLine { raw ->
                val line = raw.trim()
                when {
                    line.startsWith("Class descriptor") -> { current = cls(line).also { allClasses += it }; inClassHeader = true; state = 0 }
                    inClassHeader && line.startsWith("Access flags") -> {
                        if (line.contains("ABSTRACT") || line.contains("INTERFACE")) current?.let { abstractClasses += it }
                    }
                    inClassHeader && line.startsWith("Superclass") -> { current?.let { superOf[it] = cls(line) }; inClassHeader = false }
                    nameRe.matches(line) -> state = if (nameRe.find(line)!!.groupValues[1] == "<init>") 1 else 0
                    state == 1 && typeRe.matches(line) -> { sig = typeRe.find(line)!!.groupValues[1]; state = 2 }
                    state == 2 && line.startsWith("access") -> {
                        current?.let { c ->
                            val m = ctors.getOrPut(c) { HashMap() }
                            m[sig] = (m[sig] ?: false) || line.contains("PUBLIC")
                        }
                        state = 0
                    }
                }
            }
            if (proc.waitFor() != 0) throw GradleException("dexdump 실패: $dex")
        }

        // 고장 주입(검사가 실제로 잡는지 증명용 · 평소 빌드에서는 비어 있다): R8이 생성자만 지운 꼴 · 클래스째 지운 꼴을 흉내 낸다.
        //   -PverifyReleaseKeeps.dropCtors=a.B,c.D  → 그 클래스의 생성자 전부를 없는 것으로 본다
        //   -PverifyReleaseKeeps.dropClasses=a.B    → 그 클래스를 dex에 없는 것으로 본다
        for (c in dropCtors) ctors.remove(c)
        for (c in dropClasses) { ctors.remove(c); allClasses.remove(c); superOf.remove(c) }
        if (dropCtors.isNotEmpty() || dropClasses.isNotEmpty())
            logger.quiet("verifyReleaseKeeps: 고장 주입 — 생성자 제거 $dropCtors · 클래스 제거 $dropClasses")

        // 3) 판정
        val noArgRequired = (components + appLevel + initializers + extra).toSortedSet()
        val missing = noArgRequired.filterNot { ctors[it]?.containsKey("()V") == true }
        val notPublic = (components + appLevel).filter { ctors[it]?.get("()V") == false }
        // WorkManager 기본 WorkerFactory는 Worker를 이름 → (Context, WorkerParameters) 생성자로 만든다(Glance SessionWorker 등).
        // 이 앱에는 Hilt Worker가 없어, dex 안의 구체 ListenableWorker 하위 클래스 전부에 이 생성자가 있어야 한다.
        fun isWorker(c: String): Boolean {
            var k: String? = superOf[c]
            var guard = 0
            while (k != null && guard++ < 50) {
                if (k == "androidx.work.ListenableWorker") return true
                k = superOf[k]
            }
            return false
        }
        val workerSig = "(Landroid/content/Context;Landroidx/work/WorkerParameters;)V"
        // 후보는 dex의 «모든» 클래스에서 고른다 — 생성자가 하나도 없는(R8이 생성자만 지운) Worker도 후보에 들어 실패로 잡힌다.
        val workers = allClasses.filter { it !in abstractClasses && isWorker(it) }.sorted()
        val badWorkers = workers.filterNot { ctors[it]?.containsKey(workerSig) == true }
        // Worker를 0개로 잡았거나 Glance가 반드시 쓰는 SessionWorker가 없으면 판정 근거가 빈 것이다
        val requiredWorker = "androidx.glance.session.SessionWorker"
        val workerGap = buildList {
            if (workers.isEmpty()) add("dex에서 Worker를 0개 잡았습니다(상위 클래스 추적 · dexdump 형식 확인)")
            if (requiredWorker !in workers) add("$requiredWorker 가 dex의 Worker 목록에 없습니다")
        }
        if (missing.isNotEmpty() || notPublic.isNotEmpty() || badWorkers.isNotEmpty() || workerGap.isNotEmpty()) {
            throw GradleException(
                "R8 결과 dex 검사 실패 — 위젯이 로딩에서 멈추거나 탭이 무시됩니다 (proguard-rules.pro keep 규칙 확인)\n" +
                    "  클래스(원래 이름) 또는 인자 없는 생성자 없음: $missing\n" +
                    "  생성자가 public이 아닌 Manifest 구성요소: $notPublic\n" +
                    "  (Context, WorkerParameters) 생성자가 없는 Worker: $badWorkers\n" +
                    "  Worker 근거: $workerGap"
            )
        }
        // 고장 주입이 하나라도 켜진 실행은 판정이 통과해도 끝에서 반드시 실패한다(재게이트 관찰 A · 2026-12-02):
        // 사슬 중간 상위 클래스를 빼면 Worker 후보에서 사라져 «통과»할 수 있으므로, 주입 실행의 통과는 근거가 될 수 없다.
        if (dropCtors.isNotEmpty() || dropClasses.isNotEmpty()) {
            throw GradleException(
                "verifyReleaseKeeps: 고장 주입이 켜진 실행입니다(생성자 제거 $dropCtors · 클래스 제거 $dropClasses) — " +
                    "검사가 위 주입을 실패로 잡지 못했습니다. 주입 실행은 통과로 끝나지 않습니다."
            )
        }
        // quiet 수준 — scripts/sign-release.sh의 -q 빌드 로그에도 통과 줄이 남는다
        logger.quiet(
            "verifyReleaseKeeps: dex ${dexFiles.size}개에서 ${noArgRequired.size}개 클래스 · 인자 없는 생성자 확인 " +
                "(Manifest 구성요소 ${components.size} + application ${appLevel.size} + startup ${initializers.size} + 손 목록 ${extra.size}) · " +
                "Worker ${workers.size}개 (Context, WorkerParameters) 생성자 확인 $workers"
        )
    }
}
tasks.matching { it.name == "minifyReleaseWithR8" }.all {
    // 지난 실행의 dex가 남아 검사를 속이지 않게 R8이 실제로 돌 때 출력 폴더를 먼저 비운다(UP-TO-DATE면 그대로가 맞는 결과물).
    val staleDex = releaseR8DexDir.get().asFile
    doFirst { staleDex.deleteRecursively() }
}
// 결과물을 만드는 쪽이 검사에 의존한다 — R8이 UP-TO-DATE · FROM-CACHE여도, 검사가 실패한 직후 다시 쳐도 검사가 돈다.
// (예전 finalizedBy는 R8이 일을 하지 않으면 건너뛰어질 수 있었다.) APK = packageRelease · AAB = signReleaseBundle 경로.
val releaseOutputTasks = setOf("packageRelease", "signReleaseBundle", "packageReleaseBundle")
tasks.matching { it.name in releaseOutputTasks }.all {
    dependsOn(verifyReleaseKeeps)
}
// AGP가 위 태스크 이름을 바꾸면 dependsOn이 아무 데도 걸리지 않아 검사가 조용히 꺼진다 — R8이 도는 빌드에 검사가 없으면 멈춘다.
gradle.taskGraph.whenReady {
    val names = allTasks.filter { it.project.path == ":app" }.map { it.name }.toSet()
    if ("minifyReleaseWithR8" in names && "verifyReleaseKeeps" !in names) {
        throw GradleException(
            "minifyReleaseWithR8이 실행 그래프에 있는데 verifyReleaseKeeps가 없습니다 — " +
                "결과물 태스크 이름($releaseOutputTasks)이 바뀌었는지 확인하세요"
        )
    }
}

// 시험 JVM tmpdir 인자(위 tasks.withType<Test> 참고). 람다가 아니라 클래스여야 Gradle이 캐시를 끄지 않는다.
class TestTmpDirArg(@get:Internal val dir: File) : CommandLineArgumentProvider {
    override fun asArguments(): Iterable<String> = listOf("-Djava.io.tmpdir=${dir.absolutePath}")
}
