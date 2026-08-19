plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.auth0poc"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.auth0poc"
        minSdk = 28 // required by Auth0's native Passkey grant (WebAuthn / Credential Manager)
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Auth0 requires these manifest placeholders for the redirect used by
        // any web-based fallback (not used by the native flows here, but the
        // SDK still wires the scheme).
        val auth0Domain = "dev-kk0t4yjcarrkv7cd.us.auth0.com" // <-- replace with your tenant's custom domain
        val auth0ClientId = "xIMlZlBGiuqsI1XYkC8XDUM6ZSlBllxl" // <-- replace with your Native app's Client ID
        val auth0Scheme = "auth0poc"

        manifestPlaceholders["auth0Domain"] = auth0Domain
        manifestPlaceholders["auth0Scheme"] = auth0Scheme

        resValue("string", "auth0_domain", auth0Domain)
        resValue("string", "auth0_client_id", auth0ClientId)
        resValue("string", "auth0_scheme", auth0Scheme)
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        resValues = true
    }
}

dependencies {
    // --- Auth0 (native approach: AuthenticationAPIClient only, no WebAuthProvider/Universal Login) ---
    implementation("com.auth0.android:auth0:4.0.0") // verify latest at https://github.com/auth0/Auth0.Android/releases - must be 3.2.0+ for native passkey support
    implementation("com.auth0.android:jwtdecode:2.0.2")

    // --- Custom Tabs, used by WebAuthProvider for the Universal Login redirect ---
    implementation("androidx.browser:browser:1.8.0")

    // --- Gson (required by the task, and by the Credential Manager <-> Auth0 JSON bridge) ---
    implementation("com.google.code.gson:gson:2.11.0")

    // --- Android Credential Manager (passkeys) ---
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0") // pre-Android 14 support

    // --- Biometric-gated local unlock (used indirectly via Auth0's SecureCredentialsManager) ---
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

    // --- Koin (DI) ---
    implementation("io.insert-koin:koin-android:4.0.0")
    implementation("io.insert-koin:koin-androidx-compose:4.0.0")

    // --- Jetpack Compose ---
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.navigation:navigation-compose:2.8.3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // --- Coroutines ---
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5") // FragmentActivity, required by SecureCredentialsManager's biometric prompt
}
