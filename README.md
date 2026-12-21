# Twisty Clock ⏱️ Rubik's Cube Timer

[![Android SDK](https://img.shields.io/badge/AndroidSDK-29%2B-blue.svg)](https://developer.android.com)
[![Material 3](https://img.shields.io/badge/UI-Material%203-purple.svg)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**Twisty Clock** is a sleek, modern, and feature-rich Android app designed for speedcubers. Built natively with Java and Material 3, it offers WCA-compliant scramble generation, precise timing, advanced statistics, session management, and custom performance analytics without ever needing a heavy database.

---

## ✨ Features

- **WCA 3x3 Scramble Generator:** Generates official random-state / random-move 3x3 scrambles with anti-redundancy rules.
- **WCA Inspection Timer:** Optional 15-second inspection countdown with color-coded warnings (orange at 7s remaining, red at 3s remaining) and automatic +2 / DNF penalty handling.
- **Zen Mode & Precision:** Option to hide running timer digits during solves to prevent pressure, and toggle between 2 or 3 decimal places (`X.XX` / `X.XXX`).
- **Manual Time Entry:** Quickly log solves manually if you timed offline or without the touch timer.
- **Sessions Management:** Organize your solves into multiple categories (e.g., Session 1, One-Handed, Blindfolded) just like professional timers.
- **Advanced Statistics & Analytics:**
  - Personal Best (PB) and Best Average tracking.
  - Mean, Count, and Standard Deviation ($\sigma$) for measuring consistency.
  - Rolling averages: **Ao5**, **Ao12**, **Ao10**, and **Ao50**.
- **Custom Performance Graph:** Lightweight, hardware-accelerated custom Canvas line chart plotting your solve history and highlighting your PB.
- **Dark Mode & Themes:** Gorgeous Material 3 dark, light, and system theme switcher.
- **JSON Backup & Restore:** Export all your solves and sessions to a JSON file or restore them instantly.
- **Zero Database Overhead:** Uses optimized local SharedPreferences JSON storage for blazing-fast performance and zero lag.

---

## 📱 Screenshots & UI

- **Timer Screen:** Big bold numbers, scramble preview, active session indicator, and quick action buttons.
- **History Screen:** Reverse-chronological list of every solve with instant `+2`, `DNF`, and delete controls.
- **Stats Screen:** Comprehensive breakdown cards and interactive performance graph.
- **Settings Screen:** Theme selector, session manager, Zen mode toggle, and JSON backup tools.

---

## 🛠️ Tech Stack & Architecture

- **Language:** Java 11
- **UI Toolkit:** Android Views + Material 3 Components (`com.google.android.material`)
- **Navigation:** Fragment transactions with BottomNavigationView
- **Graphics:** Custom Android `View` & `Canvas` for interactive line charts
- **Persistence:** Lightweight JSON serialization via Android SDK `org.json` & `SharedPreferences`

---

## 🚀 Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/twistyclock.git
   ```
2. Open the project in **Android Studio** (Koala / Jellyfish or newer).
3. Let Gradle sync dependencies.
4. Run the app on an Android emulator or physical device (Min SDK 29, Target SDK 37).

---

## 👨‍💻 Author

Created with passion by **Domen Koder**.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.
