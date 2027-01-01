import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val smokeClass = "com.iqraa.app.ReleaseSmokeInstrumentedTest"
val smokeFilter = providers.gradleProperty("android.testInstrumentationRunnerArguments.class")

android {
    namespace = "com.iqraa.tasmee"   // §4: dev placeholder; Play release blocker — Mo must supply final id (§18)
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        // V-048: Hilt test runner — @BindValue tests (ReaderErrorState…) replace bindings
        // under HiltTestApplication; non-Hilt tests are unaffected (same classpath).
        testInstrumentationRunner = "com.iqraa.app.IqraaTestRunner"
        applicationId = "com.iqraa.tasmee"
        // D-012/D-013: 26 → 27. Measured floor (V-016): the pinned onnxruntime
        // libonnxruntime.so carries .note.android.ident api_level 0x1b (27). Loading it on
        // API 26 is undefined. CI asserts minSdk >= max(api_level) over every shipped .so.
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    // §4 + D-013: RELEASE ships arm64-v8a only. The DEBUG source set additionally carries the
    // x86_64 pair (app/src/debug/jniLibs, fetched by scripts/fetch_native.py, git-ignored,
    // SHA-pinned) so the CI emulator (x86_64 image) can System.loadLibrary it. The excludes
    // below are scoped to RELEASE builds only; debug APK = arm64 + x86_64.
    packaging {
        jniLibs {
            excludes += listOf(
                "lib/armeabi-v7a/**",
                "lib/x86/**",
            )
        }
    }
    // Release-only x86_64 strip (D-013): packaging{} is variant-global in the AGP 9 DSL, so
    // the strip is expressed per-variant through androidComponents' packaging extension
    // (fallback: the CI ABI check fails the build if release ever ships x86_64).
    androidComponents {
        onVariants(selector().withBuildType("release")) { variant ->
            variant.packaging.jniLibs.excludes.add("lib/x86_64/**")
        }
    }

    // T10/Phase-4: release signing reads a git-ignored properties file OR env vars — a
    // keystore is NEVER committed. CI builds unsigned release artifacts unless the secrets
    // are injected; local signed builds: scripts/signing/release-signing.properties
    // (template committed, real file git-ignored). Env var names for Mo:
    //   IQRAA_KEYSTORE_PATH, IQRAA_KEYSTORE_PASSWORD, IQRAA_KEY_ALIAS, IQRAA_KEY_PASSWORD
    val keystorePath = System.getenv("IQRAA_KEYSTORE_PATH")
    val keystorePassword = System.getenv("IQRAA_KEYSTORE_PASSWORD")
    val keyAlias = System.getenv("IQRAA_KEY_ALIAS")
    val keyPassword = System.getenv("IQRAA_KEY_PASSWORD")

    buildTypes {
        release {
            // Full R8 minification requires more RAM than the 4 GB sandbox allows
            // (kernel OOM-killed the daemon during minifyReleaseWithR8; evidence in
            // docs/VERIFICATION.md). CI (ubuntu-latest) runs with minify on.
            // Locally pass -PsandboxNoMinify to skip R8 for a smoke release build.
            isMinifyEnabled = !project.hasProperty("sandboxNoMinify")
            isShrinkResources = !project.hasProperty("sandboxNoMinify")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (keystorePath != null && keystorePassword != null && keyAlias != null && keyPassword != null) {
                signingConfig = signingConfigs.create("releaseFromEnv") {
                    storeFile = file(keystorePath)
                    storePassword = keystorePassword
                    this.keyAlias = keyAlias
                    this.keyPassword = keyPassword
                }
            }
        }
        // T10 (V-045): releaseSmoke proves the R8-KEPT build decodes on device — inherits
        // release EXACTLY (minify + shrink + the SAME proguard files) but is debug-signed
        // so the emulator can install it. connectedReleaseSmokeAndroidTest runs a minimal
        // decode assertion on the committed 54:10 fixture; if R8 strips a JNI entry point
        // or a serialization shape the recognizer needs, this fails LOUDLY. Never disable
        // minify to make it pass — fix the keep rules.
        create("releaseSmoke") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            signingConfig = signingConfigs.getByName("debug")
            // V-045: the androidTest APK's R8 pass reads testProguardFiles (proguardFiles
            // only feed the APP apk — run 45368930517 proved the app-side file did not
            // reach it). AGP 9 exposes a val MutableList<File> — elements must be Files
            // (run 45369846137: 'val cannot be reassigned' on the String +=).
            testProguardFiles += file("smoke-test-proguard.pro")
            proguardFiles("smoke-runner.pro")
        }
    }

    // releaseSmoke inherits release settings, not debug's native source set. The CI
    // emulator needs the same pinned x86_64 recognizer libraries as debug. Only
    // connected tests use them. Phone kits and the shipping release stay unchanged.
    if (smokeFilter.orNull == smokeClass) {
        sourceSets.getByName("releaseSmoke").jniLibs.srcDir("src/debug/jniLibs")
    }

    // T10 (V-045): AGP creates ONE androidTest variant, attached to testBuildType
    // (default "debug"). The discovery run 45362653080 proved a custom build type gets NO
    // *AndroidTest* tasks of its own. CI re-points the androidTest variant at releaseSmoke
    // with -PiqraaTestBuildType=releaseSmoke (a separate invocation — the normal
    // connectedDebugAndroidTest suite is untouched).
    testBuildType = providers.gradleProperty("iqraaTestBuildType").getOrElse("debug")

    // Run 45977626337: MainViewModel logs the settings-failure fallback via android.util.Log;
    // host unit tests hit that path (ThrowingGate tests) — return defaults instead of
    // throwing "Method w in android.util.Log not mocked".
    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        }
    }

}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:quran"))
    implementation(project(":core:align"))
    implementation(project(":core:asr"))
    implementation(project(":core:audio"))
    implementation(project(":core:session"))
    implementation(project(":core:data"))
    implementation(project(":feature:reader"))
    implementation(project(":feature:recite"))
    implementation(project(":feature:history"))
    implementation(project(":feature:settings"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.tooling.preview)

    androidTestImplementation(project(":core:data"))
    androidTestImplementation(project(":feature:reader"))
    androidTestImplementation(project(":feature:recite"))

    // V-048: Hilt instrumented-test injection (@BindValue failing/empty sources, the real
    // RecognizerProvider + RecitePipelineFactory in the fixture test)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)

    // V-048: unit tests (MainViewModel computed startDestination) — JUnit 5 like the core modules
    testImplementation(libs.junit.jupiter)
    // V-044 (run 45763077195, same class as designsystem): the JUnit Platform needs the
    // launcher on the test runtime classpath — "Failed to load JUnit Platform" without it.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
    testImplementation(libs.coroutines.test)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.uiautomator)
    // BOM platforms: the versionless compose test artifacts resolve through them (run
    // 45335602431: "Could not find androidx.compose.ui:ui-test-junit4:." — no version)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.ui.test.manifest)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Some AGP runs exit zero even when instrumentation dies before starting a test.
