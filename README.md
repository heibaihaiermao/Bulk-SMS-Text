# GroupText — Native Android

> Organize once. Select your audience. Write once. Send privately.

GroupText is a local-first Android utility. Each recipient receives a separate one-to-one SMS through the device's carrier service.

## Product source of truth

Implementation must follow this order:

1. GroupText PRD v0.4 — approved product behaviour and acceptance criteria.
2. GroupText ADR Register v1.0 — accepted product and solution direction.
3. Software Architecture v0.2 — implementation architecture for open technical choices.
4. HTML Prototype Feedback 04 — visual and interaction reference only.

Do not broaden or redesign the approved product scope. No account, cloud sync, external messaging backend, incoming SMS inbox, MMS, marketing automation, or replacement SMS client is introduced by this scaffold.

## Current status

- Phase 0: complete (as confirmed by the product owner).
- Phase 1: in progress — app shell and persistence foundation.
- Repository: initially empty; this scaffold establishes the native Android project.
- Current code includes the single-activity Compose shell, four primary destinations, independent top-level navigation stacks, fixed Back / Settings controls, the approved wave header, light-only tokens, Room, Preferences DataStore, Hilt, repository interfaces, and a test baseline.
- Feature screens are intentionally non-functional placeholders. Contacts/groups are Phase 2; composition/audience is Phase 3; templates/imports are Phase 4; review/SIM preferences are Phase 5; sending is Phase 6.

## Technical baseline (pinned)

- Kotlin 2.4.10
- Android Gradle Plugin 9.5.3
- Gradle 9.6.0
- Jetpack Compose BOM 2026.12.00
- Navigation 3 stable 1.2.2
- Room 2.8.5
- Preferences DataStore 1.3.0
- Hilt 2.61
- KSP 2.3.15
- Compile / target SDK 36

Two values are explicitly provisional until the product owner confirms the release identity and support matrix:

- `applicationId` / namespace: `com.heibaihaiermao.grouptext`
- `minSdk`: 26

Do not publish a release build until the application ID and minimum Android version are confirmed. The SMS proof of concept on the owner's Samsung device remains evidence for that tested configuration only; the production `SmsGateway`, SIM selection, callback handling, and cross-device reliability are not implemented in Phase 1.

## Build requirements

- Android Studio with Android SDK Platform 36 and Build Tools installed.
- JDK 17 or later (Android Studio's bundled JBR is suitable).
- Internet access for the first Gradle sync so Gradle and dependencies can be downloaded.

Windows PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
```

macOS / Linux:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

Install the debug APK at `app/build/outputs/apk/debug/app-debug.apk`. No SMS permission is declared in this Phase 1 shell.

## Phase 1 boundaries

The app opens on New Message. Bottom navigation provides New Message, Contacts, Groups, and Templates. Each top-level destination has its own Navigation 3 back stack. The top-right Settings control is fixed above scrolling content; the Back control appears on nested routes and returns to the route that opened them.

The exact prototype wave SVG is preserved in `app/src/main/assets/top-wave.svg`; a high-resolution local PNG rendering is used by Compose so the production UI does not rely on WebView or a remote asset.

The Room `database_metadata` table is only a schema bootstrap marker. It stores no contact, group, template, audience, or message data. Replace/extend it through explicit Room migrations when feature entities are introduced. User preferences use DataStore, not Room.

## Privacy and scope

No network permission, analytics, ads, or remote logging SDK is included. Never log names, phone numbers, CSV row contents, message bodies, or SIM identifiers. Direct SMS dispatch is not part of this phase.
