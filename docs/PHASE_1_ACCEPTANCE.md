# Phase 1 — App Shell and Persistence Foundation

## In scope

- [x] Single-activity Compose application.
- [x] New Message is the start destination.
- [x] Bottom navigation: New Message, Contacts, Groups, Templates.
- [x] Independent saveable top-level navigation stacks.
- [x] Fixed transparent Back / Settings controls above screen content.
- [x] Exact prototype wave retained as a local SVG asset and local raster drawable.
- [x] Light-only design tokens using the approved teal `#105C57`.
- [x] Room database bootstrap with schema export enabled.
- [x] Preferences DataStore with Canada / Device default initial values.
- [x] Hilt application setup and storage/repository bindings.
- [x] Unit test baseline and Room instrumented database test.
- [x] GitHub Actions workflow for lint, unit tests, and debug assembly.

## Intentionally deferred

- [ ] Contacts, groups, and phone identity — Phase 2.
- [ ] Draft persistence and audience engine — Phase 3.
- [ ] Templates and import workflows — Phase 4.
- [ ] Review, country/SIM controls, and subscription discovery — Phase 5.
- [ ] SmsManager adapter, durable execution, callbacks, cancellation, retry, and result history — Phase 6.

## Acceptance checks to run on a developer machine

1. `:app:lintDebug`
2. `:app:testDebugUnitTest`
3. `:app:assembleDebug`
4. Install on Samsung Galaxy S20 / Android 13 and inspect fixed wave/header controls, four-tab navigation, and system-bar insets.
5. Repeat layout smoke test on one Google Pixel or other target Android device.

The project generator's static tests do not substitute for Gradle compilation or physical-device validation. Record actual build and device results before marking Phase 1 complete.
