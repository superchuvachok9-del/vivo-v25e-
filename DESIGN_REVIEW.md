# VITAL — Product UI/UX Audit & Full Redesign Direction

Date: 2026-12-07
Scope: current Android Jetpack Compose prototype in this repository.
Status: HISTORICAL DRAFT — superseded by the current Mineral & Forest implementation and the 2026-12-09 audit in `AUDIT.md`. Do not treat the dark graphite palette or the old prototype-state assessment below as current product decisions. Re-audit before reusing any recommendation.

## 1. Executive diagnosis

The current prototype does not fail because it needs another color pass. It lacks a coherent product hierarchy and a reusable design system. The screen is composed from repeated dark rounded rectangles, small labels, decorative symbols and generic placeholder copy. The result reads as a collection of demo widgets rather than a considered health product.

The current implementation is also functionally misleading: several controls look actionable but have empty callbacks; the AI send action only changes local UI state; no health records are persisted; and no actual metrics exist. The design must never fabricate health values or imply that AI analysis is connected when it is not.

## 2. Current implementation audit

### Visual hierarchy and layout
- Home screen gives near-equal visual weight to the brand, slogan, decorative orb, AI card, four category tiles and a generic daily-plan block. There is no single clear first task.
- Repeated cards create a long, monotonous scroll. The same radius, surface treatment and border are used for almost every element.
- The decorative glowing orb has no data meaning and consumes space that should communicate product state or a useful action.
- Empty categories are presented as tiles with generic subtitles, not as deliberate empty states with a clear next step.
- Section labels are tiny and numerous; uppercase English eyebrow labels mixed with Russian content create visual noise.
- Screen layouts do not establish a consistent top app bar, content rhythm, or clear relationship between page title, context, actions and content.

### Typography and accessibility
- Several secondary labels use 8–11sp. This is too small for essential interface copy and hard to read on a phone.
- Weight, size and tracking are used decoratively rather than as a consistent type scale.
- Contrast is not systematically checked. Muted green-grey copy on near-black can become difficult to read.
- Custom clickable elements do not consistently guarantee 48dp touch targets or accessible labels.

### Color and components
- Green is used for brand, decoration, selected navigation, labels, icons and actions. It no longer communicates priority or status.
- Cards rely on dark green fills plus visible borders, making the interface feel heavy and boxed-in.
- Unicode characters are used as icons; their shape, baseline and stroke vary by font/device.
- Custom controls do not have a documented interaction, focus, disabled, pressed or error state.

### Information architecture and interaction
- “Здоровье” and “Данные” currently overlap. Their purpose needs to be explicit:
  - Здоровье = interpreted overview, timeline, trends and relationships.
  - Данные = source records, documents, manual entries and import management.
- The AI page is an empty panel with a composer, not a conversation experience. It has no message history, clear attachment flow, source presentation or honest disconnected state.
- “Добавить данные” and several category rows have no real action.
- The profile contains settings as static rows with no behavior.
- The five-tab navigation exists, but page destinations are not complete product areas.

### Code and maintainability
- Most of the UI is in one large MainActivity.kt file.
- Design tokens, components, navigation, screen layouts and interaction state are mixed together.
- There is no shared component catalogue or documented spacing/type/color system.
- The current module manifest declares only the base Compose/Material 3 dependencies; no persistence, navigation, image/document intake, or AI service is wired.
- This is a visual prototype, not yet a working health application. UI copy must be honest about that.

## 3. Reference research and lessons

### ŌURA — Instrument redesign case study
Reference: https://www.instrument.com/work/oura-app
Useful lessons:
- Progressive disclosure: show the most relevant signal first, reveal detail only when requested.
- A semantic color system: colors have stable meanings instead of being decoration.
- Three visualization depths: quick glance, focused metric detail, and deep historical exploration.
- A unified grid, refined typography and simplified component language.
Do not copy ŌURA's brand or exact screens. Apply the principles to VITAL's broader health record use case.

### WHOOP — Home and long-term health separation
References:
- https://support.whoop.com/s/article/Navigating-the-WHOOP-Mobile-and-Web-App?language=en_US
- https://www.whoop.com/us/en/thelocker/the-all-new-whoop-home-screen/
Useful lessons:
- A small number of key signals can lead the home screen.
- Each summary should lead to a deeper detail view.
- Daily actions and long-term health trends should not compete on the same level.
- A user should be able to customize what is surfaced.
VITAL must not invent WHOOP-like scores when no device or record data is available.

### Apple Health / Apple chart guidance
Reference: https://developer.apple.com/design/human-interface-guidelines/charting-data
Useful lessons:
- Charts should answer a real question, not decorate the screen.
- Use familiar chart types and consistent visual language.
- Summarize the key message in plain language before asking the user to interpret a chart.
- Let users reveal more detail progressively; use a list or table when a chart adds no value.

### Android accessibility guidance
Reference: https://developer.android.com/design/ui/mobile/guides/foundations/accessibility
Design constraints:
- Essential body text should not fall below 12sp.
- Target at least 4.5:1 contrast for text.
- Interactive targets should be at least 48dp.
- Icons and images need meaningful accessibility descriptions; decorative elements should be hidden from assistive technology.

## 4. New creative direction: VITAL — Quiet Precision

Keep the already selected hybrid style and balanced home density, but stop using “black + green neon” as the whole identity.

