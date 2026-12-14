
# StudyFlow

StudyFlow is an Android app that helps university students organize their study tasks and manage their study time in one place. It combines a task manager, a Pomodoro focus timer, and a personal progress profile, with a separate local account for each student.

The app is built with **Kotlin** and **Jetpack Compose**. It has **no backend**: all data is stored locally on the device.

## Features

- **Login and Sign Up** with input validation (email format, password length, matching passwords).
- **Separate accounts:** each user's tasks, study sessions, timer settings, and profile data are saved separately on the device.
- **Dashboard** with live counts of pending and completed tasks and a list of upcoming tasks.
- **My Tasks:** add, edit, delete, and complete tasks, with a date picker, All / Pending / Completed filters, and search.
- **Pomodoro Timer:** Focus, Short Break, and Long Break modes with customizable durations, a running countdown that keeps going while you move between screens, and automatic logging of finished Focus sessions.
- **Profile:** daily and weekly achievements (tasks completed and study time), editable name, password change, and log out.
- **Remember me:** keeps the user signed in the next time the app opens.

## Demo Accounts

You can log in with any of these accounts, or create a new one from the Sign Up screen.

| Name         | Email                 | Password   |
|--------------|-----------------------|------------|
| Student      | student@example.com   | `123456`   |
| Ahmed Hassan | ahmed@studyflow.com   | `ahmed123` |
| Sara Ali     | sara@studyflow.com    | `sara123`  |

Each account starts with its own sample tasks and study sessions. Newly created accounts start empty.

## Screens

1. Login
2. Sign Up
3. Dashboard
4. My Tasks
5. Pomodoro Timer
6. Profile

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- Navigation Compose
- Kotlin Coroutines (timer countdown)
- SharedPreferences (local storage)

## Project Structure

```
StudyFlow/app/src/main/java/com/example/studyflow/
│
├── MainActivity.kt
│
├── LoginScreen.kt
├── SignUpScreen.kt
├── DashboardScreen.kt
├── MyTasksScreen.kt
├── PomodoroScreen.kt
├── ProfileScreen.kt
├── BottomBar.kt
│
├── TaskStore.kt
├── PomodoroStore.kt
└── UserManager.kt
```

- `MainActivity.kt` sets up navigation between all screens.
- `*Screen.kt` files contain the UI of each screen.
- `BottomBar.kt` is the bottom navigation bar shared by the main screens.
- `TaskStore.kt`, `PomodoroStore.kt`, and `UserManager.kt` hold the app state and save it locally for each user.

## How to Run

1. Install [Android Studio](https://developer.android.com/studio).
2. Clone or download this repository and open the `StudyFlow` folder in Android Studio.
3. Wait for the Gradle sync to finish.
4. Run the app on an emulator or a physical Android device.

## Notes

- Data is saved on the device only. Clearing the app's data (or uninstalling it) resets everything to the initial sample data.
- Passwords are stored as plain text in local storage because this is a university project without a backend. A real app should never do this.

## Team Members

- Mazin Ahmed Akl
