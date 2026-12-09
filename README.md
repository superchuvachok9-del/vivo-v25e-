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

## AI provider setup

The app now includes an OpenAI-compatible Chat Completions client.

1. Open **Profile → AI provider**.
2. Enter an HTTPS API endpoint (for example, an OpenAI-compatible provider's API root, usually ending in `/v1`).
3. Paste your API key.
4. Tap **Load models**, select a model ID, and tap **Save**.
5. Open the AI tab and send a message.

The API key is encrypted locally with Android Keystore. It is not stored in source code or committed to this repository. Requests are sent directly from the device to the provider you configure. The selected provider receives the messages you send; do not send sensitive medical details unless you understand and accept that provider's data policy. Health records are not automatically attached to chat requests.

The integration expects:
- `GET {endpoint}/models` with Bearer authentication and a JSON `data[].id` model list.
- `POST {endpoint}/chat/completions` with Bearer authentication and the standard `messages` request format.

Some providers require extra headers, different model-list APIs, or non-standard request formats and may not work without an adapter.

## Current implementation status

Working:
- Five-tab navigation.
- AI provider endpoint, API key and model settings.
- Model list retrieval for compatible providers.
- Real non-streaming chat completion requests.
- In-memory conversation while the AI screen remains open.

Still in progress:
- Persistent chat history and conversation list.
- Persistent health-record storage and real add/edit forms.
- Document/photo import and OCR.
- Device / Health Connect integrations.
- Notifications, backup and cloud sync.
- Fully interactive theme, language and privacy settings.

The health screens do not fabricate measurements or diagnoses. The current build is a development prototype, not a medical product; verify important health decisions with a qualified professional.

## Product principles

- Users decide what health data to add and retain.
- Confirmed facts are separated from AI hypotheses.
- Russia is the initial priority market; regional medical context must be selected and respected.
- English is the fallback language; the app should automatically follow a supported device language and allow a manual override.
- Privacy-first architecture and explicit consent before external AI processing.
