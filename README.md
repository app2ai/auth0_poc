# Auth0 Native Android POC

Single-module Android app (Kotlin, Jetpack Compose) demonstrating Auth0
integration covering:

- Email + password (native, Database connection)
- Passwordless (native, email OTP)
- Passkeys (native, WebAuthn via Android Credential Manager)
- Biometric-gated local session unlock (Auth0 `SecureCredentialsManager`)
- **Universal Login** (Auth0-hosted page via `WebAuthProvider` + Custom Tabs)

Architecture: Clean Architecture (`domain` / `data` / `presentation`) + MVI,
Koin for DI, Gson for JSON. See package structure under
`app/src/main/java/com/example/auth0poc/`.

## 1. Auth0 tenant setup (required before this will run)

1. **Create a Native application** in the Auth0 Dashboard (Applications >
   Create Application > Native). Copy its **Client ID**.
2. Your tenant needs a **Custom Domain** for passkeys to work (Branding >
   Custom Domains) - the default `*.auth0.com` domain does not support the
   WebAuthn relying-party requirements passkeys need.
3. Enable a **Database connection** (Authentication > Database) and note its
   name (default: `Username-Password-Authentication`).
4. Turn on **Passkeys** for that Database connection (Authentication >
   Database > [your connection] > Authentication Methods > enable Passkey).
5. Enable **Passwordless > Email** (Authentication > Passwordless) and turn
   it on for this application under the application's Advanced settings.
6. In the application's settings, enable the **Password / Realm** and
   **Passwordless OTP** grant types under Advanced > Grant Types (needed
   because this app talks to the Authentication API directly instead of
   Universal Login for those three flows).
7. **For Universal Login specifically**, add these to the application's
   settings (Applications > [your app] > Settings):
    - **Allowed Callback URLs**: `{YOUR_SCHEME}://{YOUR_DOMAIN}/android/com.example.auth0poc/callback`
    - **Allowed Logout URLs**: same value
      With the defaults in this project (`auth0Scheme = "auth0poc"`), that's:
      `auth0poc://YOUR_AUTH0_CUSTOM_DOMAIN/android/com.example.auth0poc/callback`
      Get this wrong and the Custom Tab will come back with an "invalid
      callback" error instead of returning to the app.

Then fill in the three values in `app/build.gradle.kts` (`defaultConfig`
block, not `strings.xml` - see the comment there for why):

```kotlin
val auth0Domain = "YOUR_AUTH0_CUSTOM_DOMAIN"
val auth0ClientId = "YOUR_AUTH0_NATIVE_CLIENT_ID"
val auth0Scheme = "auth0poc"
```

Also set the connection names in `app/src/main/res/values/strings.xml`:

```xml
<string name="auth0_db_connection">Username-Password-Authentication</string>
<string name="auth0_passwordless_connection">email</string>
```

## 2. Known caveats / things to verify against your SDK version

This project was written against `com.auth0.android:auth0` (native passkey
support requires 3.2.0+; the build file pins a recent version - **check
https://github.com/auth0/Auth0.Android/releases and adjust if a newer
release has moved the API**). Because this environment has no network
access to actually run a Gradle sync, a few call sites are worth
double-checking against the version you resolve:

- `AuthenticationAPIClient.signupWithPasskey`, `.passkeyChallenge`,
  `.signinWithPasskey` - the passkey endpoints. Verified against Auth0's
  own "Sign up and Login with Passkeys on Android" guide.
- `WebAuthProvider.login(account).withScheme(scheme).start(activity, callback)`
    - the Universal Login entry point. Double-check this against your
      resolved SDK version; older/newer versions have shuffled some
      `WebAuthProvider` builder method names between releases.
- `PasswordlessType` import path - double-check the package Android Studio
  resolves it to; it's under the SDK's authentication request types.
- `LocalAuthenticationOptions` / `BiometricPolicy` / `AuthenticationLevel`
  API shape for `SecureCredentialsManager` - confirm builder method names
  match your resolved SDK version's `com.auth0.android.authentication.storage`
  package.

None of this affects the architecture (Clean Architecture + MVI + Koin
layering) - only the exact Auth0 SDK call signatures, which are the most
likely thing to drift between SDK versions.

## 3. Project layout

```
domain/    - AuthRepository interface, use cases, framework-agnostic models
data/      - AuthRepositoryImpl (only class touching the Auth0 SDK),
             Credential Manager passkey bridge, SecureCredentialsManager setup
presentation/ - one package per screen (login, passwordless, passkey,
                 universal login, biometric gate), each with a Contract
                 (State/Intent/Effect), a ViewModel, and a Compose screen
di/        - Koin modules (data / domain / presentation)
```

## 4. Flow

App launch -> `BiometricGateScreen` checks for a stored session:
- none found -> `LoginChoiceScreen` (pick email/password, passwordless,
  passkey, or Universal Login)
- found -> biometric/lock-screen prompt -> `HomeScreen`

Any successful login/sign-up from any of the four methods stores the
session via `SecureCredentialsManager` and navigates to `HomeScreen`
directly.

**Known limitation:** logging out currently only clears the local
`SecureCredentialsManager` session, not the browser's Auth0 SSO cookie set
by Universal Login. That means logging out and choosing Universal Login
again may silently re-authenticate without showing the hosted login page.
To fully sign out of the browser session too, call
`WebAuthProvider.logout(account).withScheme(scheme).start(activity, callback)`
from the logout action - not yet wired up here since it needs an `Activity`
threaded through `HomeViewModel`/`LogoutUseCase`, which touches the existing
logout path. Happy to add this next if you want a clean sign-out story
across all four methods.