The new direction is a premium, calm, editorial health interface:
- Dark, neutral graphite/forest base; not pitch black.
- Warm off-white primary text and restrained secondary text.
- Muted mint as the brand accent; brighter lime reserved for one primary action or a genuinely positive state.
- Amber and coral reserved for attention/abnormal states, with text labels and icons as well as color.
- Soft surface layering and whitespace instead of outlining every card.
- Strong typography and a consistent 4/8dp spacing grid.
- Real vector icons with consistent stroke and optical size; no emoji or arbitrary Unicode glyphs.
- Motion should clarify transitions and state changes, not act as decoration.

### Suggested starting tokens
These are starting values to validate on-device, not immutable final colors:
- Background: #0D1210
- Elevated surface: #151D18
- Secondary surface: #1B2620
- Primary text: #F2F4EF
- Secondary text: #A7B2AA
- Muted text: #7D8981
- Brand mint: #9BD8B0
- Primary action: #C5EF83
- Attention: #E8B96A
- Critical: #E27D79
- Divider: #28352D

### Type scale
- Display / hero: 30–34sp, medium/bold, limited to one short message.
- Page title: 26–30sp.
- Section title: 18–21sp.
- Body: 14–16sp.
- Secondary: 12–13sp.
- Metadata: 11–12sp only when nonessential.
- Avoid 8–10sp copy in product UI.

### Shape and spacing
- Main content horizontal inset: 20–24dp.
- Standard spacing steps: 4, 8, 12, 16, 20, 24, 32dp.
- Standard card radius: 16–20dp; hero surfaces may use 22–24dp.
- Do not give every row its own large card. Use grouped lists and separators where appropriate.
- Every interactive control: at least 48dp hit area.

## 5. New information architecture

Keep five primary destinations:
1. Главная
2. AI
3. Здоровье
4. Данные
5. Профиль

Their responsibilities must not overlap.

### Главная — personal daily overview
Order:
1. Compact top bar: VITAL wordmark, date/context, profile/notifications action.
2. Human greeting and concise page heading.
3. Personal overview block:
   - If the user has records: show only supported, current, sourced signals and the date of the latest update.
   - If no records: show a deliberate onboarding empty state and one clear action to add the first record.
4. Compact AI entry point with a real route into chat; do not make a huge nested card.
5. Recent timeline / recent updates, only when data exists.
6. Shortcuts to common data areas, visually secondary.
7. Insights appear only when enough verified data exists; otherwise do not show a fake “daily plan”.

### AI — conversation-first experience
- Dedicated conversation surface, not a promotional card.
- Calm empty state with a short explanation and 3–4 useful starter prompts.
- Composer fixed to the bottom, with attach/add action, multiline input and send action.
- Conversation bubbles with clear distinction between user and assistant.
- Source/citation area for research-backed answers.
- Explicit states: offline/not configured, loading, error, answer, safety warning.
- Personal data context must be visible and controllable; never silently imply the AI has read records it has not received.
- Medical uncertainty and safety explanations should be readable, not hidden in tiny footnotes.

### Здоровье — interpretation and timeline
- Summary of the user's own records, not a second file cabinet.
- Timeline of events: lab result, medication change, symptom note, measurement, nutrition or device data.
- Trends and relationships only when supported by sufficient records.
- Separate confirmed facts from AI-generated possible associations.
- Filters and date range for exploration.
- No fabricated overall health score.

### Данные — record library and intake
- One prominent “Добавить” action.
- Add flow: document/photo, medicine, measurement, food, symptom/note, connected device, manual entry.
- Search and category filters.
- Records grouped by type and date, with source, timestamp, units and verification state.
- Extracted medical values remain “needs review” until user confirms them.
- Empty states explain what can be stored without forcing the user to add everything.

### Профиль — identity, preferences and control
- Optional personal profile.
- Region and medical context, defaulting to Russia as the initial target market, with wider CIS/EU support planned.
- App language defaults to English but follows device language automatically; user can override manually.
- Privacy and data permissions.
- Backup/sync status.
- Notification preferences.
- Export and delete controls.
- Avoid displaying nonfunctional settings.

## 6. Reusable screen and component system

Implementation should be separated into:
- theme/tokens
- navigation/root shell
- shared top bar and bottom navigation
- buttons, icon buttons, chips, grouped list rows, cards and empty states
- AI conversation components
- health metric and timeline components
- record intake and review components
- individual screen files

Components must support consistent loading, empty, error, disabled, selected and pressed states. Keep state and business logic outside visual components where practical.

## 7. Quality gates before calling the redesign complete

### Visual
- Review all five tabs, not only Home.
- Test on the actual target phone and at multiple font scales.
- No clipping, awkward line breaks, misaligned baselines or inconsistent card widths.
- Avoid decorative charts, meaningless scores and redundant cards.
- Check dark theme contrast and semantic color consistency.

### UX
- Every visible action has a real destination or is clearly disabled/not yet available.
- Home makes the next useful action obvious.
- “Здоровье” and “Данные” have distinct roles.
- The AI composer and add-data entry points are easy to find.
- Empty states are intentional and helpful.

### Technical honesty
- Do not claim that chat, storage, OCR, integrations or reminders work until they are connected and tested.
- Do not present placeholder data as real health information.
- Preserve the existing CodeAssist native project format; do not convert it to Gradle without a deliberate migration decision.
- Build and run on-device after each substantial implementation stage.
