# Multi-Calci

A scientific calculator and unit converter for Android.

## Modules

- `calci-compose/` — **modern version (Kotlin + Jetpack Compose + Navigation 3)**, package `com.drnitz.calci`. Adaptive by design: NavigationSuiteScaffold switches between bottom bar and navigation rail, Navigation 3 `ListDetailSceneStrategy` gives list-detail panes on tablets/desktops, adaptive button grids, and state saved across configuration changes.
- `AndroidManifest.xml`, `app.properties`, `java/` — the original lightweight plain-Java version built with Buddy's on-phone toolchain (package `com.drnitz.multicalci`).

## Features

### Scientific calculator
- Arithmetic, parentheses, percentage, sign toggle, `1/x`, `Ans`
- `sin`, `cos`, `tan`, `ln`, `log`, `√`, `x²`, `xʸ`, `n!`, `π`, `e`
- DEG/RAD toggle, live preview, keyboard shortcuts on desktop, copy result
- Calculation history saved in SharedPreferences

### Unit converter (13 categories, 120+ units)
Length, Weight/Mass, Temperature, Area, Volume, Speed, Time, Data/Storage, Energy, Pressure, Angle, Frequency and Fuel Economy. Live conversion, swap units, copy result.

### Adaptive UI
- Bottom navigation on phones, navigation rail on large screens
- List-detail panes on tablets and desktops (Navigation 3 scenes, not legacy scaffolds)
- Adaptive button grid that grows with available width
- `rememberSaveable` state and a saveable Navigation 3 back stack
- Edge-to-edge content, form-factor previews

## Build the Compose version

```sh
cd calci-compose
/path/to/gradle assembleDebug
```

Produces `app/build/outputs/apk/debug/app-debug.apk`.

### GitHub Actions

`.github/workflows/build-apk.yml` builds the same debug APK on every push to `main`, on pull requests, and on demand via **Run workflow**. The finished APK is attached to the workflow run as the `multi-calci-debug` artifact. Download it from the Actions tab; no local Android SDK or Gradle install is needed.

The plain-Java version is built with Buddy's Android skill:

```sh
bash ~/.buddy/work/.claude/skills/android-app/build-apk.sh .
```

## License

MIT
