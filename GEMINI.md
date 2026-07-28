# Project Context: SaveIt

SaveIt is a native Android application designed to track monthly expenses, categorize spending, provide smart budget recommendations, and keep users on track with task and bill reminders.

## Branding & Visual Identity
- **App Name:** SaveIt
- **Tagline:** Save money. Save time.
- **Design System:** Material 3 (Jetpack Compose)
- **Color Palette:**
  - Primary: Deep Emerald Green (`#006C4C` / `#6CDBAC`) — growth, finance, savings
  - Secondary: Warm Amber (`#7C5800` / `#F3BF48`) — alerts, reminders, budget warnings
  - Neutral / Surfaces: Modern adaptive Light/Dark surfaces

## Target Architecture & Tech Stack
- **Platform:** Native Android (Kotlin)
- **UI Framework:** Jetpack Compose with Material 3 components & Unidirectional Data Flow
- **Architecture Pattern:** MVVM (Model-View-ViewModel) + Repository Pattern
- **Local Database:** Room Database with Kotlin Coroutines & StateFlow
- **Background Operations:** WorkManager (for exact/scheduled notification reminders)
- **Dependency Injection:** Hilt / Koin (or manual DI for lightweight setup)

## Core App Capabilities
1. **Expense Engine:** Log income/expenses, auto-categorize transactions (Food, Bills, Transport, etc.), and maintain local history.
2. **Smart Insights:** Evaluate spending against standard heuristics (e.g., 50/30/20 budget model) and issue overspending warnings when categories cross thresholds.
3. **Task & Reminder System:** Schedule localized bill payment reminders and daily expense-logging prompts via WorkManager notifications.

## Coding Conventions
- Prefer standard Jetpack Compose APIs over legacy Android Views.
- Keep data layers completely offline-first using Room DB.
- Use explicit type annotations on public interfaces and StateFlow definitions.