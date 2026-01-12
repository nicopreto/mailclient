# MailClient (Android)

A multi-account Android mail client supporting **IMAP/SMTP**, **Gmail**, and **Outlook (Microsoft Graph)** with per-account widgets, offline caching, and background sync.

This project is currently in **early development** and focuses on building a clean, scalable foundation:
- Room database for local storage
- WorkManager for background sync
- Kotlin-first, modern Android stack
- Widget support per account

---

## Tech Stack

- **Language:** Kotlin
- **Build system:** Gradle (Kotlin DSL)
- **UI:** Android Views (ViewBinding)
- **Database:** Room (with KSP)
- **Background work:** WorkManager
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34+

---

## Project Structure (high level)

app/

├─ schemas/ # Room schema exports (committed)

├─ src/main/

│ ├─ java/com/example/mailclient/

│ │ ├─ data/ # Database, repositories, sync

│ │ │ └─ db/ # Room entities, DAOs, database

│ │ ├─ ui/ # Activities / Fragments

│ │ ├─ widget/ # AppWidgetProvider & config

│ │ └─ core/ # Shared utilities, auth, crypto

│ └─ res/ # Layouts, drawables, values

└─ build.gradle.kts


---

## Development Environment Setup

### 1. Install Android Studio
Download and install **Android Studio (latest stable)** from:

https://developer.android.com/studio

During first launch:
- Choose **Standard** installation
- Allow it to install SDKs and emulator components

---

### 2. Required tools & versions

| Tool | Requirement |
|----|----|
| Android Studio | Latest stable |
| Gradle JDK | **JDK 17** |
| Kotlin | 2.x |
| Android SDK | API 34+ |

Set JDK in:

```bash
git clone <your-repo-url>
cd mailclient
```

4. Open the project

Open Android Studio

Select File → Open

Choose the project root folder

Wait for Gradle sync to finish

5. Room schema setup (important)

This project uses Room schema export for migration safety.

Ensure this directory exists:

`app/schemas/`

It must be a plain folder (not a source or resource directory).

Room will generate schema JSON files here, which are committed to Git.


6. Build the project

From Android Studio:

Build → Make Project

Or from command line:

`./gradlew clean assembleDebug`

If this succeeds, your environment is correctly set up.


7. Running the app

You can run on:

An Android Emulator (Pixel device recommended), or

A physical Android device (recommended for widgets & background behavior)

Enable USB debugging on physical devices.

