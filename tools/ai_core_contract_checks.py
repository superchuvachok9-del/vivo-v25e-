#!/usr/bin/env python3
"""Static regression contracts for VITAL's Android AI core.

These checks do not replace Kotlin compilation or on-device tests. They guard
critical source-level privacy, planning, persistence and recovery boundaries
in the CodeAssist-native project without imposing a Gradle conversion.
"""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]

def source(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        raise AssertionError(f"Required source file is missing: {path}")
    return file.read_text(encoding="utf-8")

def require(condition: bool, message: str) -> None:
    if not condition:
        raise AssertionError(message)

provider = source("app/src/main/kotlin/com/example/vital/AiProvider.kt")
engine = source("app/src/main/kotlin/com/example/vital/AiToolEngine.kt")
screen = source("app/src/main/kotlin/com/example/vital/AiScreen.kt")
memory = source("app/src/main/kotlin/com/example/vital/AiMemory.kt")
archive = source("app/src/main/kotlin/com/example/vital/HealthMemory.kt")

checks = [
    ("stable message IDs are persisted", '"id", message.id' in provider and 'item.optString("id")' in provider),
    ("legacy messages receive IDs", 'UUID.randomUUID().toString()' in provider and 'timestamp_ms' in provider),
    ("request trimming preserves message identity", 'AiChatMessage(message.role, content, message.id, message.timestampMillis)' in provider),
    ("memory trimming preserves message identity", 'AiChatMessage(message.role, message.content.takeLast(remaining), message.id, message.timestampMillis)' in memory),
    ("conversation compaction uses a stable anchor", 'conversation_summary_through_id_v1' in memory and 'indexOfFirst { it.id ==' in memory),
    ("clearing a conversation clears its summary", 'remove("conversation_summary_through_id_v1")' in provider),
    ("tool schemas reject extra arguments", 'additionalProperties", false' in provider),
    ("OpenCode tools stay disabled pending verification", 'settings.providerId != "opencode"' in provider),
    ("tool capability is cached per model", 'tool_support_v1_' in provider and 'toolCallingKnownUnsupported' in provider),
    ("unsupported tool parameters fall back to ordinary chat", 'markToolCallingUnsupported(context, settings)' in provider and 'remove("tool_choice")' in provider),
    ("successful tool requests mark capability supported", 'markToolCallingSupported(context, settings)' in provider),
    ("AI settings display provider/model compatibility", 'Инструменты модели:' in screen and 'toolCallingStatus' in screen),
    ("tool loop has a bounded response size", 'output.length + count <= 2_000_000' in provider),
    ("planner caps read steps", 'precedingSteps.size <= 4' in engine),
    ("planner requires exactly one final write step", 'planSteps.count { step -> step.kind == "write" } == 1' in engine and 'planSteps.lastOrNull()?.kind == "write"' in engine),
    ("provider enforces read-before-write ordering", 'writeCallIndex' in provider and 'calls.drop(writeCallIndex + 1).isNotEmpty()' in provider),
    ("provider stops tool execution after staging", 'finalReason = "action_staged"' in provider),
    ("writes are staged, not directly dispatched by the provider", 'AiToolEngine.stageModelAction(' in provider and 'HealthMemoryStore.save(' not in provider),
    ("UI uses explicit local confirmation", 'AiToolEngine.confirmPendingAction(context)' in screen and 'AiToolEngine.discardPendingAction(context)' in screen),
    ("restored plans validate their shape", 'planSteps.all { step -> step.kind in setOf("read", "write")' in engine),
    ("record archive reads fail closed", 'fun loadResult(context: Context): Result<List<HealthRecord>>' in archive),
    ("archive writes use strict encryption", 'AiProvider.encryptLocalResult(array.toString())' in archive),
    ("save intent is explicit-only", 'fun requestedModelActions(text: String)' in engine and 'deniesSearch' in engine),
]

failed = []
for label, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}  {label}")
    if not ok:
        failed.append(label)

if failed:
    print(f"\n{len(failed)} contract check(s) failed.", file=sys.stderr)
    sys.exit(1)

print(f"\nAll {len(checks)} static AI-core contract checks passed.")
