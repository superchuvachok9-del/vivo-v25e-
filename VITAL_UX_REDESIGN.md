# VITAL — Product UX audit and redesign

## Why the current experience feels disorganized

This audit is based on the current Compose screens and navigation in `MainActivity.kt`, `HomeScreen.kt`, and `HealthDataScreens.kt`, plus the existing encrypted `HealthMemoryStore`.

### Findings

1. **Overlapping destinations.** The bottom bar exposes both “Здоровье” and “Данные”, but both are views over the same health-record archive. Users must guess whether a measurement belongs in Health or Data.
2. **Home repeats the same routes.** The current home screen contains a large AI promotion, archive counters, latest-record card, category shortcuts, an “all data” link, and another add-record action. Several elements lead to the same destination.
3. **Nutrition is not a real feature yet.** “Питание” is currently only a generic category in the health-record form. There is no food diary, meal structure, daily calorie target, macro target, or calculation workflow.
4. **Health is too broad and vertically long.** The screen mixes last measurement, archive counts, trends, reminders, and recent history. These are related, but they need clearer grouping and a more direct route to the record library.
5. **Data entry is generic.** A single record model and form cannot adequately represent food entries, laboratory results, medications, measurements, and subjective notes. Nutrition must have its own structured model.
6. **Visual hierarchy is too card-heavy.** Large headings, decorative eyebrow labels, large gaps, and repeated card containers make simple tasks feel longer than they are.
7. **No clear primary daily loop.** VITAL does not yet make the most common actions obvious: check today, log a meal, review a trend, ask AI, or add a health record.

## Proposed information architecture

Keep five primary destinations to avoid a crowded six-item bottom bar:

1. **Главная** — concise daily overview and shortcuts to the most frequent actions.
2. **Питание** — a dedicated food diary and KБЖУ calculator.
3. **AI** — conversation, with explicit controls for whether personal records may be used.
4. **Здоровье** — two clear internal sections: “Обзор” and “Библиотека”. This merges the current Health and Data destinations without deleting either capability.
5. **Профиль** — AI provider/model, privacy, backup/import, reminders and app settings, grouped by purpose.

## Nutrition V1

- Local, encrypted nutrition archive separate from the health-record archive.
- Daily log grouped into breakfast, lunch, dinner and snacks.
- Manual food/portion entry with calories, protein, carbohydrates and fat.
- Calories can be calculated from macros using 4/4/9 kcal per gram when the user leaves the calorie field blank.
- Daily totals and remaining amounts against user-configured targets.
- A calculator for estimated energy needs using user-entered age, sex, height, weight, activity and goal. The estimate is explicitly labelled as an estimate; users can override calories and macros manually.
- Day navigation and a clear empty state.
- No invented food database, barcode catalogue, photo recognition, or medical claims. These can be integrated only when a reliable data source and verification flow exist.

## Interaction rules

- One primary action per screen; secondary actions are visually quieter.
- Show common actions immediately and reveal advanced settings only when requested.
- Keep labels literal and consistent.
- Avoid duplicated routes and duplicate add buttons.
- Distinguish an estimate from a user-entered target and from logged facts.
- Never send nutrition or health records to AI automatically. Existing explicit privacy controls remain in force.
- Preserve the existing encrypted health archive and CRUD behavior.

## Follow-up interaction improvements

The first navigation and nutrition pass exposed a second usability issue: tall forms were being presented inside compact alert dialogs. On phone-sized screens, this made the content scroll inside a constrained modal while the primary action stayed at the bottom of a crowded layout.

The follow-up pass changes the interaction pattern:

- Health record creation/editing uses a near-full-height form with a dedicated scroll area and persistent bottom actions.
- Health record type selection uses a compact two-column choice layout instead of a horizontally scrolling row of long labels.
- Form validation errors are kept separate from archive/storage errors. A bad field no longer incorrectly marks the encrypted archive as unavailable or permanently disables saving.
- Food creation/editing uses the same full-height pattern, with macro fields grouped together and the primary action always visible.
- Existing food entries can be tapped and edited without creating a duplicate record; their stable IDs are preserved.
- The target calculator uses a guided full-height layout and clearly distinguishes a calculated estimate from a manually configured target.
- The health archive screen is labelled “Библиотека” to match its location inside the Health destination.
- Profile backup/import actions are grouped separately from destructive archive deletion, which now has a visually distinct “ОПАСНАЯ ЗОНА” section.
- The Health overview header no longer uses a decorative AI orb; its subtitle now describes the actual contents of the screen.
- Nutrition forms report storage failures without discarding the user's input or closing the form.
- Profile no longer contains a second, separate AI provider editor. Its AI connection card opens the canonical AI destination, so provider/model/key changes have one source of truth.
- Reminder creation uses a near-full-height form with a dedicated scroll area, clear date/time grouping, a daily-repeat explanation and persistent save/cancel actions.
- Reminder date and time are selected with native Android pickers rather than requiring users to type formatted values manually.
- AI provider setup is now a near-full-screen workspace with its own scrolling content and a persistent save/close footer; it no longer competes with the chat in a cramped alert dialog.
- AI connection settings close only after a successful save, keeping invalid or incomplete configuration visible for correction.
- The Health library already provides text search across title, value, unit, notes, category, source and date, category filters, sort order and inline edit/delete actions; this pass preserves those behaviors rather than duplicating them elsewhere.
- Library entries now open a dedicated detail view with the full note, source, date and user-verification state; edit and delete are available from that view without crowding every list row.
- The Home AI entry is reduced to a compact contextual shortcut instead of a large promotional hero, keeping nutrition and health information visually primary.

