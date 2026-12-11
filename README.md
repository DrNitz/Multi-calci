# Multi-Calci

A scientific calculator and unit converter for Android.

## Modules

- `calci-compose/`: **the app (Kotlin + Jetpack Compose + Navigation 3)**, package `com.drnitz.calci`. Adaptive by design: a bottom bar under 600dp and a navigation rail above it, a tool grid that grows columns with the width, a calculator that from 600dp up sits as one centred block with the readout in a left column and the keys in a right column instead of hiding the scientific keys behind a toggle, and screen state that survives configuration changes.

Source layout (`calci-compose/app/src/main/java/com/drnitz/calci/`):

- `MainActivity.kt`: routes, app shell, tools, calculator, converter, history, small tools
- `Theme.kt`: palette, type, spacing and radii for both themes
- `CalcEngine.kt`: expression parser and number formatting
- `Units.kt`: unit converter data (13 categories, 120+ units)
- `Storage.kt`: history and theme choice, in one preferences file

`skills/design.md` holds the design direction with the measured contrast of every color pairing in use.

## Features

### Scientific calculator
- Arithmetic, parentheses, percentage, `AC`, `Del`
- `sin`, `cos`, `tan`, `ln`, `log`, `√`, `x²`, `xʸ`, `n!`, `1/x`, `π`, `e`
- DEG/RAD toggle, live preview, copy result
- History of the last 100 calculations

### Unit converter (13 categories, 120+ units)
Length, Weight/Mass, Temperature, Area, Volume, Speed, Time, Data/Storage, Energy, Pressure, Angle, Frequency and Fuel Economy. Live conversion and swap units. From 600dp up the two sides sit next to each other with Swap between them.

### Small tools
Percentage, ratio, average, prime checker and number generator.

### Design
One neutral ramp plus one amber accent, five type sizes, one control shape and
one spacing scale across every screen. No gradients, glow, shadow, dividers or
decoration, and the accent appears only where the app asks something of you:
the active destination, the tool glyphs, and the `=` key. Light and dark mode
are both shipped, chosen from the Tools screen, and both pass WCAG AA contrast.
Buttons and keys keep their own keyboard focus ring, every field has a visible
label, and controls are at least 44dp tall.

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