// Inspect this variant's fresh JUnit output. A debug logcat line can be stale.
if (smokeFilter.orNull == smokeClass) {
    val smokeResults = layout.buildDirectory.dir("outputs/androidTest-results/connected/releaseSmoke")
    tasks.matching { it.name == "connectedReleaseSmokeAndroidTest" }.configureEach {
        doLast {
            val reports = smokeResults.get().asFile.listFiles().orEmpty().filter {
                it.name.startsWith("TEST-") && it.extension == "xml"
            }
            // Gradle may return success even for a crashed runner. Include the
            // emulator's exception in CI so an early failure is diagnosable.
            if (System.getenv("GITHUB_ACTIONS") == "true" && reports.any { "testRunFailed" in it.readText() }) {
                val crash = ProcessBuilder("adb", "logcat", "-b", "crash", "-d", "-t", "60", "AndroidRuntime:E", "*:S")
                    .redirectErrorStream(true).start()
                logger.error(crash.inputStream.bufferedReader().use { it.readText() })
                crash.waitFor()
            }
            check(reports.isNotEmpty()) { "No releaseSmoke JUnit results" }
            val parser = DocumentBuilderFactory.newInstance().apply {
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }.newDocumentBuilder()
            for (report in reports) {
                val xml = parser.parse(report)
                val cases = xml.getElementsByTagName("testcase")
                val decoded = (0 until cases.length).any { index ->
                    val attrs = cases.item(index).attributes
                    attrs.getNamedItem("classname")?.nodeValue == smokeClass &&
                        attrs.getNamedItem("name")?.nodeValue == "releaseSmoke_minifiedBuild_decodes_fixture"
                }
                check(decoded && listOf("failure", "error", "skipped").all { xml.getElementsByTagName(it).length == 0 }) {
                    "Missing or unsuccessful minified decode in ${report.name}: ${xml.documentElement.textContent.trim().take(500)}"
                }
                logger.lifecycle("Verified minified recognizer decode in ${report.name}")
            }
        }
    }
}
