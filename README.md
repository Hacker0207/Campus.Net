# Campus Net

Campus Net is a fully online Android application for **Poornima University**, built with Kotlin, Jetpack Compose, Material 3, and Firebase. It provides role-based dashboards for students, faculty, and admins with real-time cloud sync.

## Features

- **Splash screen** – Lottie animation of the university logo, smooth transition into the app
- **Authentication** – Firebase Auth with **@poornima.edu.in**-only email validation, inline validation, and visual feedback
- **Pending Approval** – Dedicated screen for unverified users with real-time approval status from Firestore
- **Role-based dashboards**
  - **Student**: Approved notes, note uploads, problem submission (peer-to-peer), campus navigation
  - **Faculty**: Review/approve notes, accept/reject actions, real-time chat
  - **Admin**: User approval queue, note moderation, campus map management
- **Real-time data** – Firestore listeners for notes, problems, and user approval
- **Feedback** – Snackbars, dialogs, and FCM push notifications

## Setup

### 1. Firebase

1. Create a project in [Firebase Console](https://console.firebase.google.com).
2. Add an Android app with package name `com.example.campusnet`.
3. Download `google-services.json` and place it in the **`app/`** directory (next to `build.gradle.kts`).
4. Enable **Authentication** (Email/Password) and **Firestore Database** (and optionally **Cloud Messaging** for push).

### 2. Firestore rules (minimal for development)

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null;
    }
    match /notes/{noteId} {
      allow read, write: if request.auth != null;
    }
    match /problems/{problemId} {
      allow read, write: if request.auth != null;
    }
    match /campus_places/{placeId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 3. Lottie splash animation

The splash screen uses `app/src/main/res/raw/logo_animation.json`. Replace this file with your university logo Lottie from [LottieFiles](https://lottiefiles.com) or export from After Effects.

### 4. Build and run

- Open the project in Android Studio.
- Sync Gradle, then run on an emulator or device (min SDK 26, target 35).

## Tech stack

- **Kotlin** 1.9
- **Jetpack Compose** + **Material 3**
- **Firebase**: Auth, Firestore, Cloud Messaging
- **Lottie** (Compose) for splash
- **Navigation Compose** for single-activity navigation
- **Coroutines** + **Flow** for async and real-time streams

## Project structure

- `data/` – Models (`User`, `Note`, `Problem`, `CampusPlace`), Firestore paths, `AuthRepository`, `UserRepository`, `NotesRepository`, `ProblemsRepository`
- `ui/theme/` – Material 3 theme (colors, typography)
- `ui/screens/` – Splash, Login, Pending Approval, Student/Faculty/Admin dashboards
- `ui/navigation/` – `AppNavigation`, `AppViewModel`, `NavRoutes`

## License

For use by Poornima University.
