# V25e Experience

A safe Android home-screen experience concept for vivo V25e, built with Kotlin and Jetpack Compose.

## Current milestone

- Dark glass-inspired home screen.
- Live clock and Russian date.
- Interactive visual quick-setting tiles (UI demo only; they do not change Android system settings).
- App icon grid and dock concept.
- No root, bootloader unlock, firmware flashing, or system partition changes.

## CodeAssist project

The source is designed for the existing native CodeAssist Android project using package:

`com.example.vivov25e`

Copy `app/src/main/kotlin/com/example/vivov25e/MainActivity.kt` into the matching source location in that project. Keep the existing CodeAssist `module.toml` and platform metadata unchanged.

## Important

This is currently an app-screen prototype, not yet a default launcher or a real Dynamic Island overlay. Those will be separate milestones and will require Android permissions and explicit user setup where applicable.
