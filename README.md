# Luna — Women's Health & Pregnancy

Luna is an Android application for menstrual-cycle tracking, daily health journaling, cycle insights, and pregnancy tracking.

The project is currently in active development. This README describes what is implemented in the source tree today; planned features are listed separately so they are not confused with working functionality.

## Implemented features

### Menstrual cycle tracking
- Record period start and end dates.
- Edit and delete period records.
- Validate period date ranges and the minimum gap between recorded periods.
- Estimate the next period, ovulation date, and fertile window from recorded history.
- Show cycle predictions and statistics.

### Calendar
- Monthly Gregorian and Jalali calendar views.
- Recorded and predicted period days.
- Fertile-window and ovulation indicators.
- Daily-log indicators.
- Pregnancy week markers, trimester milestones, estimated due date, and saved medical appointments.

### Daily health journal
- Record bleeding intensity, symptoms, mood, energy, sleep quality, and notes.
- Review and edit daily entries.
- Browse previous journal dates.

### Insights
- Cycle-length and period-duration statistics.
- Daily-log summaries.
- Energy and sleep trends.
- Symptom-pattern summaries.

### Pregnancy tracking
- Create or pause a pregnancy profile using the last menstrual period.
- Calculate an estimated due date using 280 days from the last menstrual period.
- View gestational week and day information.
- Read week-by-week pregnancy information.
- Add, edit, and delete medical appointments.
- Schedule an appointment notification for the day before at 9:00 AM local time.

### Preferences and localization
- English and Persian.
- RTL and LTR layout support.
- Light, dark, and system theme modes.
- Editable display name.

## Not implemented yet

The following are planned and must not be treated as available functionality:
- AI health assistant.
- Cloud synchronization or account-based backup.
- Medication reminders.
- Ovulation-test logging.
- Exportable monthly/yearly reports.
- Clinical diagnosis or medical recommendations.

## Technology

| Technology | Purpose |
|---|---|
| Kotlin | Application language |
| Jetpack Compose | UI |
| Material 3 | UI components |
| MVVM | Presentation architecture |
| Room | Local database |
| Hilt | Dependency injection |
| Kotlin Coroutines and Flow | Asynchronous state and data streams |
| WorkManager | Appointment reminders |
| Navigation Compose | App navigation |
| SharedPreferences | Small local preferences |

## Project structure

```text
Luna/
├── app/
│   ├── src/main/
│   │   ├── java/com/luna/womenshealth/
│   │   │   ├── core/          # Navigation, localization, notifications, preferences
│   │   │   ├── data/          # Room database, DAOs, entities, repositories
│   │   │   ├── di/            # Hilt modules
│   │   │   ├── domain/        # Repository contracts
│   │   │   ├── feature/       # Cycle, daily log, pregnancy, insights, settings
│   │   │   ├── ui/theme/     # Compose theme
│   │   │   ├── LunaApplication.kt
│   │   │   └── MainActivity.kt
│   │   └── res/              # English and Persian resources
│   └── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

The project currently uses a single Android application module. Feature packages are organized by responsibility; they are not separate Gradle modules.

## Requirements

- Android Studio with a compatible Android Gradle Plugin.
- JDK 17 or newer.
- Android SDK 37.
- Internet access for the first Gradle dependency resolution.
- The Gradle wrapper is included.

## Build

On Windows:

```powershell
.\gradlew.bat assembleDebug --no-configuration-cache
```

On macOS/Linux:

```bash
./gradlew assembleDebug --no-configuration-cache
```

Open the project root in Android Studio, allow Gradle synchronization to finish, then run the `app` configuration on a device or emulator.

## Data and medical disclaimer

Cycle, ovulation, fertile-window, and due-date calculations are estimates. They are not a diagnosis, a substitute for professional care, or a reliable method of contraception.

The current implementation stores cycle, journal, pregnancy, and appointment records locally in the Room database. Preferences are stored locally. The project does not currently provide cloud synchronization or end-to-end encryption; do not describe the current build as a secure medical-record system.

Luna is a tracking and educational application, not a medical device.

## Development status

The app already contains the core cycle, calendar, journal, insights, pregnancy, and appointment workflows. Testing, accessibility review, data-protection hardening, and further feature work are still required before a production release.

---

Made with care for women's health.
