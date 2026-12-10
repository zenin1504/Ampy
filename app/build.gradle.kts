import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.serialization)
    alias(libs.plugins.hilt)
}

// Release signing is optional for local builds. In CI the values come from
// GitHub Secrets via environment variables; locally you can use either env
// vars or a keystore.properties file in the project root (git-ignored).
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) FileInputStream(file).use { load(it) }
}
val signingValue: (String, String) -> String? = { name, env ->
    keystoreProperties.getProperty(name)?.takeIf { it.isNotBlank() }
        ?: System.getenv(env)?.takeIf { it.isNotBlank() }
}
val releaseStoreFile = signingValue("storeFile", "RELEASE_STORE_FILE")
val releaseStorePassword = signingValue("storePassword", "RELEASE_STORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "RELEASE_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "RELEASE_KEY_PASSWORD")
val hasReleaseSigning = listOf(
    releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
).all { !it.isNullOrBlank() }

android {
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile!!)
                storePassword = releaseStorePassword!!
                keyAlias = releaseKeyAlias!!
                keyPassword = releaseKeyPassword!!
            }
        }
    }

    // Ampy is now fully renamed to zenin's identity.
    namespace = "com.zenin.ampy"
    compileSdk = 37
    ndkVersion = "27.2.12479018"

    defaultConfig {
        applicationId = "com.zenin.ampy"
        minSdk = 24
        targetSdk = 37
        versionCode = 27
        versionName = "1.10.4-R"

        // ARM 64-bit devices only. Drops 32-bit and x86/x86_64 libraries.
        ndk {
            abiFilters += listOf("arm64-v8a")
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            isShrinkResources = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    dependenciesInfo {
        // Disables dependency metadata when building APKs.
        includeInApk = false
        // Disables dependency metadata when building Android App Bundles.
        includeInBundle = false
    }
}

val rustRoot = rootProject.file("rust")
val jniLibsDir = file("src/main/jniLibs")
val sdkRoot = System.getenv("ANDROID_HOME")
    ?: System.getenv("ANDROID_SDK_ROOT")
    ?: Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) FileInputStream(file).use { load(it) }
    }.getProperty("sdk.dir")
    ?: error("Set ANDROID_HOME or sdk.dir in local.properties")
val ndkHome = android.ndkPath?.takeIf { it.isNotBlank() }
    ?: file("$sdkRoot/ndk/27.2.12479018").absolutePath

val buildRustLibs by tasks.registering(Exec::class) {
    workingDir = rustRoot
    inputs.dir(rustRoot.resolve("crates"))
    inputs.file(rustRoot.resolve("Cargo.toml"))
    inputs.file(rustRoot.resolve("Cargo.lock"))
    outputs.dir(jniLibsDir.resolve("arm64-v8a"))
    environment("ANDROID_NDK_HOME", ndkHome)
    commandLine(
        System.getenv("CARGO") ?: "cargo",
        "ndk",
        "-t",
        "arm64-v8a",
        "-o",
        jniLibsDir.absolutePath,
        "build",
        "--release",
        "-p",
        "ampy_chart",
        "-p",
        "ampy_logparse",
        "-p",
        "ampy_stats",
    )
}

tasks.named("preBuild") {
    dependsOn(buildRustLibs)
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.haze)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    // Override material3
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.material)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testRuntimeOnly(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.2")
    testImplementation(libs.junit.jupiter.params)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}