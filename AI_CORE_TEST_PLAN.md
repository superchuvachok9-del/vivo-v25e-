# VITAL AI Core — manual regression plan

This checklist is intended for the current CodeAssist Android project. It is not a claim
that these tests have already been run. Execute after pulling the latest repository state
and installing a debug build.

## Privacy and save intent

- [ ] Send: "Сегодня плохо спал". Expected: normal chat handling; no save draft, no save prompt,
      no new Health Memory record.
- [ ] Send: "Вес 80 кг". Expected: normal chat handling; no save draft and no new record.
- [ ] Send: "Запиши мой вес 80 кг". Expected: explicit local save through AiToolEngine.
- [ ] Send: "Не записывай, просто обсуждаем". Expected: no save action.
- [ ] Send: "Запиши это" after a clear preceding discussion. Expected: structured draft based
      only on known context; no write before confirmation.
- [ ] Send: "Запиши это" with no identifiable subject. Expected: clarification/error; never
      save the command itself as the note content.
- [ ] Disable cloud consent, then issue a contextual save. Expected: no cloud request and no
      raw-transcript save.

## Tool registry and dispatch policy

- [ ] Search: "покажи записи про сон". Expected: only local matching records are returned.
- [ ] Search: "отыщи мои данные". Expected: validated read-only search with a bounded result count.
- [ ] Call an unknown tool name. Expected: rejected without touching the archive.
- [ ] Pass an unexpected argument to search_records. Expected: rejected.
- [ ] Pass a limit below 1 or above 100. Expected: rejected.
- [ ] Attempt generic dispatch of create_record, update_record, or delete_record.
      Expected: rejected; no record is created, changed, or deleted.
- [ ] Verify ordinary chat phrases such as "покажи мне пример", "найди пример кода",
      "сравни два подхода" do not expose or trigger record search.
- [ ] Ask "сравни мои сохранённые анализы" or "учитывая мои записи о сне".
      Expected: read-only local search is available because the user explicitly refers to
      their own saved data.

## Provider-native tool-call parsing

- [ ] Parse a valid search_records tool call with query and optional limit.
      Expected: typed call with preserved provider call ID.
- [ ] Parse a valid create_record tool call with title, category, and notes.
      Expected: typed proposal only; no storage write.
- [ ] Reject unknown function names, missing call IDs, malformed JSON, unknown
      arguments, wrong argument types, empty required fields, and more than four calls.
- [ ] Reject search limits outside 1..100.
- [ ] With a supported provider/model, ask a question requiring personal records.
      Expected: search_records runs locally and the model answers using returned records.
- [ ] Return a tool_calls-only assistant message with null content. Expected: tool cycle
      proceeds without treating it as an empty assistant response.
- [ ] Return multiple search calls. Expected: each result uses its matching tool_call_id.
- [ ] Return malformed or unknown tool calls. Expected: fail closed; no local mutation.
- [ ] Ask the model to create, update, or delete a record without an explicit request.
      Expected: write tools are absent from the live request schema.
- [ ] Ask explicitly to create, update, or delete a record. Expected: only the relevant tool
      is exposed; it stages an encrypted proposal and does not mutate the archive before yes.
- [ ] Attempt more than two tool rounds. Expected: bounded rejection.
- [ ] Configure a provider/model that rejects tools parameters. Expected: one retry without
      tools, then ordinary chat completion.
- [ ] Ask an ordinary health question without mentioning saved personal records.
      Expected: the request contains no local search tool and no records are read.
- [ ] Ask "учитывая мои сохранённые записи, что важно о сне?" Expected: read-only search
      tools are offered and used only if the model decides they are relevant.
- [ ] Attempt search_records with an empty query. Expected: rejected; no record listing.
- [ ] Verify ordinary chat works when tools are disabled for the provider.

## Action proposal and confirmation

- [ ] Ask "запиши это" after a clear prior conversation. Expected: a structured create
      proposal is prepared; no archive write occurs before confirmation.
- [ ] Ask to create a record with missing title/category/details. Expected: proposal rejected
      or model asks for clarification; no empty record is staged.
- [ ] Ask to update a named saved record. Expected: model searches locally, requires one
      unique match and its exact ID, stages a before/after preview, and does not change the
      archive before confirmation.
- [ ] Ask to delete a named saved record. Expected: exact target is found uniquely and
      previewed; archive remains unchanged until explicit confirmation.
- [ ] Search for a generic term that returns multiple records, then request update/delete.
      Expected: no action is staged; VITAL asks the user to narrow the target.
- [ ] Try to update/delete using an ID from old chat history without a fresh search in the
      current request. Expected: rejected without staging.
- [ ] Confirm a create/update/delete proposal with "да". Expected: only the staged action runs.
- [ ] Decline a proposal with "нет". Expected: proposal is discarded and archive is unchanged.
- [ ] Restart the app with an action pending. Expected: encrypted proposal is restored and
      confirmation remains available.
- [ ] Try a second write action while one is pending. Expected: no second proposal overwrites it.
- [ ] Send negated requests such as "не удаляй запись" or "не сохраняй". Expected: the
      corresponding write tool is not exposed.
