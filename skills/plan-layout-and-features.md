# Plan: Multi-Calci layout and features

Written 2026-12-11, after the owner sent five reference screenshots. Read with
`design.md`, which holds the current direction and the measured contrast.

## 1. What the five references are

They are two different products, not one.

**A. A fraction and graph calculator (shots 1 to 3)**

- Shot 1, tablet: two panes side by side. Left is a plot of `y = sin(x)` with
  axes from -2pi to 2pi and a bottom toolbar (trace, grid, zoom out, zoom in,
  settings). Right is a fraction keypad with its own expression line
  `3/4 + 2/5 = 23/20 = 1 3/20`, three tabs (Fraction, Convert, Simplify), and a
  keypad whose operator column is filled orange while the digits stay grey.
- Shot 2, phone: the tool is chosen from a chip in the top bar ("Percentage"),
  the equation reads `25% of 240`, the answer is a large orange number, and a
  card below shows a donut with a Part/Remaining legend and four pager dots.
- Shot 3, phone: Calculator and History as two tabs, the expression entered as
  fractions, then three stacked cards for one answer (Result, As mixed number,
  Simplified), each with its own copy button, and a mode row (Fractions, Mixed,
  Whole).

**B. An all in one tool hub (shots 4 and 5)**

- Shot 4: "Other Calculator", a category grid. Finance and Money (GST/VAT, Loan,
  Saving, Salary, Tip, SIP, Currency, Discount), Math and General Utilities
  (Percentage, Unit), Health (Age, BMI). Each category heading has a pink
  highlighter stroke behind the words, and each tool is a white card with a
  black line icon.
- Shot 5: BMI. Weight and height as outlined fields with the label sitting in
  the outline, a two option radio pair under each field (Kilogram/lbs,
  Cm/Inches), a "Results" heading, a card with the value in green and "(Normal)"
  beside it, and a range table whose four rows are coloured blue, green, yellow
  and red.

## 2. What is worth taking

1. **Fractions as a first class input.** A fraction key, mixed numbers, and a
   simplify action. This is the largest real gap in our app: today `2/3 + 3/4`
   gives a decimal only.
2. **One result, several forms.** Shot 1's `23/20 = 1 3/20` line, and shot 3's
   "As mixed number". Take the idea, not the three cards: one value, with the
   alternates on one line.
3. **A radio pair for two unit options, a dropdown for many.** Shot 5 puts
   Kilogram/lbs and Cm/Inches directly under the field they belong to. For two
   choices that is cheaper and clearer than a dropdown.
4. **The category hub.** Shot 4's grouping is right for a tool count that has
   outgrown one flat list, which is where our app is heading.
5. **Show the working.** Shot 5's "Weight 53 Kg / Height 165 Cm" under the
   result, and shot 2's Part/Remaining numbers, are the inputs and the parts of
   the answer written out. Real values, no decoration. Keep that habit.
6. **The wide screen split.** Shot 1 puts the readout on one side and the keys
   on the other. Our tablet build already splits scientific from numeric keys,
   but the readout itself still floats in a large empty field (see the tablet
   screenshot of 2026-12-11). This is the one layout idea to take.
7. **Calculator and History as neighbours.** Shot 3's tab pair. We already have
   both as destinations, so this is a small win rather than a rebuild.

## 3. What to leave behind

Each of these is a named pattern, so by R-37 the owner can keep any of them, but
the default is to drop them.

| Pattern in the reference | Why it goes | Rule |
|---|---|---|
| Pink highlighter stroke behind the category headings (shot 4), and the pink outline on every field (shot 5) | Decoration with no meaning, and one accent doing the job of heading, field boundary, divider and button at the same time | R-01, R-09, R-31 |
| Donut chart plus four pager dots for two numbers (shot 2) | The chart repeats `25%`, `60` and `180` that the lines beside it already say, and the dots imply more pages than exist | R-05, C-3 |
| Three cards for one result, each with a copy button (shot 3) | `17/12` appears twice as the same value, and a copy button per card is chrome on repetition | R-14, C-3 |
| Four status colours on the BMI range table (shot 5) | Five colours on one screen (accent plus four), and the verdict is carried by colour alone | R-29, R-25, R-39 |
| `OF` as a small orange uppercase word between the numbers (shot 2) | An eyebrow label where an ordinary word reads better | R-06, R-16 |
| Line icons at different weights and detail (shot 4) | Not one set, so they do not read as a family | R-04 |
| The "From graphs to fractions" headline | Marketing composition around the device, not the app | C-5 |