These changes preserve the existing local encrypted storage and do not add automatic AI access to health or nutrition records.

## Reference research

- MyFitnessPal Today: puts diary, calories, macros and meal logging at the center; offers a single quick-add path and repeat-yesterday workflow. https://support.myfitnesspal.com/hc/en-us/articles/39985611667341-Your-Today-tab
- Cronometer: clear macro totals, food logging and nutrient detail; barcode/search/photo/voice are input methods, not separate destinations. https://cronometer.com/features/track-food.html
- MacroFactor: emphasizes fast food logging, quick edits, favorites, multi-add and a configurable dashboard. https://macrofactor.com/macrofactor/
- Lifesum: meal-oriented diary, tracked items, quick tracking, custom foods and recipes. https://help.lifesum.com/en/article/traditional-food-tracking-4nzcd7/
- Nielsen Norman Group on progressive disclosure: keep frequent tasks visible, move rare/advanced controls behind clear secondary actions, and avoid too many disclosure levels. https://www.nngroup.com/articles/progressive-disclosure/
- Systematic review of mHealth usability heuristics: minimize irrelevant information, avoid long dialog sequences, use clear options and reduce overload. https://journals.sagepub.com/doi/full/10.1177/20552076241253539

## Visual design direction — VITAL 2.0

The next design pass intentionally moves beyond form layout. VITAL should feel like a calm, tactile personal dashboard rather than a clinical data-entry utility.

### Design principles
- **Editorial hierarchy:** fewer generic section labels, stronger typography, expressive short headlines and clear visual rhythm.
- **Signature forest surfaces:** deep mineral/forest gradients for important daily context, warm mineral backgrounds for supporting information, and restrained lime highlights.
- **Data as visual objects:** progress dials, macro markers, trend lines and timeline elements should communicate status at a glance instead of repeating values in stacked text cards.
- **Contextual actions:** actions appear next to the thing they affect; avoid generic lists of buttons and duplicate routes.
- **Progressive depth:** overview first, details and editing only when a user opens an item. Forms remain task-specific tools, not the primary visual identity of the product.
- **No fake intelligence:** never invent a health score, status, trend or recommendation to make the screen look richer.

### Implemented visual pass
- Home rebuilt as a daily editorial dashboard: forest-gradient daily rhythm hero, calorie progress dial, compact macro tiles, personal health history and two contextual quick actions.
- Health overview now has a distinctive forest hero with the latest real measurement and archive context integrated into one composition.
- Nutrition now has a separate visual identity: “Nourish” editorial header and a forest energy panel for daily calories, remaining target and progress.
- The stock Material bottom bar is replaced by a custom floating VITAL navigation: four quiet destinations around a distinct central AI action, with a compact active-state marker.
- Existing encrypted data models, navigation destinations and explicit AI privacy rules remain unchanged.

This is the beginning of a visual-system redesign, not a claim that every screen is finished. Profile, AI workspace, library details, meal diary rows and form interactions still need to be brought into the same design language.
 
## Delivery status and next steps

Completed in source:
1. Introduced the dedicated encrypted nutrition data model, diary and target calculator.
2. Added the Nutrition destination and merged Health + Data into a single Health hub with “Обзор” and “Библиотека”.
3. Simplified Home and removed duplicate routes/category grids.
4. Reworked health record, food-entry and nutrition-goal forms for phone-sized screens.
5. Added source-contract checks for navigation, encryption, backup/restore, macro math, form layout and editing behavior.

Still required:
1. Continue simplifying Health and Profile hierarchy and unify remaining dialog patterns.
2. Add verified food search/favorites/recipes only when a reliable data source is selected.
3. Run a full CodeAssist Kotlin build and test navigation, keyboard behavior, form scrolling, backups and CRUD on a physical Android device. GitHub source-contract checks are not a substitute for Android compilation or device testing.

## VITAL 2.0 — full-surface interaction pass

The next implementation pass carries the visual language into the remaining high-traffic destinations:

- **Nutrition diary:** adds one-tap “Вчера / Сегодня” date shortcuts and distinct meal identities with compact entry counts. Existing date navigation, manual food values, edit/delete, encrypted storage and explicit privacy boundaries remain intact.
- **Health library:** adds a forest-toned archive summary showing total records, current filtered count and the number explicitly verified by the user. It does not infer a medical status from the archive.
- **AI workspace:** replaces the generic chat title with a provider-aware workspace header and adds a privacy-oriented starting cue. Existing confirmation gates, consent handling, encrypted history and staged local actions are preserved.
- **Profile:** becomes a visual control center with a live AI connection indicator and clear local-storage context; backup, restore and destructive actions remain separate.

Source-contract coverage was expanded for these interactions. The checks are structural regression checks only: they do not compile Kotlin or verify layout on a physical Android device.
