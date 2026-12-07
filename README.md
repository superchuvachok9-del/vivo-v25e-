# VITAL

VITAL is an Android-first personal health companion, built as a native CodeAssist project (not a Gradle project).

## Open in CodeAssist

1. Open CodeAssist.
2. Choose **Clone repository**.
3. Clone: https://github.com/superchuvachok9-del/vivo-v25e-
4. Open the cloned project. CodeAssist should recognize `.platform/workspace.json` and the `app/module.toml` Android module.
5. Select the `app` module and build/run the debug app.

## Technology

- Kotlin
- Jetpack Compose
- Material 3
- Android min SDK 26, compile/target SDK 36
- Native CodeAssist module format (no Gradle wrapper)

## Current stage

The current commit replaces the first UI prototype with a redesigned visual foundation and five dedicated screens. Shared theme tokens and reusable components are separated from screen files.

The following product capabilities are **not connected yet**:
- AI provider and real AI responses
- Persistent health-record storage
- Document/photo import and OCR
- Device / Health Connect integrations
- Notifications, backup and cloud sync
- Working profile, privacy and language settings

The AI screen explicitly indicates that messages are not sent to an AI service. The data intake dialog is a UI placeholder, not a working importer. Do not treat this build as a medical product or use it for medical decisions.

## Product principles

- Users decide what health data to add and retain.
- Confirmed facts are separated from AI hypotheses.
- Russia is the initial priority market; regional medical context must be selected and respected.
- English is the fallback language; the app should automatically follow a supported device language and allow a manual override.
- Privacy-first architecture and explicit consent before external AI processing.
