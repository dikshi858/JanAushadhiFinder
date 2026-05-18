<<<<<<< HEAD
# Jan Aushadhi Finder

A production-ready Android application to find generic medicines and Jan Aushadhi Kendras near you.

## Features

- **Fuzzy Medicine Search**: Search through 1000+ generic medicines using advanced text matching.
- **Store Locator**: Find nearby Jan Aushadhi stores on Google Maps with real-time distance calculation.
- **Savings Calculator**: Compare branded medicine prices with Jan Aushadhi prices and see your monthly savings.
- **Medication Reminders**: Set daily alarms for your medicines so you never miss a dose.
- **Authentication**: Secure Login/Register with Firebase Auth.
- **Role-based UI**: Special interface for Pharmacists to manage stock requests.
- **Offline Support**: Access medicine data even without an internet connection using Room database.
- **Multi-language**: Supports English and Hindi (extensible to regional languages).
- **Modern UI**: Built with Jetpack Compose following Material 3 design guidelines.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Hilt
- **Local Database**: Room (with FTS4 for search)
- **Backend**: Firebase (Auth, Firestore)
- **Networking**: Retrofit + OkHttp
- **Image Loading**: Coil
- **Maps**: Google Maps Compose SDK
- **Background Tasks**: WorkManager
- **Pagination**: Paging 3

## Setup Instructions

1. **Firebase Setup**:
   - Create a project on [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app with package name `com.example.janaushadhi`.
   - Download `google-services.json` and place it in the `app/` folder.
   - Enable Email/Password authentication.
   - Enable Cloud Firestore.

2. **Google Maps API**:
   - Get an API key from [Google Cloud Console](https://console.cloud.google.com/).
   - Enable "Maps SDK for Android".
   - Replace the API key in `AndroidManifest.xml`.

3. **Build**:
   - Open in Android Studio (Hedgehog or newer).
   - Sync Gradle.
   - Build and Run.

## Testing Strategy

- **Unit Tests**: Business logic in ViewModels and Use Cases (using MockK/JUnit).
- **Integration Tests**: Repository layer with Room and Firebase mocks.
- **UI Tests**: Compose UI tests using Semantics.
- **Manual Testing**: Verifying notifications, map markers, and dark mode transitions.

## Deployment Steps

1. Configure Proguard rules in `proguard-rules.pro`.
2. Generate Signed Bundle/APK from Android Studio.
3. Upload to Google Play Store Console.
4. Set up Firebase App Distribution for internal testing.
=======
# JanAushadhiFinder
>>>>>>> 42c4af5c7e9e34497ef87cd7d6cdb1fa69d095ca
