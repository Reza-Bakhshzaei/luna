# 🌙 Luna — Women's Health & Pregnancy

<p align="center">
  <strong>A smarter way to understand your body, track your cycle, and embrace every stage of your journey.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Status-In%20Development-E8A1B5?style=for-the-badge" alt="In Development"/>
</p>

---

## ✨ About Luna

**Luna** is a modern women's health application designed to help women better understand their bodies, monitor their menstrual cycles, track health patterns, and navigate pregnancy.

Built with a focus on privacy, simplicity, and intelligent insights, Luna aims to bring essential women's health tools together in one beautiful and intuitive experience.

From menstrual cycle tracking and symptom monitoring to pregnancy journeys and AI-powered health assistance, Luna is designed to support women through different stages of life.

## 🎯 Vision

Our goal is to create more than just another period tracker.

Luna aims to become a comprehensive women's health companion that combines:

- Intelligent menstrual cycle tracking.
- Personalized health insights.
- Fertility and ovulation estimates.
- Pregnancy tracking and guidance.
- Daily symptom and mood monitoring.
- Privacy-focused health data management.

## 🚀 Planned Features

### 🩸 Menstrual Cycle Tracking
- Track period start and end dates.
- Estimate upcoming menstrual cycles.
- Monitor cycle length and regularity.
- View cycle history.
- Personalized cycle calendar.

### 🌸 Fertility & Ovulation
- Estimated ovulation dates.
- Fertile window estimates.
- Ovulation test logging.
- Fertility-related educational content.

### 💗 Health & Symptom Tracking
- Daily symptom logging.
- Mood and emotional wellness tracking.
- Sleep and energy monitoring.
- Pain and discomfort tracking.
- Personal health journal.

### 🤰 Pregnancy Tracking
- Pregnancy mode.
- Week-by-week pregnancy timeline.
- Pregnancy-related symptom tracking.
- Important milestone reminders.
- Educational pregnancy information.

### 🤖 AI Health Assistant
- Conversational health assistant.
- Personalized insights based on recorded data.
- Health pattern analysis.
- Educational answers to common women's health questions.
- Intelligent summaries and recommendations.

*AI-generated information is intended for educational support and does not replace professional medical advice or diagnosis.*

### 📊 Health Analytics
- Monthly and yearly health reports.
- Cycle history visualization.
- Symptom trends.
- Personal health statistics.
- Identification of unusual changes in recorded patterns.

### 🔔 Smart Reminders
- Period reminders.
- Custom health reminders.
- Medication reminders.
- Pregnancy milestone notifications.

## 🎨 User Experience

Luna is being designed with a modern, elegant, and accessible interface.

**Design principles:**

- Adaptive Light and Dark themes.
- Persian and English language support.
- Right-to-left and left-to-right layouts.
- Clean and intuitive navigation.
- Smooth animations and transitions.
- Consistent design system.
- Responsive layouts for different Android devices.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Modern declarative UI |
| Material 3 | UI components and theming |
| MVVM | Presentation architecture |
| Clean Architecture | Maintainable application structure |
| Room | Local database |
| DataStore | Preferences and settings |
| Kotlin Coroutines & Flow | Asynchronous operations |
| Hilt | Dependency injection |
| WorkManager | Background tasks and reminders |
| Navigation Compose | Application navigation |

*Some technologies are planned for upcoming development phases and are not necessarily integrated yet.*

## 🏗️ Project Architecture

Luna follows a modular and maintainable architecture designed to support future expansion.

```text
Luna/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/luna/womenshealth/
│           │       ├── core/
│           │       ├── data/
│           │       ├── domain/
│           │       ├── feature/
│           │       └── MainActivity.kt
│           │
│           └── res/
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

The architecture will evolve as individual application modules are implemented.

## 🔒 Privacy & Security

Women's health information is highly sensitive.

Privacy is a fundamental design principle of Luna.

Our intended approach includes:

- Local-first data storage.
- Protection of sensitive health information.
- No unnecessary collection of personal data.
- Transparent handling of AI-related requests.
- User control over personal health information.

Cloud-based services and AI integrations will require clear user consent.

## 📋 Roadmap

- [x] Initial Android project setup.
- [x] Kotlin and Jetpack Compose configuration.
- [x] Initial Gradle configuration.
- [ ] Design system and theme architecture.
- [ ] Persian and English localization.
- [ ] Onboarding and user profile.
- [ ] Main dashboard.
- [ ] Menstrual cycle tracking.
- [ ] Calendar and symptom logging.
- [ ] Local database integration.
- [ ] Health analytics and reports.
- [ ] Pregnancy tracking.
- [ ] Smart notifications.
- [ ] AI health assistant.
- [ ] Security and performance optimization.
- [ ] Testing and Google Play release.

## ⚙️ Getting Started

### Requirements

- Android Studio.
- JDK 17 or newer.
- Android SDK 37.
- Gradle wrapper included in the project.

### Installation

Clone the repository:

```bash
git clone https://github.com/Reza-Bakhshzaei/luna.git
```

Navigate to the project:

```bash
cd Luna
```

Build the application:

```bash
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

Open the project in Android Studio, synchronize Gradle, and run the application on an Android device or emulator.

## 🌍 Localization

Luna is planned to support:

- 🇺🇸 English
- 🇮🇷 Persian (Farsi)

Both LTR and RTL layouts will be supported throughout the application.

## ⚠️ Medical Disclaimer

Luna is intended for general health tracking and educational purposes.

Cycle, ovulation, and fertility predictions are estimates and may not be accurate for every individual.

Luna is not a medical device and does not replace professional medical consultation, diagnosis, or treatment. It must not be relied upon as a contraceptive method.

## 🤝 Contributing

Luna is currently under active development.

Contribution guidelines and development documentation will be introduced as the project progresses.

## 📄 License

License information will be added before the first public release.

---

<p align="center">
  Made with 💜 and ☾ for women's health.
</p>

<p align="center">
  <strong>Luna — Understand Your Body. Embrace Your Journey.</strong>
</p>