## 4. Direction for the redo

Keep the direction in `design.md`: quiet instrument, ENERGY 1 / RHYTHM 1 /
MOTION 1, one amber accent, five type sizes, one control shape. The references
are a second product's identity (dark, orange heavy, card rich), and copying it
would trade our verified contrast for a look that is already everywhere.

What the references change is **what the app does**, with one exception: the
wide screen split from shot 1, noted above.

## 5. Work plan

Each phase is one build, installable and testable on the tablet on its own.

### Phase A: layout fixes and small wins

**Shipped in v3.3 on 2026-12-11.** The wide calculator split, the light mode
tool glyph contrast, the percentage note, and the readout size steps that stop
a long number being cut off. Two items wait for the phase that can support
them: the unit toggle needs a tool with exactly two units (Phase B), and the
fraction forms need the exact engine (Phase C).

- Wide calculator: readout in a left column, keypad in a right column, instead
  of the readout floating above a 640dp empty field. Shot 1's split idea, our
  content.
- Light mode: tile glyphs take the accent text colour (5.0:1) instead of the
  amber fill colour (1.6:1), so they read on white.
- Percentage: a plain line under the result, `Part 60, remaining 180`. No chart.
- Unit toggles: a two option radio pair (as in shot 5) wherever a tool has
  exactly two units. Dropdowns stay for three or more.
- Result forms: for fraction results one line under the value,
  `Mixed 1 5/12, decimal 1.4167`, with the single Copy action the app bar
  already has.

### Phase B: the tool hub grows

Group the hub by category, which is the one thing shot 4 does well. Headings
appear when the count justifies them, not before.

- Finance: GST/VAT, Discount, Tip, Loan (EMI), Salary. All pure arithmetic, so
  no outside data and nothing to invent.
- Health: BMI, Age. BMI uses the published ranges, and the row for the user's
  own result is marked with weight and a word, not colour alone.
- Math: the five tools we have, plus Percentage and Fractions once Phase C
  lands.
- Units: the existing converter, reachable from the hub as it is today.
- Currency stays out unless there is a real rate source. A rate the user types
  is honest; a hardcoded rate would be a fabricated number (R-17, R-38).
- Every new tool gets its empty state ("Enter weight and height") and its error
  state, in words.

### Phase C: fractions

- A rational engine over BigInteger, so `1/3 + 1/3` is exactly `2/3` rather than
  `0.6667`. The current parser works in doubles and cannot do this.
- Input: an `a/b` key and a fraction row (numerator over denominator) as in
  shots 1 and 3, mixed number entry, and a Simplify action.
- Output: the exact fraction as the main value, then the mixed and decimal forms
  on one line.
- This is the one phase that changes the calculator's input model, so it stands
  alone.

### Phase D: graph (optional)

- Plot `y = f(x)` for the expressions the parser already understands, with axes,
  a grid toggle, pan and zoom, and a trace readout.
- Phone: its own destination. Tablet: the left pane next to the keypad, which is
  exactly shot 1's split.
- Drawn on a Canvas, so no new dependency. This is the largest single item in
  the plan.

### Phase E: leftovers (optional)

- More unit categories: acceleration and cooking from the reference's list, and
  anything else asked for.
- Currency with a rate the user types, or with a real source if the owner wants
  one wired up.

## 6. Assets and questions

- **App icon.** The app still ships the default Android icon. R-23 says ask
  before creating a logo or icon, so this is a question, not a task: do you want
  one, and in the instrument language (a glyph on a matte field) or something
  else?
- **Icon set.** Our tool marks are typographic glyphs, which is why there is no
  icon library to justify. Shot 4's line icons would mean choosing and drawing a
  set. Keep the glyphs, or want a set proposed?
- **The patterns in section 3.** Say if any should be kept and the override gets
  noted in `design.md`.
- **Scope.** Which phase first? Recommended order: A, then B, then C, with D
  only if a graph is worth a large piece of work.

## 7. How each phase is verified

- Contrast: every new pairing measured with the checker and added to the
  `design.md` table before the build is called done.
- States: each new tool gets an empty state and an error state, in words.
- Keypad and fields: 44dp minimum, 8dp apart.
- Click through on the tablet, control by control, with the results written into
  the Delivery Gate report. Nothing is called done from a screenshot alone.
