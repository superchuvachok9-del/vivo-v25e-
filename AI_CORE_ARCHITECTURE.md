# VITAL AI Core

This document describes the current implementation boundary and the intended evolution.
The Android application remains Kotlin + Jetpack Compose and stays compatible with the
existing CodeAssist project layout. Python examples from Awesome LLM Apps are architectural
references, not runtime dependencies.

## Implemented

- `AiToolEngine` is the local action boundary for personal-record operations.
- `create_record` drafts are encrypted before confirmation and are written only after an
  explicit user confirmation. A direct, unambiguous save command is staged and committed
  through the same tool-engine path.
- The pending draft survives process/application restarts. A failed restore is surfaced in
  the chat notice instead of being silently treated as no pending draft.
- Confirmed writes use the record's stable ID, so retrying the same confirmation replaces
  the same record rather than creating a duplicate.
- A provider-independent tool registry now defines `search_records`, `create_record`,
  `update_record`, and `delete_record`, including allowed arguments and confirmation policy.
- Generic tool dispatch executes only validated read-only `search_records` calls.
  Unknown arguments, invalid limits, unknown tools, and all write-tool dispatch attempts fail
  closed. The chat search path and provider-native agent loop use this dispatcher rather than
  calling storage directly.
- The Chat Completions request loop now offers only `search_records` to providers using the
  OpenAI-compatible protocol (OpenCode Zen is excluded pending protocol verification). The
  model may call the local search tool only when the user's latest message explicitly asks
  VITAL to consult saved personal records. It receives bounded record summaries under the
  original provider call IDs, then produces a grounded natural-language answer. Empty search
  queries are rejected. The loop is capped
  at two tool rounds and four calls per response. Providers that explicitly reject tool
  parameters are retried once without tools.
- Provider-native tool calling currently has read-only access only. The schema builder can
  describe a create proposal for future UI integration, but the live request deliberately
  omits it; model output cannot create, update, or delete records.
- Local record search accepts explicit requests such as "найди мои записи о сне",
  "покажи записи про сон" or "отыщи мои данные".
- Local record create, update, and delete operations are routed through `AiToolEngine`.
  Library edits validate required fields and ISO dates; destructive deletion remains behind
  an explicit confirmation dialog. These operations are not yet exposed as autonomous model
  actions or natural-language chat commands.
- A pending save is never silently discarded when the user sends an unrelated message.
- If contextual extraction fails or cloud consent is unavailable, VITAL does not save a raw
  transcript as if it were a meaningful note. It asks the user to clarify or enable the
  selected provider's cloud analysis.
- Health archive reads and writes continue to use the strict encrypted
  `HealthMemoryStore.loadResult/save/delete` path.

## Safety invariants

1. Chat statements are not automatically written to personal memory. The local command
   interpreter now returns no save action at all unless it detects an explicit save verb;
   ordinary measurements and wellbeing statements remain conversation-only.
2. Cloud consent and consent to save a record are separate decisions.
3. The model may suggest an action; Kotlin code validates and executes it.
4. Deletion and edits must be explicit, targeted, and confirmed by the user.
5. An unreadable archive is an error, never an empty archive.
6. Unknown dates, units, doses, frequencies, and other values remain unknown; they are not
   inferred to make a record look complete.
7. A successful assistant message must follow a successful local storage result.

## Next implementation stages

1. Add provider/model capability controls and more precise detection of unsupported tool
   parameters; verify the request loop against real supported and unsupported models.
2. Add schema-versioned action envelopes with typed arguments, validation errors, and
   idempotency keys.
3. Expose create, update, and delete as controlled chat actions with preview and confirmation.
4. Replace extractive chat summaries with stable message IDs and summary ranges.
5. Add automated tests for parser intent, malformed model output, confirmation recovery,
   duplicate confirmation, archive read failures, and explicit deletion.
6. Migrate the encrypted JSON archive to a transactional local database only after a
   backward-compatible migration and recovery/export path are designed.

## Not implemented yet

This is not yet a full autonomous agent. Provider-native function calling is now connected
for bounded, read-only local search, but write tools are intentionally not exposed to the
live model request. Contextual save extraction still uses a validated JSON response followed
by a user-review draft. Autonomous multi-step planning, RAG, and background proactive agents
remain future work.
