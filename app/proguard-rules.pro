# ---------------------------------------------------------------------------
# R8 규칙 (release: minify + shrinkResources). Room·Hilt·Compose·Glance는 라이브러리 consumer 규칙으로 충분하다.
# 여기에는 리플렉션/직렬화로 클래스 이름이나 멤버가 살아 있어야 하는 것만 적는다.
# ---------------------------------------------------------------------------

# --- Navigation3 NavKey ---
# kotlinx.serialization 규칙은 라이브러리 consumer 규칙(-if @Serializable 가드)으로 충분하므로 여기 복사하지 않는다.
# NavKey는 클래스 이름으로 다형 직렬화되어 saved state에 들어간다 — 이름 유지
-keepnames class * implements androidx.navigation3.runtime.NavKey

# --- WorkManager InputMerger (홈 위젯 로딩 멈춤 수리 · 2026-12-01) ---
# Glance 1.2.0은 위젯 그리기를 WorkManager 작업으로 돌리고, WorkManager는 InputMerger를 클래스 이름으로 찾아
# 인자 없는 생성자로 만든다(Class.newInstance). 끌려오는 work-runtime 2.7.1의 consumer 규칙은
# `-keep class * extends androidx.work.InputMerger`(멤버 지정 없음)뿐이라, R8 full mode(AGP 8+ 기본)에서는
# 생성자가 지워져 «Could not create Input Merger androidx.work.OverwritingInputMerger» → 위젯이 로딩 고리에서 멈춘다.
-keep class * extends androidx.work.InputMerger { public <init>(); }

# --- Glance ActionCallback (같은 날 · 같은 까닭) ---
# actionRunCallback<T>()는 클래스 이름을 인텐트에 실어 보내고, 탭 때 getDeclaredConstructor()로 만든다.
# 규칙이 없으면 R8이 생성자를 지워 «NoSuchMethodException: ToggleCheckAction.<init> []» → 체크 탭이 조용히 무시된다.
-keep class * implements androidx.glance.appwidget.action.ActionCallback { <init>(); }

# --- Google API client / Drive (GenericJson 리플렉션) ---
-keepclassmembers class * extends com.google.api.client.json.GenericJson { *; }
-keepclassmembers class * extends com.google.api.client.util.GenericData { *; }
-keep class com.google.api.services.drive.model.** { *; }
-keep class com.google.api.client.googleapis.json.** { *; }
-dontwarn org.apache.http.**
-dontwarn javax.naming.**
-dontwarn com.google.api.client.extensions.**
-dontwarn org.ietf.jgss.**
-dontwarn org.joda.time.**

# --- 진단용: 크래시 스택의 줄 번호 보존 (mapping.txt와 함께 Play에 업로드) ---
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- 재발 방지: R8이 남긴 클래스 · 멤버 목록. verifyReleaseKeeps 태스크가 읽는다(app/build.gradle.kts) ---
-printseeds build/outputs/r8/release-seeds.txt
