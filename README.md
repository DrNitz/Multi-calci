# Multi-Calci

A scientific calculator and unit converter for Android.

## Modules

- `calci-compose/`: **the app (Kotlin + Jetpack Compose + Navigation 3)**, package `com.drnitz.calci`. Calculator first: the app opens on a full-screen keypad with no top app bar, and the display is the header. Adaptive by design: navigation lives in a top-left drawer instead of a bottom bar or rail, so small screens keep the whole height for the keypad, and the calculator and converter measure their own content area. A calculator content area at least 720dp wide and 480dp tall becomes the tablet layout: a persistent dated history pane on the left, and on the right the large readout above a scientific pad and the standard keypad side by side. Shorter or narrower areas keep one column, shrink the keys to fit and scroll only when 44dp keys and a 96dp readout no longer fit. The converter puts From and To side by side at 720dp of content width and caps compact forms at 560dp. Screen state survives configuration changes.

Source layout (`calci-compose/app/src/main/java/com/drnitz/calci/`):

- `MainActivity.kt`: routes, app shell and drawer, calculator, converter and the history sheet
- `Theme.kt`: palette, type, spacing and radii for both themes
- `CalcEngine.kt`: expression parser and number formatting
- `Units.kt`: unit converter data (13 categories, 114 units)
- `Storage.kt`: structured history entries and theme choice, in one preferences file

`skills/design.md` holds the design direction with the measured contrast of every color pairing in use.

## Features

### Scientific calculator
- Opens the app, full screen. While typing, the expression is the large line with a live preview beneath it; pressing `=` makes the answer the large line and moves the formula above it in muted text
- Four-column keypad with operator keys on a warm accent tint and a solid equals key
- Scientific strip behind `fx`: `sin`, `cos`, `tan`, `ln`, `log`, `√`, `x²`, `xʸ`, `n!`, `1/x`, `π`, `e`
- Smart parenthesis key, percentage, `AC`, `Del`, DEG/RAD toggle, live preview, selectable copyable result
- Top-left menu opens the drawer: Calculator, Unit converter and the Dark theme switch
- History button on the calculator opens a sheet of the last 100 calculations, each with **Copy formula** and **Copy answer**. On tablet the history is always visible in a dated left pane, grouped by day, right-aligned, and each entry can be tapped to reuse its answer
- Physical keyboard input on desktop and tablets
- Tablet layout: history pane on the left; display, scientific pad and standard keypad on the right

### Unit converter (13 categories, 114 units)
Length, Weight/Mass, Temperature, Area, Volume, Speed, Time, Data/Storage, Energy, Pressure, Angle, Frequency and Fuel Economy. Compact Material 3 filter chips scroll horizontally across the categories; the value and result live in slim rounded cards with inline unit pickers and a tonal Swap button. At 720dp of content width the cards sit side by side with Swap between them; compact forms cap at 560dp and the whole screen scrolls, with long values scrolling horizontally.

### Navigation and theme
There is no bottom bar, rail or Tools tab. The calculator header (and the
converter's top bar) has a menu button that opens a modal drawer: Calculator,
Unit converter, and a Dark theme switch. Future tools will be added directly to
the drawer list as rows; nothing is shown for a tool until it exists. The
old small tools (percentage, ratio, average, prime checker and number
generator) have been removed.

### History
History sits directly on the calculator. On tablet a persistent left pane
groups entries under their date (for example `October 2`), newest first, with
each formula and result right-aligned; tapping a row reuses its answer, and
`Clear` empties the list. On compact layouts, or from the `◷` header button,
history opens as a bottom sheet where each card copies either the full formula
(exact typed expression) or only the answer.

### Design
A warm graphite desk: soft filled key pads, a 72sp tabular readout, and one
apricot signal on the operators, the equals key, focus rings and active states.
No gradients, glow, shadow or decoration, and no outlined form fields. Light
mode is warm paper with white keys; both modes are shipped, chosen from the
drawer, and every label passes WCAG AA contrast. Buttons and keys keep
their own keyboard focus ring, every field has a visible label, and controls
are at least 44dp tall.

### Previews and screenshot tests
Every screen has form-factor previews (phone, foldable, tablet, desktop) and a matching Compose Preview screenshot test under `calci-compose/app/src/screenshotTest`. GitHub Actions renders them with `./gradlew updateDebugScreenshotTest` and uploads the images as the `multi-calci-screenshots` artifact. Reference images are reviewed before being committed as baselines.

## Build the Compose version

```sh
cd calci-compose
/path/to/gradle assembleDebug
```

Produces `app/build/outputs/apk/debug/app-debug.apk`.

### GitHub Actions

`.github/workflows/build-apk.yml` builds the same debug APK on every push to `main`, on pull requests, and on demand via **Run workflow**. The finished APK is attached to the workflow run as the `multi-calci-debug` artifact. Download it from the Actions tab; no local Android SDK or Gradle install is needed.

## License

MIT
