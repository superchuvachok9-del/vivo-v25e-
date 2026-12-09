# VITAL

VITAL is an Android-first personal AI companion with a personal health and wellbeing library, reminders, and AI chat. It is built as a native CodeAssist project (not a Gradle project).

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

Open the AI tab, tap **AI / Settings**, choose a provider, paste its API key, load models or enter a model ID manually, then save.

The API key is encrypted locally with Android Keystore. Chat transcript and compact conversation memory are also encrypted locally. Requests are sent directly from the device to the configured provider. The provider receives the messages and context that VITAL includes in a request.

Before sending a conversation to a cloud provider, VITAL asks for consent separately for that provider. Local health records are never attached by default. In AI settings, the user can separately opt in to sharing only records explicitly marked as verified by the user; this permission is also stored separately for each provider. Both permissions can be revoked. Deleting a provider's saved credentials also removes its saved connection profiles and associated permissions.

The current network client uses the OpenAI-compatible Chat Completions format:
- `GET {endpoint}/models`
- `POST {endpoint}/chat/completions`

Providers or model families requiring Responses, Anthropic Messages, custom headers, or other formats still need dedicated adapters and may not work with the current client.

## Current AI implementation

Implemented:
- VITAL Brain orchestration layer: checks cloud consent, prepares bounded conversation memory and separately permitted health context, and exposes user-confirmed note saving.
- VITAL system instructions for medical caution, uncertainty, privacy and source honesty.
- Explicit consent before sending chat content to an external provider.
- Local encrypted chat transcript (last 300 messages).
- Incremental local extractive conversation summary. Newly aged turns are compacted once, while the newest turns remain verbatim.
- Bounded request context to reduce repeated token use.
- Structured local health records with category, title, value, unit, date, notes/source and user verification flag.
- Health records can be edited or deleted without creating duplicate entries.
- Category-aware entry forms for lab results, medication/supplements, measurements, wellbeing, nutrition and free notes.
- Dashboard category shortcuts open the matching entry form directly.
- Dynamic category filters, full-text search across titles/values/notes/sources/dates, and newest/oldest sorting in the personal library.
- Strict ISO date validation for newly created or edited records.
- Health overview uses actual entered measurements; numeric trends are plotted only when at least two records share the same measurement title and unit. Non-numeric values such as blood pressure fractions are not misrepresented as a single numeric series.
- Home dashboard counts and latest-record summary are based on the user's actual saved records, not sample statistics.
- Assistant replies can be explicitly saved by the user into the personal library as unverified notes.
- Local command interpreter for common health facts: weight, height, temperature, pulse, blood pressure and selected first-person wellbeing phrases.
- A fact mentioned without a save command is never written immediately. For supported facts, VITAL asks whether the user wants it saved; a pending confirmation is restored after reopening the app.
- Explicit commands such as “запиши мой вес 80 кг” create a local record without requiring a cloud request. The record is marked unverified and can be edited or deleted.
- Explicitly saved free-text notes are categorized into medication, lab, nutrition, wellbeing or general notes when recognizable.
- Encrypted local health record storage.
- File-based JSON backup export through Android's document picker.
- JSON backup restore with schema checks, a 5 MB input limit, and merge-by-ID behavior that never overwrites existing records.
- Encrypted local reminders with one-time and daily scheduling, Android notifications, reboot rescheduling, and neutral lock-screen notification text.
- Chat autoscroll, request retry after network failures, and confirmation before clearing the current conversation.
- Separate provider-scoped opt-in before verified-by-user health records can be added to AI context.
- Basic prompt/completion token accounting when the provider returns usage; otherwise approximate estimates.
- In-chat provider, API key and model configuration.
- Up to 20 saved AI connection profiles with locally encrypted credentials; switching profiles restores provider, model and key.
- One shared conversation across model switches: the next model receives the prior chat transcript and compacted context, with instructions to treat previous model replies as context rather than unquestionable facts.

Not implemented yet:
- Multi-model orchestration / verifier agents.
- Dedicated adapters for non-Chat-Completions APIs.
- Medical research/search with cited authoritative sources.
- Broad semantic extraction of arbitrary health facts from free-form conversations; the current local parser intentionally supports only common measurements and selected wellbeing phrases.
- Conflict resolution and correction history for health records.
- Theme, language and region switching (the profile currently identifies these as unfinished instead of presenting dead controls).
- Robust model fallback and provider quota-aware routing.
- Automated build and device validation.
- Transactional database migration; the current encrypted archive still uses one SharedPreferences JSON value.
- Multiple named conversations and chat archive management.
- Reminder precision is subject to Android power management; alarms use an inexact-friendly API and can be delayed by battery-saving modes.

## Product principles

- Users decide what health data to add and retain.
- Confirmed facts are separated from AI hypotheses.
- AI summaries are conversation aids, not verified medical facts.
- Temporal association must not be presented as causation.
- Privacy-first architecture and explicit consent before external AI processing.
- The app is a development prototype, not a medical product; verify important health decisions with a qualified professional.
