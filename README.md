# Multi-Calci

A scientific calculator and unit converter for Android.

## Modules

- `calci-compose/`: **the app (Kotlin + Jetpack Compose + Navigation 3)**, package `com.drnitz.calci`. Calculator first: the app opens on a full-screen keypad with no top app bar, and the display is the header. Adaptive by design: navigation switches between a bottom bar and a rail with window size, and the calculator and converter measure their own content area. A calculator content area at least 720dp wide and 480dp tall splits into a display-and-functions column on the left and the keypad on the right; at 1080dp a Recent panel joins with the last five results and a converter shortcut. Shorter or narrower areas keep one column, shrink the keys to fit and scroll only when 44dp keys and a 96dp readout no longer fit. The converter puts From and To side by side at 720dp of content width and caps compact forms at 560dp. Screen state survives configuration changes.

Source layout (`calci-compose/app/src/main/java/com/drnitz/calci/`):

- `MainActivity.kt`: routes, app shell, calculator, converter, history and the Tools placeholder
- `Theme.kt`: palette, type, spacing and radii for both themes
- `CalcEngine.kt`: expression parser and number formatting
- `Units.kt`: unit converter data (13 categories, 114 units)
- `Storage.kt`: history and theme choice, in one preferences file

`skills/design.md` holds the design direction with the measured contrast of every color pairing in use.

## Features

### Scientific calculator
- Opens the app, full screen: a large one-line readout with the expression above it
- Four-column keypad with operator keys on a warm accent tint and a solid equals key
- Scientific strip behind `fx`: `sin`, `cos`, `tan`, `ln`, `log`, `√`, `x²`, `xʸ`, `n!`, `1/x`, `π`, `e`
- Smart parenthesis key, percentage, `AC`, `Del`, DEG/RAD toggle, live preview, copy result
- Physical keyboard input on desktop and tablets
- Recent results panel beside the keypad on wide screens, tappable to reuse a value
- History of the last 100 calculations

### Unit converter (13 categories, 114 units)
Length, Weight/Mass, Temperature, Area, Volume, Speed, Time, Data/Storage, Energy, Pressure, Angle, Frequency and Fuel Economy. Category chips, live conversion and swap units. At 720dp of content width the two sides sit next to each other with Swap between them; compact forms cap at 560dp.

### Tools
The Tools tab is empty for now. It keeps the light/dark theme toggle and a
placeholder for the next feature; the old shortcuts to Calculator, Units and
History and the small tools (percentage, ratio, average, prime checker and
number generator) have been removed.

### Design
A warm graphite desk: soft filled key pads, a 72sp tabular readout, and one
apricot signal on the operators, the equals key, focus rings and active states.
No gradients, glow, shadow or decoration, and no outlined form fields. Light
mode is warm paper with white keys; both modes are shipped, chosen from the
Tools screen, and every label passes WCAG AA contrast. Buttons and keys keep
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
