# DriveSync

An Android app for monitoring a fleet of electric vehicles. After signing in, users see every vehicle's photo, battery level, remaining range and online/offline status, can search the fleet, and can open any vehicle for full details such as current speed, odometer and when it last reported in.

---
<summary><h3> ➡️ Demo Video 📺 </h3></summary>

https://github.com/user-attachments/assets/ff856dc7-632b-412a-a5c2-7cee029abbb3

---
## About

- **Sign in / sign up** with email and password (Firebase Authentication). Signed-in users go straight to the dashboard on the next launch; a profile screen shows the account and lets the user log out.
- **Vehicle dashboard**: a responsive grid of vehicle cards (one column on phones, more on tablets and in landscape) showing the photo, model, battery level, range and live status.
- **Search** by vehicle name or model year, filtering as you type.
- **Vehicle details**: battery overview with charge status, estimated range, current speed, odometer and last-updated time.
- **Refresh**: a refresh button and pull-to-refresh on the details screen; "Try again" on the dashboard's error screen.
- **Offline-friendly caching**: API responses are cached locally for 5 minutes, and the last cached copy is shown when the device is offline.
- **Loading, empty and error states** on every screen, with placeholder layouts that match the real content.
- **Light and dark themes**, with accessibility labels on custom visuals (battery level, status, buttons).

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM + Clean Architecture (data / domain / presentation layers) |
| Dependency injection | Hilt |
| Networking | Retrofit + Gson |
| Async work and state | Kotlin Coroutines + StateFlow |
| Navigation | Navigation Compose |
| Image loading | Coil |
| Local cache | Room |
| Authentication | Firebase Authentication (email/password) |
| Testing | JUnit 4 |

Build setup: AGP 9.4 (built-in Kotlin), Kotlin 2.3.10, KSP, Gradle version catalog (`gradle/libs.versions.toml`). `minSdk` 24, `targetSdk`/`compileSdk` 37.


**Layers**

- **Presentation**: Compose screens and ViewModels. Each screen has a *stateful* entry point that gets its ViewModel from Hilt and collects state with `collectAsStateWithLifecycle()`, and a *stateless* `...Content` composable that only renders state. The stateless part is what the `@Preview`s use, and it can be UI-tested without a ViewModel. Screens are built from small reusable components: `VehicleCard`, `VehicleImage`, `BatteryIndicator`, `RangeInfo`, `VehicleStatusBadge`, `StatTile` and others.
- **Domain**: plain Kotlin with no Android dependencies. `VehicleListModel`, the `VehicleListRepository` interface, and the use cases `GetVehiclesUseCase` and `GetVehicleByIdUseCase`. The use cases turn repository calls into a `Flow<UiState<T>>`: `Loading`, then `Success` or `Error`, with network failures mapped to a user-friendly message.
- **Data**: the Retrofit `VehicleAPI`, DTOs and the `toVehicle()` mapper, the Room cache, and `VehicleListRepositoryImpl`, which decides between cache and network.

**UI state**: a single sealed `UiState<T>` (`Loading`, `Success`, `Error`) is used across the app. `Loading` and `Error` can carry the previously loaded data, which lets the details screen keep the vehicle on screen while refreshing, and show a snackbar instead of an error page when a refresh fails.

**Caching strategy** (`VehicleListRepositoryImpl.fetchData`):
1. If a cached response for the URL is younger than `CACHE_VALIDITY` (5 minutes), return it without calling the network.
2. Otherwise, call the API, store the JSON in Room and return it.
3. If the network call fails on a normal load, fall back to the last cached copy, even if it has expired. A user-initiated refresh (`forceRefresh = true`) skips the cache and reports failures, so the user knows the refresh didn't work.

**Navigation**: a single `NavHost` with string routes: `login` → `signup`, `dashboard` → `vehicle/{vehicleId}` and `profile`. The start destination is chosen once from the current Firebase user. Logging in or out clears the back stack, so Back never returns to the login screen or to signed-in screens. The details ViewModel reads `vehicleId` from `SavedStateHandle`, so it survives rotation without fetching again.

**Dependency injection**: Hilt modules provide Retrofit (`NetworkModule`), and the Room database, repository and `FirebaseAuth` (`DataModule`). Use cases and ViewModels use constructor injection.

## Package structure

