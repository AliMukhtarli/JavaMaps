# JavaMaps

JavaMaps is an Android application for saving and managing favorite places with Google Maps. The user can see their location, long-press the map to choose a place, save it on the device, and open or delete it later.

## Features

- Display Google Maps
- Show the current location
- Request location permission
- Select a place by long-pressing the map
- Save a place name and coordinates on the device
- List saved places
- Open a saved place on the map
- Delete a saved place

## Technologies

- Java
- Android SDK
- Google Maps SDK
- Room
- RxJava 3
- RecyclerView
- View Binding
- AndroidX
- Material Components

The module compiles with Java 11. `minSdk` is 24.

## Requirements

- Android Studio
- JDK 11
- Android SDK
- A Google Maps API key for this app

## Installation

```bash
git clone https://github.com/AliMukhtarli/JavaMaps.git
cd JavaMaps
```

Open the folder in Android Studio and let Gradle sync.

The Maps key is read from the manifest meta-data `com.google.android.geo.API_KEY`. Create a key in Google Cloud, restrict it to this Android application, and keep it out of public commits when you rotate it. Google's setup guide: [Get an API key](https://developers.google.com/maps/documentation/android-sdk/get-api-key).

## Usage

1. Open the app to see saved places.
2. Open the map. Grant location permission if asked.
3. Long-press the map, name the place, and save it.
4. Open a saved place to see it on the map, or delete it from the list.

## Project structure

```text
app/              Android application module
gradle/           Gradle wrapper
build.gradle      Root Gradle file
settings.gradle
```
