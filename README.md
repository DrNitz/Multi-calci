# Multi-Calci

A scientific calculator and unit converter for Android.

## Modules

- `calci-compose/`: **the app (Kotlin + Jetpack Compose + Navigation 3)**, package `com.drnitz.calci`. Adaptive by design: `NavigationSuiteScaffold` gives a bottom bar on phones and a navigation rail on larger screens, Navigation 3 `ListDetailSceneStrategy` shows the tools list and a tool side by side on tablets and desktops, the tool grid grows columns with the available width, and all screen state survives configuration changes.

Source layout (`calci-compose/app/src/main/java/com/drnitz/calci/`):

- `MainActivity.kt`: routes, app shell, tools grid, calculator, converter, history, small tools
- `CalcEngine.kt`: expression parser and number formatting
- `Units.kt`: unit converter data (13 categories, 120+ units)
- `Storage.kt`: history, saved in one preferences file

## Features

### Scientific calculator
- Arithmetic, parentheses, percentage, `AC`
- `sin`, `cos`, `tan`, `ln`, `log`, `√`, `x²`, `xʸ`, `n!`, `1/x`, `π`, `e`
- DEG/RAD toggle, live preview, keyboard shortcuts on desktop, copy result
- History of the last 100 calculations

### Unit converter (13 categories, 120+ units)
Length, Weight/Mass, Temperature, Area, Volume, Speed, Time, Data/Storage, Energy, Pressure, Angle, Frequency and Fuel Economy. Live conversion and swap units.

### Small tools
Percentage, ratio, average, prime checker and number generator.

### Design
One neutral dark ramp with a single amber accent, four type sizes, no borders, no icons beyond the back arrow, and no animation.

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
