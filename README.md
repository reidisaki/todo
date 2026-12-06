# android-todo

You can add a todo, check it off and delete it. The app asks before it deletes. A button loads 200 demo todos from jsonplaceholder.typicode.com. Everything is saved in a Room database, so it's still there after you close the app.

It uses Compose, a ViewModel with StateFlow, Room and Retrofit. There is no Hilt. TodoApp creates the database, the API and the repository.


## Setup


Open the android-todo folder in Android Studio, not the repo root. Then press Run.

To install from a terminal:

```bash
./gradlew :app:installDebug
```

## Tests

The unit tests run on your computer. They use MockK and Turbine.

```bash
./gradlew :app:testDebugUnitTest
```

The Room test and the Compose test need a running emulator.

```bash
./gradlew :app:connectedDebugAndroidTest
```