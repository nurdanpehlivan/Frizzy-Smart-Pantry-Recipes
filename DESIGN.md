# Frizzy design direction

Frizzy helps a household eat what it buys before it goes off. The interface should feel like a
calm, clean kitchen: white surfaces, real food, one green, and a mascot who speaks up only when
something needs doing. This file is the design direction for antislop (R-37). Every UI change
follows it; anything not covered here gets a one-line reason in the PR.

## Design read

- **Kind:** Android app, Jetpack Compose, phone first (360–430 dp wide), light theme with a working dark theme.
- **Audience:** households in many countries (EN, TR, DE, ES, FR), opening the app a few seconds at a time, often one-handed in the kitchen.
- **Visual language:** white base, Frizzy green as the only accent, food shown as photos or one-style line icons, freshness rings as the identity motif.
- **Dials:** ENERGY 2 (balanced), RHYTHM 2 (mostly consistent), MOTION 1 (feedback on user actions only).

## Identity motif

1. **Freshness ring.** A ring around every food image shows how much shelf life is left. Green, amber, red by status, grey track. It is the one visual element unique to Frizzy, so it is used for food only, never as decoration elsewhere.
2. **Frizzy the mascot.** Appears in at most one place per screen: the daily summary, an empty state or a tip. Never as a logo filler or loading spinner.
3. **Growing sprout.** The sprout on Frizzy's head shows the waste-free streak in four stages: Filiz (day 1), Fidan (day 7), Gür (day 14), Çiçek (day 30). Throwing food away moves it back one stage, never to zero. The mascot everywhere shows the household's current stage. The statistics screen shows the four stages as a track with the next step in plain words ("2 gün sonra filiz gürleşecek"). Stages are the only reward; no confetti, badges or points.

## Color

Max 2 core colors plus 1 accent (R-29). Neutrals do not count.

| Token | Light | Use |
|---|---|---|
| `bg` | `#FFFFFF` | Screen background |
| `surfaceSoft` | `#F5F3EF` | Image tiles, search field, icon buttons |
| `ink` | `#1F2421` | Text, icons |
| `inkSub` | `#4E5651` | Secondary text (7.3:1 on white) |
| `rule` | `#ECE9E3` | Dividers, outlines |
| `green` | `#1F8A48` | Primary actions, active tab, streak, success |
| `greenSoft` / `greenInk` | `#E8F5EC` / `#145A30` | Mascot cards, secondary green buttons |
| `red` | `#C93C2D` | Only for food that expires today or tomorrow, and the unread badge |
| `amber` (ring) / `amberText` | `#E3A21A` / `#B5730C` | Only for food expiring in 2–3 days |
| `chart.rescued` / `chart.wasted` | `#1F8A48` / `#EA580C` | Eaten and thrown away in charts and the week strip. Green and orange, not red: the pair stays apart for colour-blind eyes, and red keeps its one meaning (urgent). |

Dark theme mirrors these tokens, calmer: a green-tinted charcoal page (`#121614`) with each layer a step lighter (cards above the page, never below), off-white text (`#E6E9E7`), one muted green (`#57B97F`) for buttons, rings and charts, and softened status colours (red `#E5776B`, amber `#E0B24A`). No neon, and no big bright blocks: the rescue card turns deep green (`#1D4A30`) with light text. Every text pair is at least 6:1. Both themes must work fully (R-34).

The mint (`greenSoft`) card appears on two screens only: the pantry summary and the statistics streak. Everywhere else tops of screens sit on plain white, so the mint stays a signal, not a template.

## Typography

- One family: **Nunito** (already shipped). Weights 500, 700, 800.
- Scale (sp): 32 screen title, 19 section title, 16.5 list item, 14 meta, 13 small secondary text (`bodySmall`), 12 nav label. The two smallest Material sizes are raised a point for readability.
- Sentence case everywhere. No all-caps labels and no letter-spaced eyebrows (R-06).
- Numbers that matter (streak, minutes, servings) are set large in 800 with a small label under them, one per screen at most.

## Shape and depth

Tokens live in `core/ui/.../designsystem/Tokens.kt`. Screens use the names, never a raw number.

| Radius | Value | Role |
|---|---|---|
| `FrizzyShapes.XS` | 4 dp | Bars, swatches, shelf lines |
| `FrizzyShapes.S` | 8 dp | Status tags ("Yarın"), small badges |
| `FrizzyShapes.M` | 12 dp | Inputs, row highlights, small tiles |
| `FrizzyShapes.L` | 16 dp | Cards and buttons |
| `FrizzyShapes.XL` | 20 dp | Bottom sheets |

Spacing is on a 4 dp grid (`FrizzySpacing`: XS 4, S 8, M 12, L 16, XL 20, XXL 24); every screen's side margin is `FrizzySpacing.ScreenEdge` (20 dp).

- No shadows on cards or list rows (R-12). The bottom bar has a top hairline instead of a shadow.
- Lists are rows separated by 1 dp `rule` lines. A card is used only for content that must stand out: the pantry summary, the rescue recipe and a mascot tip.

## Components (core:ui, package `designsystem`)

Every visible building block comes from here; screens compose them instead of styling their own. Material 3 stays underneath only for the theme and plumbing (dialogs, snackbars, text fields).