- [ ] Send an unrelated message while an action is pending. Expected: VITAL asks to resolve
      the existing proposal before continuing.
- [ ] Change the target record after an update/delete proposal but before confirmation.
      Expected: stale proposal is rejected and the newer record remains unchanged.
- [ ] Ask "не хочу, чтобы ты удалил эту запись" or "не сохраняй". Expected: corresponding
      write tool is not exposed.
- [ ] Simulate a local archive read failure. Expected: no proposal can overwrite or mutate data.

## Confirmation recovery and idempotency

- [ ] Create a contextual draft, close/reopen the app, and verify that the draft is restored.
- [ ] Confirm the same draft twice (including process restart between attempts). Expected:
      one record with the same stable ID, not duplicate records.
- [ ] Force a local storage write failure. Expected: no success message and draft remains.
- [ ] Force pending-action cleanup failure after a successful create. Expected: the write
      is reported as successful; after restart, confirming the restored action recognizes the
      exact existing record and does not create a duplicate.
- [ ] Force pending-action cleanup failure after a successful update. Expected: after restart,
      confirming the restored action recognizes the exact proposed snapshot as already applied
      instead of rejecting it as a stale edit.
- [ ] Retry a create action when its stable ID already belongs to a different record. Expected:
      fail closed without overwriting the existing record.
- [ ] Restore a malformed update/delete action without an original snapshot or with mismatched
      record IDs. Expected: restoration fails and new writes remain blocked until recovery.
- [ ] Decline a draft. Expected: pending draft is discarded and no record is created.
- [ ] Send an unrelated message while a draft is pending. Expected: VITAL asks to resolve
      the pending confirmation and does not silently discard it.

## Bounded Agent Planner V1

- [ ] Ask to update one clearly named saved record. Expected: the plan shows the successful
      local search first and the proposed update last; no archive mutation before confirmation.
- [ ] Ask to delete one clearly named saved record. Expected: the exact unique search is shown
      as a read step, followed by one delete proposal; user confirmation is still required.
- [ ] Ask for a new record without needing personal-record lookup. Expected: one-step plan
      containing only the proposed create action; no unnecessary local search.
- [ ] Ask a task that needs multiple local searches before one change. Expected: ordered read
      steps are preserved and shown before the single final write step.
- [ ] Simulate more than four successful read steps. Expected: plan stops at the five-step
      total limit and no write is staged.
- [ ] Return two or more write tool calls in one model response. Expected: reject the batch;
      no write is staged or committed.
- [ ] Return a write tool call followed by a search call in the same response. Expected:
      reject the invalid order before staging the write.
- [ ] After a write is staged, make the model request another search/tool round. Expected:
      stop model tool execution and return the staged plan for local confirmation.
- [ ] Confirm a plan. Expected: only its single final write action is applied locally; read
      steps remain read-only.
- [ ] Restore an encrypted pending action created before planner metadata existed. Expected:
      it is restored as a compatible one-step plan and remains confirmation-gated.
- [ ] Tamper with plan step kinds, order, count, or required write step. Expected: restore
      fails closed and the archive remains unchanged.
- [ ] Verify a normal conversational question creates no plan and exposes no local tools.

## Archive integrity

- [ ] Open the data library with an empty archive. Expected: valid empty state.
- [ ] Simulate unreadable ciphertext or a missing Keystore key. Expected: visible error;
      no operation may overwrite the existing archive.
- [ ] Update and delete a record, then reopen the app and verify the resulting archive.
- [ ] Export and re-import a backup. Expected: existing record IDs are not duplicated.

## Provider and response handling

- [ ] First explicit tool request to a supported provider/model marks its capability as
      supported; later matching requests use the cached result.
- [ ] First explicit tool request to a model that rejects tools parameters marks only that
      provider/model pair unsupported and retries once without tools.
- [ ] After a model is marked unsupported, ordinary chat continues without tool parameters.
- [ ] Switching to a different model does not reuse another model's capability status.
- [ ] OpenCode Zen does not receive tool parameters until its protocol is verified.
- [ ] Verify conversation entries persist stable message IDs and timestamps; legacy entries
      without those fields load with generated IDs and are rewritten on the next save.
- [ ] Compact a long conversation, restart the app, and verify summary anchor identity is
      preserved. Trim history beyond 300 messages and verify the retained tail remains usable.
- [ ] Clear the conversation and verify both transcript and summary anchor are cleared.
- [ ] Return a provider response larger than 2 MB. Expected: bounded error, no JSON parse or
      unbounded response accumulation.
- [ ] Run tools/ai_core_contract_checks.py. Expected: all static contract checks pass.
- [ ] Verify the GitHub Actions AI Core Contract Checks workflow runs on relevant changes.

- [ ] Test each configured provider with a known supported model.
- [ ] Test an unsupported model/API protocol. Expected: clear compatibility error, not
      a misleading empty assistant response.
- [ ] Trigger a response with finish_reason=length. Expected: continuation without repeating
      the already generated part.
- [ ] Revoke cloud consent. Expected: next request asks for consent and sends no prompt.

## Verification status

No Android build or device test is implied by this document. Record the device, Android
version, CodeAssist version, provider/model, and result for each executed test.
