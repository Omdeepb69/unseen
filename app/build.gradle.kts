plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// The release workflow passes the version from the git tag. 1.2.3 becomes version code 10203.
val appVersion: String = providers.gradleProperty("appVersion").get()
val versionParts = appVersion.split(".").map(String::toInt).also { p ->
    require(p.size == 3 && p.all { it in 0..99 }) { "appVersion must look like 1.2.3, got $appVersion" }
}
// Without these variables a release build is signed with the local debug key.
val keystorePath: String? = providers.environmentVariable("UNSEEN_KEYSTORE").orNull?.takeIf { it.isNotBlank() }

android {
    namespace = "app.unseen"
    compileSdk = 36
    defaultConfig {
        applicationId = "app.unseen"
        minSdk = 26
        targetSdk = 36
        versionCode = versionParts.fold(0) { code, part -> code * 100 + part }
        versionName = appVersion
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }
    signingConfigs {
        if (keystorePath != null) create("release") {
            storeFile = file(keystorePath)
            storePassword = providers.environmentVariable("UNSEEN_KEYSTORE_PASSWORD").get()
            keyAlias = "unseen"
            keyPassword = storePassword
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName(if (keystorePath != null) "release" else "debug")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true; buildConfig = true }
    // The standard library is imported straight out of the APK, so its files must be stored uncompressed.
    androidResources { noCompress += "pyc" }
    packaging {
        jniLibs { useLegacyPackaging = true; keepDebugSymbols += "**/*.so" }
        resources { excludes += setOf("META-INF/*.version", "META-INF/{AL2.0,LGPL2.1}", "DebugProbesKt.bin", "kotlin/**") }
    }
    testOptions { unitTests.isReturnDefaultValues = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.11.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.10.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
