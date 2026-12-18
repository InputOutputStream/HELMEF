# HELMEF

An **Android app (Kotlin)** to find local shops on a map and search them by category, with an AI assistant. It was built by a small team; see [Contributors](#contributors).

> **Status: working prototype** with Cameroon-based demo data (shops around Yaoundé).

## Features

- Interactive **Mapbox** map with real-time location and markers for shops.
- Shop and product search by **category**.
- Account login with **Firebase Authentication**, data with **Cloud Firestore**.
- An **AI assistant** screen (`IAActivity`) backed by an Ollama server or the Gemini API.
- Demo dataset bundled as CSV: about 25 shops, 43 categories and 786 products (`app/src/main/res/raw/`).

## Tech

Kotlin, Android SDK, Jetpack (ViewModel, LiveData, Navigation), Jetpack Compose, Mapbox SDK, Firebase (Auth, Firestore), Ktor client.

## Setup

You must supply your own credentials; none should be committed.

1. Create a Firebase project and put your `google-services.json` in `app/`.
2. Create Mapbox tokens: a public token in `app/src/main/res/values/mapbox_access_token.xml` and a downloads token in your **user-level** `~/.gradle/gradle.properties` (`MAPBOX_DOWNLOADS_TOKEN`).
3. Add your Google API key the same way (`GOOGLE_API_KEY`), and set the Ollama endpoint in `OllamaApiService.kt`.
4. Build and install:
   ```bash
   ./gradlew assembleDebug
   ```

## Layout

```
app/src/main/java/com/community/helmef/
  ui/home/       map and shop search (HomeFragment)
  ui/gallery/    gallery screen (ViewModel)
  LoginActivity, SplashActivity, IAActivity, OllamaApiService, adapters
app/src/main/res/raw/   CSV demo data
```

## Contributors

[SparkJorel](https://github.com/SparkJorel), [richel-k](https://github.com/richel-k) and [InputOutputStream](https://github.com/InputOutputStream).
