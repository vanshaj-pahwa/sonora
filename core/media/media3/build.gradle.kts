import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        freeCompilerArgs.add("-Xmulti-dollar-interpolation")
        freeCompilerArgs.add("-Xwhen-guards")
    }
}

// The word that shows Alexa mode on a phone, typed into the search of Settings. It is kept outside
// the repository, and only its hash goes into the app. Without it the app has no trace of the mode.
val alexaWord =
    System.getenv("ALEXA_WORD")
        ?: rootProject.file("local.properties").takeIf { it.exists() }?.let { file ->
            Properties().apply { file.inputStream().use(::load) }.getProperty("alexaWord")
        }
val alexaWordHash =
    alexaWord?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { word ->
        MessageDigest.getInstance("SHA-256").digest(word.toByteArray()).joinToString("") { "%02x".format(it) }
    }
val alexaMode = alexaWordHash != null

android {
    namespace = "app.vanshajpahwa.media3"
    compileSdk = 37

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
        buildConfigField("boolean", "ALEXA_MODE", "$alexaMode")
        buildConfigField("String", "ALEXA_WORD_HASH", "\"${alexaWordHash.orEmpty()}\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

if (alexaMode) {
    androidComponents {
        onVariants { it.sources.manifests.addStaticManifestFile("src/alexa/AndroidManifest.xml") }
    }
}

dependencies {

    implementation(libs.core.ktx)
    implementation(libs.appcompat)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.espresso.core)

    implementation(projects.common)
    implementation(projects.domain)

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Media3
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    api(libs.media3.session)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.exoplayer.rtsp)
    implementation(libs.media3.exoplayer.smoothstreaming)
    implementation(libs.media3.exoplayer.workmanager)
    implementation(libs.work.runtime.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.media3.datasource.okhttp)
    implementation(libs.okhttp3.logging.interceptor)
    implementation(libs.coroutines.guava)

    // Puts the name, the artist and the cover into a saved song
    implementation(libs.ffmpeg.kit.audio)

    // Android Auto (Car App Library media templates)
    implementation(libs.car.app.core)
    implementation(libs.car.app.projected)
    // registerMediaPlaybackToken only accepts MediaSessionCompat.Token; both car-app
    // and media3-session ship androidx.media at runtime scope only
    implementation(libs.androidx.media)

    // Google Cast is not shipped. :cast keeps the API surface as no-ops.
    implementation(projects.cast)
}