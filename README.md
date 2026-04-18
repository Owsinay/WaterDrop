# WaterDrop

A social water intake tracking Android app built with Jetpack Compose and Firebase.

## Features

- **Daily hydration tracking** — log water intake with quick-add buttons (125 ml, 250 ml, 500 ml) and track progress toward your personalized daily goal
- **Social leaderboard** — see how you rank against other users by daily goal completion percentage
- **Friends system** — search for users by nickname, send and accept friend requests, compare water intake with friends
- **Map screen** — browse nearby water points/fountains on a Google Map centered around your location
- **User profiles** — view and edit your nickname, weight, and daily goal
- **Auto-reset** — daily water intake resets automatically at the start of each new calendar day

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Navigation | Compose Navigation |
| Architecture | MVVM + Repository pattern |
| Local database | Room |
| Auth | Firebase Authentication (email/password) |
| Cloud database | Firebase Realtime Database |
| Maps | Google Maps SDK + Maps Compose |
| Location | Google Play Services Location |
| Async | Kotlin Coroutines + Flow |
| Build | Gradle with KSP |

## Architecture

```
app/
├── data/
│   ├── local/          # Room database, DAO, entities
│   └── remote/         # Firebase Auth & Realtime Database repositories
├── domain/
│   └── model/          # Data models (User)
└── ui/
    ├── screens/        # Compose screens
    ├── components/     # Reusable UI components
    └── viewmodel/      # ViewModels (Auth, Home, Friends)
```

**Data flow:** Compose UI → ViewModel (StateFlow) → Repository → Room / Firebase

## Screens

| Screen | Description |
|---|---|
| Welcome | App entry point with sign-in / sign-up |
| Login / Register | Email & password auth |
| Home | Water intake dashboard + leaderboard |
| Map | Nearby water points on Google Maps |
| Community | Friend requests and friends list |
| Profile / Edit Profile | View and update user info |
| Settings | Logout and account deletion |

## Requirements

- Android 7.0+ (API 24)
- Google Play Services (for Maps and Location)
- Active internet connection (Firebase sync)

## Setup

### 1. Clone the repository

```bash
git clone https://github.com/your-username/WaterDrop.git
cd WaterDrop
```

### 2. Add Firebase configuration

Download `google-services.json` from your [Firebase Console](https://console.firebase.google.com/) and place it in the `app/` directory:

```
app/google-services.json
```

Make sure your Firebase project has the following services enabled:
- Authentication → Email/Password sign-in method
- Realtime Database

### 3. Add Google Maps API key

In `local.properties`, add your Maps API key:

```properties
MAPS_API_KEY=your_api_key_here
```

### 4. Run the app

Open the project in **Android Studio**, select a running emulator or connected device, and press **Run** (`Shift+F10`).

Alternatively, from the terminal:

```bash
./gradlew installDebug
adb shell am start -n com.example.waterdrop/.MainActivity
```

## Daily Goal Calculation

The recommended daily water intake goal is derived from the user's body weight:

```
daily goal (ml) = weight (kg) × 35
```

This value can be overridden manually from the Edit Profile screen.

## Firebase Database Structure

```
/users/{userId}
    nickname, email, weight, gender
    dailyGoal, currentWaterAmount, lastUpdateDate, consent

/friends/{userId}/{friendId}
    true

/invites/{receiverId}/{senderId}
    true
```
