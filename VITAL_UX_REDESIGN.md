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

## Reference research

- MyFitnessPal Today: puts diary, calories, macros and meal logging at the center; offers a single quick-add path and repeat-yesterday workflow. https://support.myfitnesspal.com/hc/en-us/articles/39985611667341-Your-Today-tab
- Cronometer: clear macro totals, food logging and nutrient detail; barcode/search/photo/voice are input methods, not separate destinations. https://cronometer.com/features/track-food.html
- MacroFactor: emphasizes fast food logging, quick edits, favorites, multi-add and a configurable dashboard. https://macrofactor.com/macrofactor/
- Lifesum: meal-oriented diary, tracked items, quick tracking, custom foods and recipes. https://help.lifesum.com/en/article/traditional-food-tracking-4nzcd7/
- Nielsen Norman Group on progressive disclosure: keep frequent tasks visible, move rare/advanced controls behind clear secondary actions, and avoid too many disclosure levels. https://www.nngroup.com/articles/progressive-disclosure/
- Systematic review of mHealth usability heuristics: minimize irrelevant information, avoid long dialog sequences, use clear options and reduce overload. https://journals.sagepub.com/doi/full/10.1177/20552076241253539

## Delivery order

1. Introduce the dedicated nutrition data model and calculator.
2. Add the Nutrition destination and merge Health + Data into a single Health hub.
3. Simplify Home to remove duplicated routes and marketing-heavy blocks.
4. Rework remaining screen hierarchy and common components.
5. Add regression checks for encryption, date filtering, macro math, and navigation; then compile and test on device in CodeAssist.
