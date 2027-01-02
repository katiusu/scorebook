plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val changelogAssetsDir = layout.buildDirectory.dir("generated/changelogAssets")

android {
    namespace = "io.github.scorebook"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.github.scorebook"
        minSdk = 26
        targetSdk = 35
        versionCode = 29
        versionName = "1.4.0-rc.2"
        val commit = (project.findProperty("buildCommit") as String?) ?: ""
        buildConfigField("String", "GIT_COMMIT", "\"$commit\"")
    }
    signingConfigs {
        create("release") {
            val ksPath = System.getenv("SIGNING_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            if (!System.getenv("SIGNING_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    sourceSets {
        getByName("main") {
            assets.srcDir(changelogAssetsDir)
        }
    }
}

val copyChangelog by tasks.registering(Copy::class) {
    from(rootProject.file("../changelog.md"))
    into(changelogAssetsDir)
}
tasks.configureEach { if (name == "preBuild") dependsOn(copyChangelog) }


dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
