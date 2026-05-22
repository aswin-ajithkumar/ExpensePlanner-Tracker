# Finance Planner & Expense Tracker

A modern, high-fidelity personal finance tracker and budget planner Android application built using **Kotlin**, **Jetpack Compose**, and **Material 3**. It features a premium, dark-themed UI, custom Canvas-drawn charts/components, and custom typography configurations.

---

## 📸 Screenshots

### Application Screens

|               Dashboard                |         Overview & Analytics         |            Savings Plan            |
|:--------------------------------------:|:------------------------------------:|:----------------------------------:|
| ![Dashboard](./screenshots/Dashboard.jpg) | ![Overview](./screenshots/Overview.jpg) | ![Savings](./screenshots/Savings.jpg) |

### Transaction Flows

|            Quick Add Modal            |             Add Expense Flow              |
|:-------------------------------------:|:-----------------------------------------:|
| ![Quick Add](./screenshots/QuickAdd.jpg) | ![Add Expense](./screenshots/AddExpense.jpg) |

---

## ✨ Features

- **Premium Dark UI**: Styled with a cohesive deep navy/black theme (`#0C0F17`) combined with neon purple accents (`#6359E9`) and glowing gradients.
- **Custom Bezier Curve Chart**: An interactive, smooth Canvas-based Bezier line chart displaying disposable balance changes over time.
- **Radial Limit Tracker**: Interactive circular progress bar displaying the user's spending limit percentage.
- **Floating Bottom Navigation Bar**: Capsule-shaped floating navigation bar featuring custom-drawn tabs and a central floating `+` action button.
- **Unified Quick-Add Dialog**: Access transaction creation from anywhere in the app with support for Income, Expense, or Saving inputs.
- **Custom Canvas Graphics**: Native, hardware-accelerated Canvas graphics including:
  - `WavyLogo` (overlapping waves watermark)
  - `MastercardLogo` & `ChipIcon` for the visual credit card widget
  - `RadialProgressIndicator` for the budget limit widget
- **Dual Font Architecture**:
  - **Tangerine**: Used exclusively for the decorative "Finance Planner" main logo/title.
  - **Poppins**: Used for all functional content, tables, headers, and numeric lists across the application.

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: [Jetpack Compose](https://developer.android.com/compose) (Declarative UI)
- **Design System**: Material 3 with customizable theme tokens
- **Programming Language**: Kotlin
- **Build System**: Gradle Kotlin DSL (`.gradle.kts`)
- **State Management**: ViewModel & Jetpack Compose State Flow

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Koala / Ladybug or newer
- JDK 17+
- Android SDK 34+

### Building & Running

1. **Clone the project & open in Android Studio**:
   Open Android Studio and choose `File > Open`, then select this repository folder.

2. **Assemble Debug Build**:
   ```bash
   ./gradlew assembleDebug
   ```

3. **Run Unit Tests**:
   ```bash
   ./gradlew testDebugUnitTest
   ```

4. **Install and Run on Device / Emulator**:
   Select your active device/emulator in Android Studio and click the **Run** button, or run:
   ```bash
   ./gradlew installDebug
   ```
