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
  Unknown arguments, invalid limits, unknown tools, and write-tool execution attempts fail
  closed. Provider-native write proposals use the separate encrypted staging path and never
  call archive mutations during model execution.
- The Chat Completions request loop exposes only tools matching the user's explicit latest
  action intent to providers using the OpenAI-compatible protocol (OpenCode Zen is excluded
  pending protocol verification). It supports local search plus confirmation-gated create,
  update, and delete proposals. Tool results are returned under the original provider call IDs.
  Empty search queries are rejected. Edit/delete require one unique fresh search match in the
  current request. The loop is capped at two tool rounds and four calls per response. Providers
  that explicitly reject tool parameters are retried once without tools.
- Provider-native tool calling exposes only the action types explicitly requested in
  the user's latest message. `search_records` is read-only. `create_record`, `update_record`,
  and `delete_record` are validated and staged as encrypted pending actions; none of them
  mutates the archive during model execution.
- Update/delete require a preceding local search in the current request and an exact existing
  record ID. The pending action stores the original snapshot and stable record identity. If the
  record changes between proposal and confirmation, VITAL rejects the stale action and asks for
  a fresh proposal. The chat previews the proposed change or deletion and requires an explicit
  yes/no response. Confirmation applies the action locally; cancellation removes only the
  pending proposal.
- Pending actions survive process restarts. Confirmation is retry-safe after a process
  interruption: create recognizes the exact staged record already written and refuses to
  overwrite a different record with the same ID; update recognizes the exact proposed snapshot
  already applied before checking the original snapshot for stale conflicts; delete recognizes
  an already-absent target. Pending-action cleanup is best-effort, so a cleanup failure does not
  turn a completed archive mutation into a misleading failure. Restored action payloads are
  validated for matching record IDs and mandatory original snapshots on update/delete.
- The model response type can return both final text and the pending action so the UI can
  display the exact local confirmation preview. If the model fails to produce final prose after
  staging, VITAL still returns the staged action for confirmation.
- A bounded Agent Planner V1 records up to four successful read-only search steps and
  one final write proposal (five steps total). The plan goal, ordered steps, and exact staged
  action are stored together in the encrypted pending-action payload. The chat previews the
  full plan before confirmation. The planner never commits writes, never stages more than one
  write per plan, and requires a separate user confirmation for that write. Older pending
  actions without planner metadata are upgraded in memory to a one-step plan when restored.
  Multi-write batches, autonomous background execution, and unattended loops are not enabled.
- Local record search accepts explicit requests such as "найди мои записи о сне",
  "покажи записи про сон" or "отыщи мои данные".
- Local record create, update, and delete operations are routed through `AiToolEngine`.
  Library edits validate required fields and ISO dates; model-proposed changes are previewed
  in chat and require explicit confirmation. Destructive deletion remains behind that
  confirmation boundary.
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
3. The model may propose an action; Kotlin validates and stages it. Only a separate local
   confirmation handler may mutate the archive.
4. Deletion and edits must be explicit, uniquely targeted, and confirmed by the user.
5. An unreadable archive is an error, never an empty archive.
6. Unknown dates, units, doses, frequencies, and other values remain unknown; they are not
   inferred to make a record look complete.
7. An assistant may claim a write succeeded only after the local storage operation succeeds.

## Next implementation stages

1. Add provider/model capability controls and more precise detection of unsupported tool
   parameters; verify the request loop against real supported and unsupported models.
2. Add executable regression coverage for plan ordering, bounded step counts, legacy pending
   action restoration, intent negation, malformed model output, confirmation recovery, and
   archive read failures.
3. Replace extractive chat summaries with stable message IDs and summary ranges.
4. Migrate the encrypted JSON archive to a transactional local database only after a
   backward-compatible migration and recovery/export path are designed.

## Not implemented yet

This is not yet a fully autonomous agent. Provider-native function calling now supports
bounded local search and confirmation-gated create/update/delete proposals. The model cannot
commit those write actions. Contextual save extraction still uses a validated JSON response
followed by a user-review draft. The bounded Agent Planner V1 can sequence local read-only searches before one
confirmation-gated write. General multi-write plans, RAG, and background proactive agents
remain future work.