```
com.example.drivesync
├── DriverSyncApplication.kt        # @HiltAndroidApp; Coil image loader (adds a User-Agent)
├── MainActivity.kt                 # Edge-to-edge, theme, DriveSyncNavHost
├── ui/theme/                       # Colors, typography, light/dark theme
└── driverSyncApp/
    ├── core/
    │   ├── Constants.kt            # Base URL, endpoint, cache validity
    │   └── UiState.kt              # Loading / Success / Error
    ├── data/
    │   ├── cache/                  # Room: AppDatabase, DataCache entity, DataCacheDao, ResponseUtil
    │   ├── dto/                    # VehicleListDto + toVehicle() mapper
    │   ├── interface/              # VehicleAPI (Retrofit)
    │   └── repoitoryImpl/          # VehicleListRepositoryImpl (cache + network)
    ├── di/                         # Hilt: NetworkModule, DataModule
    ├── domain/
    │   ├── model/                  # VehicleListModel
    │   ├── repository/             # VehicleListRepository interface
    │   └── Usecases/               # GetVehiclesUseCase, GetVehicleByIdUseCase
    └── presentation/
        ├── VehicleListViewModel.kt     # List state + search
        ├── VehicleDetailsViewModel.kt  # Details state + refresh
        ├── authentication/         # AuthViewModel, AuthState, LoginPage, SignupPage, shared form
        ├── dashboard/              # VehicleDashboardScreen + components/
        ├── details/                # VehicleDetailsScreen + components/
        ├── navigation/             # DriveSyncNavHost, routes
        └── profile/                # ProfileScreen (account + logout)
```

Unit tests live in `app/src/test/`, mirroring the main packages.

## Build and run

### Requirements
- Android Studio 2026.1 or newer (it bundles Kotlin 2.3.10, matching the project)
- JDK 17+ (the JDK bundled with Android Studio works)
- An Android device or emulator running Android 7.0 (API 24) or higher

### 1. Clone
```bash
git clone https://github.com/nishkarsh800/DriveSync.git
```

### 2. Add your Firebase config (required)
`google-services.json` is **not** in the repository, because it contains the Firebase project's API key. The build fails until you add one:

1. In the [Firebase console](https://console.firebase.google.com), create a project (or open an existing one).
2. Add an **Android app** with the package name **`com.example.drivesync`**.
3. Download `google-services.json` and place it at `app/google-services.json`. It is git-ignored.
4. Under **Authentication → Sign-in method**, enable **Email/Password**.

### 3. Run
Open the project in Android Studio, let Gradle sync, and run the `app` configuration. Or, from the command line:
```bash
./gradlew :app:installDebug
```
Create an account on the sign-up screen; Firebase signs you in straight away.

### Tests
```bash
./gradlew :app:testDebugUnitTest
```
The unit tests cover the domain and mapping logic, using an in-memory fake repository (no network, database or mocking library):
- `GetVehiclesUseCaseTest`: Loading → Success, network failure → "Couldn't reach server", other failures carry their message, and `forceRefresh` reaches the repository.
- `GetVehicleByIdUseCaseTest`: requests the right id; network failure becomes an error state.
- `VehicleListDtoMapperTest`: the API's `url` field maps to `imageUrl` and every other field is copied.

## Key assumptions and limitations

**Assumptions**
- The backend is a **Postman mock server** returning static data: `GET /vehicles` and `GET /vehicles/{id}`. Values don't change between calls, so refresh demonstrates the flow rather than showing new numbers.
- `range` is in **kilometres** and `currentSpeed` in **km/h**. The `model` field holds a **model year** (for example "2024") and is shown as the subtitle under the vehicle name.
- `lastUpdated` is an ISO-8601 UTC timestamp and is shown in the device's locale and time zone.
- Battery colors: green above 50%, amber from 21–50%, red at 20% and below.
- Vehicle photos are hosted on Wikimedia Commons, which rejects requests without a descriptive `User-Agent`, so the app's Coil image loader sets one.

**Limitations**
- **The vehicle data isn't tied to the signed-in user.** Firebase controls access to the app, but the mock API is public and returns the same fleet for everyone.
- **Authentication is email/password only**, with no password reset, email verification or confirm-password field. Firebase enforces its own rules, such as a minimum of 6 characters.
- **The cache isn't per user** and isn't cleared on logout. It holds only public mock data, but a real app would scope or clear it.
- **Search is client-side**: it filters the already-loaded list by name or model. That fits a small fleet; a large one would need server-side search and paging.
- **Tests cover the domain and mapping logic only.** There are no UI or instrumented tests, and the repository's cache logic and the ViewModels aren't unit-tested because they depend on Room, Firebase and the Android main dispatcher.

Keep Contributing 😄
