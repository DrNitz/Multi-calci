# Multi-Calci

A feature-rich Android calculator and unit converter built with plain Java and the Android framework (no external libraries, no Gradle required).

## Features

### Scientific calculator
- Basic arithmetic: `+`, `-`, `×`, `÷`, parentheses, percentage, sign toggle
- Functions: `sin`, `cos`, `tan`, `ln`, `log`, `√`, `x²`, `xʸ`, `n!`
- Constants: `π`, `e`, `Ans` (last answer)
- `DEG` / `RAD` toggle for trigonometry, live result preview as you type
- `1/x` reciprocal, copy result, and a saved calculation history (up to 100 entries)

### Unit converter (13 categories, 120+ units)
- Length, Weight / Mass, Temperature, Area, Volume, Speed, Time
- Data / Storage, Energy, Pressure, Angle, Frequency, Fuel Economy
- Live conversion as you type, swap units, copy result

## Build

The app is built with the Buddy Android toolchain (OpenJDK 17 + aapt2 + d8 + apksigner):

```sh
bash ~/.buddy/work/.claude/skills/android-app/build-apk.sh .
```

This produces `build/app.apk`. The APK is signed with a debug key so it can be installed directly on a phone.

## Project layout

```
AndroidManifest.xml
app.properties
java/com/buddyapps/multicalci/MainActivity.java   # all UI and logic
```

## License

MIT
