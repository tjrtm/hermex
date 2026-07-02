# Hermex Android Port Plan

Hermex is currently a native SwiftUI iPhone app. Converting it to Android should be
managed as a platform port, not as a rewrite of the `hermes-webui` server and not as a
WebView wrapper. This document records the intended Android target, feature parity
sequence, and the Swift-to-Android mapping so the port can proceed in small, reviewable
slices.

## Target

- **App name:** Hermex
- **Package name:** `com.uzairansar.hermex`
- **Minimum Android version:** Android 10 / API 29, unless product requirements change.
- **Implementation style:** native Android, Kotlin, Jetpack Compose, and platform storage/networking primitives.
- **Backend:** the same self-hosted `hermes-webui` server used by the iOS app.
- **Non-goals:** no hosted relay service, no bundled server, and no WebView wrapper around the upstream browser UI.

## Porting principles

1. Preserve the app's privacy model: the client talks directly to the user's server.
2. Verify every endpoint and payload against the pinned `hermes-webui` source before implementation.
3. Decode server responses tolerantly so added or renamed upstream fields do not crash the app.
4. Keep the first Android release focused on core mobile control-plane flows before platform-specific polish.
5. Prefer native Android system integrations only after the cross-platform product behavior is stable.

## Feature parity sequence

### Phase 1 — Android foundation

- Create the Android Gradle project, application package, launcher icon, and CI build task. **Started:** this repository now contains an `android:app` Gradle module and launcher activity shell.
- Add secure server profile storage for server URL, password/session cookie, and custom headers.
- Implement connection testing against `/health` and login/auth persistence.
- Port shared network models for sessions, messages, server catalog, projects, workspaces, skills, memory, cron, uploads, and errors.

### Phase 2 — Core agent control

- Build onboarding and server connection screens.
- Build the sessions list with offline read-only cache.
- Build chat detail with message loading, sending, cancellation/steering controls, and SSE streaming.
- Add model, reasoning-effort, profile, project, workspace, and attachment composer controls.

### Phase 3 — Supporting panels

- Port Tasks, Skills, Memory, Insights, Projects, and Workspace browser screens.
- Add cached read-only fallbacks where the iOS app already has them.
- Add file viewer support for server workspace files.

### Phase 4 — Android polish

- Add Material-aware theming while preserving Hermex visual identity.
- Add share-sheet intake for text, URLs, images, and files.
- Add notification/status surfaces only after the app has reliable run lifecycle state on Android.
- Add accessibility, large-screen, landscape, and keyboard behavior passes.

## SwiftUI to Android mapping

| iOS area | Android equivalent |
| --- | --- |
| SwiftUI views | Jetpack Compose screens and reusable composables |
| `ObservableObject` / `@Observable` view models | Kotlin view models with coroutine state flows |
| `URLSession` REST calls | Android HTTP client layer with coroutine APIs |
| `LDSwiftEventSource` SSE streaming | Kotlin SSE stream reader with reconnect and cancellation behavior |
| Keychain auth storage | Android Keystore-backed encrypted storage |
| SwiftData/offline cache | Room or a small app-owned cache layer selected during Android foundation work |
| Share extension | Android share targets and intent filters |
| Live Activities | Android notifications or foreground status only if product requirements justify it |
| App Intents | Android shortcuts and assistant integrations as later-platform polish |

## Initial implementation checklist

Before writing Android production code, decide and document:

- Whether this repository will remain dual-platform or split Android into a sibling repository.
- The exact Gradle, Android Gradle Plugin, Kotlin, Compose, and test versions to lock.
- The Android CI environment and emulator/API level used for validation.
- The storage choice for cached sessions and messages.
- The SSE client strategy and reconnection test fixtures.
- The manual test matrix for HTTPS, Tailscale HTTP, and local emulator loopback.

## Validation expectations

Each Android slice should include automated checks equivalent to the iOS workflow:

- Unit tests for endpoint construction, tolerant decoding, auth state, cache policy, and stream parsing.
- Instrumented or UI tests for onboarding, sessions, and chat send/stream flows once the Android app shell exists.
- A local emulator smoke test for login, session loading, sending a message, streaming, stopping a run, and opening cached history.
