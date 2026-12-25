# Kunto Custom Studio — Android starter

## Included
- Kotlin + Jetpack Compose + Material 3 dark UI
- Working in-app WebView browser (normal device internet connection)
- SSH option toggles and configuration input UI
- Server list UI with clearly marked demo entries
- Log console UI
- Android VpnService foreground-notification lifecycle shell

## Important VPN limitation
This starter is **not yet a functioning VPN client**. A `VpnService` only creates the Android VPN/TUN boundary; it does not implement SSH, payload injection, SlowDNS, UDP forwarding, Psiphon, or V2Ray. A compatible tunnel engine and real server credentials/configuration are required. The app intentionally does not create a black-hole VPN or display a false CONNECTED state.

The demo server hostnames ending in `.example.net` are placeholders and cannot connect.

## Build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Let Gradle sync finish.
4. Connect an Android phone with USB debugging, or use an emulator.
5. Run the `app` configuration.

Release APK:
```bash
./gradlew assembleRelease
```
The APK will be at `app/build/outputs/apk/release/`. This archive does not include the Gradle wrapper; Android Studio can generate it, or run `gradle wrapper` using a local Gradle installation.

## Next integration steps for a real VPN
1. Select a maintained tunnel engine/library with a license compatible with distribution.
2. Implement a `TunnelEngine` interface that accepts the `VpnService` TUN file descriptor and remote profile.
3. Add authenticated profile import and encrypted credential storage.
4. Add a user-configurable HTTPS JSON/CSV server source, timeout/retry/cache, and TCP handshake screening.
5. Add reconnect/network callbacks only after the engine can safely restart.
6. Validate foreground-service type and Play policy against the final target SDK and distribution channel.

Do not publish server credentials or private keys in source code.
