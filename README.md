# ⌚ Ultron Core

A modern **Wear OS** course schedule application built with Kotlin and Jetpack Compose. Designed for smartwatches, it keeps your class timetable on your wrist with real-time status indicators, native Tiles, Complications, and smart notifications.

---

## ✨ Features

| Feature | Description |
|---|---|
| **Weekly Schedule View** | Scrollable list grouped by day with rotary crown navigation |
| **Live Status** | Real-time "NOW" / "NEXT" badges and progress bars for active courses |
| **Wear OS Tile** | Glanceable tile showing today's upcoming class |
| **Complication** | Watch face complication displaying the next course |
| **Smart Notifications** | Configurable reminders before each class via WorkManager |
| **Haptic Feedback** | Rotary bezel ticks for precise navigation on Galaxy Watch |
| **AMOLED Optimized** | Pure black theme designed for OLED displays |

## 🛠 Tech Stack

- **Language:** Kotlin 2.1
- **UI:** Jetpack Compose for Wear OS (Material Wear)
- **Architecture:** Single-Activity with Compose, StateFlow-driven data layer
- **Scheduling:** AndroidX WorkManager for notification scheduling
- **Serialization:** Kotlinx Serialization (JSON-based course data)
- **Platform:** Wear OS 3+ (API 30+), optimized for Galaxy Watch 6 Classic

## 📂 Project Structure

```
app/src/main/
├── assets/
│   └── courses.json              # Course schedule data (editable)
├── java/com/.../ultroncore/
│   ├── data/
│   │   ├── Course.kt             # Course data model
│   │   └── CourseRepository.kt   # JSON loader & data operations
│   ├── presentation/
│   │   ├── MainActivity.kt       # Main UI (schedule, cards, dialogs)
│   │   └── theme/Theme.kt        # AMOLED color system
│   ├── notification/
│   │   ├── CourseNotificationManager.kt
│   │   └── CourseNotificationWorker.kt
│   ├── tile/
│   │   └── MainTileService.kt    # Wear OS Tile provider
│   └── complication/
│       └── MainComplicationService.kt
└── res/
    ├── drawable/                  # Vector assets & icons
    ├── mipmap-*/                  # App launcher icons
    └── values/strings.xml         # Localized strings (Turkish)
```

## 🚀 Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2+) or newer
- Android SDK 35
- A Wear OS device or emulator (API 30+)

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/UltronCore.git
   cd UltronCore
   ```

2. **Open in Android Studio** — the project uses Gradle version catalogs (`libs.versions.toml`), so dependencies resolve automatically.

3. **Configure your schedule** — edit `app/src/main/assets/courses.json` with your own courses:
   ```json
   {
     "id": "unique_id",
     "name": "Course Name",
     "instructor": "Instructor Name",
     "roomNumber": "Room 101",
     "dayOfWeek": "MONDAY",
     "startTime": "09:00",
     "endTime": "09:50"
   }
   ```
   Valid `dayOfWeek` values: `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY`

4. **Build and run** on your Wear OS device or emulator.

## 🎨 Customization

### Theme
Edit `presentation/theme/Theme.kt` to customize the color palette. The default theme uses a teal accent on pure black for maximum AMOLED contrast.

### Notifications
Notification timing and behavior can be adjusted in `CourseNotificationManager.kt`. Supports 5, 10, 15, and 30 minute advance reminders.

## 📄 License

This project is open source under the [MIT License](LICENSE).

---

> Built with ☕ and Kotlin for the watch-wearing student.