- **Buttons** (`Buttons.kt`): `FrizzyButton` (main action, green fill), `FrizzyTonalButton` (soft green), `FrizzyOutlinedButton` (hairline), `FrizzyTextButton` (green text). All give a little under the finger (scale 0.97, 120 ms). `ButtonLabel(icon, text, large)` is the icon-and-label face; `large` for a screen's tall main actions. Labels say exactly what happens ("Kilere ekle", "Tarif al"). No trailing arrows (R-08).
- **Rows** (`Rows.kt`): `ListRow` (optional leading picture, title, subtitle, optional trailing; tappable; at least 56 dp), `SectionTitle` (small grey title above a group, optional trailing action), `FrizzyLinkButton` (a text link aligned with the text above, 48 dp target). Settings are built from `SelectRow` (name left, current choice right in green, a menu of choices on tap), `SwitchRow` and `RowDivider`, like the phone's own settings: no cards, segmented buttons or chips.
- **Swipe actions** (`SwipeActions.kt`): `SwipeActionsRow` for every swipeable row. Right runs the positive action (pantry: eaten, green), left the destructive one (pantry: thrown away; shopping: delete; red), each on a solid colour with icon and label, also offered to TalkBack. Destructive swipes come with an undo snackbar, or ask first when the thing can't be made again (a saved recipe), and then the row slides back if the user cancels. Swipes are invisible, so the first row plays a hint (slides to show what is behind it) on every visit until the user has swiped on that screen once (`SwipeHint`). A swipe is never the only way: the same action is in the item's detail (pantry item sheet, recipe screen) or in a long-press menu (shopping list).
- **Tabs** (`Tabs.kt`): `FrizzyTabs`, text tabs with a 3 dp green underline. Replaces chips and segmented buttons for filters.
- **Food pictures** (`FoodIcons.kt`, `FoodImages.kt`): `FoodIcon(emoji)` draws the Fluent 3D picture for the food (MIT, bundled), falling back to a line icon. 3D pictures are for food in lists and cards only; illustrations use the mascot's line style.
- **Common** (`common/`): `ScreenHeader`, `ShelfieTopBar`, `ShelfieCard`, `HighlightCard` (the mint card), `GlassIconButton`, `MemberAvatar`, `FreshnessRing`.
- **Mascot** (`mascot/`): `Frizzy` (moods and the sprout), `SproutMark`, `OpenFridge` (the scan screen's illustration, drawn in Frizzy's outline and greens).
- **Nav bar**: 4 tabs plus a scan action inside the bar. The active tab gets green label and icon and a 3 dp top bar. No pill indicator, no floating button.

## Statistics screen ("Katkın")

Each visual answers one question, so nothing repeats:

1. **Streak card** (the screen's one mint card): the streak number with Frizzy at the current sprout stage.
2. **Week strip** (Mon to Sun): one short bar per day, green for waste-free, orange for a day with waste, grey for days ahead; today's name in bold.
3. **Sprout track** (Filiz, Fidan, Gür, Çiçek): the stages, and one line on the next one ("11 gün sonra Çiçek"); the rule opens on a tap.
4. **Eaten share**: one big green percentage with a green and orange bar.
5. **Statement**: the period's numbers as rows, label left, value right; money rows open their breakdown. With nothing marked in the period, no rows of zeros: the hint and a "Tüm zamanlara bak" link.
6. **8-week chart**: one stacked bar per week, eaten in green with waste on top in orange; tap a week for its numbers, or switch to a table.
7. **"Nasıl hesaplanıyor?"**: the method opens on demand, not as a paragraph (R-17).

## Launch screen

Android 12+ shows Frizzy alone on the page colour (white, or charcoal at night), the same colour the first screen draws on, so launch flows into the app without a flash or an icon circle.

## Premium

Woven in the way calorie and habit apps do it, never nagging:

1. **Once, after onboarding**: a full-screen offer like other apps' paywalls (close ✕, what Premium gives, the plans, one trial button, "Şimdi değil"). Plans show before there is an account; starting then creates one. It never opens by itself again.
2. **Near a free limit**: when one free recipe or scan is left, or none, a line says so where it's used (under "Tarif al", above the scan buttons) with a "Premium ile günde 50" link (`AiAllowanceLine`). Not a meter on every visit.
3. **At a limit**: `PremiumNudge` explains which limit and what Premium gives (scans, recipes, family size).
4. **Always findable**: the Premium card at the top of Settings.

Never a pop-up on launch, never a crown in a header, no emoji on the buy button.

## Content rules

- No emoji in the UI or in data shown as images.
- No middle-dot strings. Write "4 adet, buzdolabında", not "4 adet · Buzdolabı".
- No em dashes in UI copy (R-02).
- Every estimate is labelled and explained: savings and CO₂ get a "Nasıl hesaplanıyor?" link (R-17).
- Copy speaks to the user plainly: "Bugün 3 ürün seni bekliyor", not marketing language.

## Motion

- Mostly in answer to an action: button presses, checking an item, opening the sprout rule or the method. Max 450 ms, short and quiet.
- Respects the system "remove animations" setting.
- No entrance animations on screens or list items. The mascot's idle float and blink are the one ambient motion.

## Accessibility floor

- Touch targets at least 48 dp (R-03).
- Text contrast WCAG AA (R-25). Status is never color only: rings come with "bugün", "yarın", "3 gün" text.
- Every icon-only button has a content description. TalkBack reads a ring as "Domates, raf ömrünün yüzde 8'i kaldı".
- Every data screen has empty, loading and error states (R-27). Empty states use the mascot and one action.

## Reference products

Calorie trackers such as Foodvisor and Cal AI are a reference for photo-first logging, one focal number per screen and white space. Frizzy borrows those patterns, not their visuals (R-30).
