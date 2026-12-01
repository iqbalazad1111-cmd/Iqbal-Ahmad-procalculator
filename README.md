# Apex Calc

A precision scientific & standard Android calculator and unit converter built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**.

## Features

- **Standard & Scientific Calculator**: Exact `BigDecimal` arithmetic for decimal operations alongside trigonometric (`sin`, `cos`, `tan`, inverse `2nd` functions), logarithmic (`ln`, `log`, `eˣ`, `10ˣ`), powers, roots, factorials, `DEG`/`RAD` angle modes, and memory registers (`MC`, `MR`, `M+`, `M−`).
- **Live Expression Evaluation**: Real-time syntax-highlighted expression display with instant result preview and auto-balanced parentheses.
- **Persistent Calculation History**: Automatically saves completed calculations via Jetpack DataStore with one-tap reuse and individual or bulk clearing.
- **Unit Converter**: Instant conversion across 8 categories (Length, Weight, Temperature, Area, Volume, Speed, Digital Data, and Time) with an integrated tactile keypad.
- **Adaptive Pro UI**: Tactile spring-animated keypad, haptic feedback toggle, Light/Dark/System theme modes, and responsive two-pane tablet/landscape layout.
- **About Us & Direct Contact**: Built-in developer profile with one-tap call, email, and clipboard copy actions.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 + Custom Local Fonts (`Space Grotesk`, `JetBrains Mono`, `Plus Jakarta Sans`)
- **Architecture**: MVVM (`ViewModel` + `StateFlow`)
- **Persistence**: Jetpack DataStore Preferences
- **Build System**: Gradle (Kotlin DSL)

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/
│   └── CalculatorPreferencesRepository.kt
├── engine/
│   ├── MathEngine.kt
│   └── UnitConverterEngine.kt
├── ui/
│   ├── MainScreen.kt
│   ├── components/TactileKey.kt
│   ├── screens/
│   │   ├── AboutScreen.kt
│   │   ├── CalculatorScreen.kt
│   │   └── ConverterScreen.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── viewmodel/
    └── CalculatorViewModel.kt
```

## Developer

- **Name**: Iqbal Azad
- **Mobile**: 0706396372
- **Email**: iqbalazad1111@gmail.com
