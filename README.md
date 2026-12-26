# Tiffin

## What I cut and why

- **Booking and checkout.** Members can see two example delivery windows. Reserving one without inventory would create a misleading confirmation.
- **GPS and search.** The twelve kitchens are a fixed neighbourhood sample. Veg and non-veg filters are enough to narrow this list without requesting location access.
- **Account sync and real billing.** The trial is a local simulation. Reinstalling or clearing storage resets it. There is no charge, background renewal or payment SDK.
- **Extra modules and pass-through use cases.** Two small repositories and a pure billing policy keep the business rules testable within one app module.

| Nearby kitchens | Weekly menu | Trial terms | Member view |
| --- | --- | --- | --- |
| ![List](docs/screens/list.jpg) | ![Kitchen](docs/screens/menu.jpg) | ![Paywall](docs/screens/membership.jpg) | ![Unlocked](docs/screens/unlocked.jpg) |

## Install and run

Android 7.0 (API 24) or later. The application ID is `com.tiffin.daily`. All kitchens and photographs work offline.

With the supplied APK and one authorized Android device, run `adb install -r Tiffin-debug.apk`. Open **Tiffin** from the launcher.

### Build from a checkout

Use JDK 21 to start the checked-in Gradle 9.6.0 wrapper. The project requests a JDK 25 daemon through Gradle's toolchain resolver. Install Android SDK Platform 37, Build Tools 37.0.0 and Platform Tools. Point `ANDROID_HOME` or the untracked `local.properties` entry `sdk.dir` at the SDK. The first build needs internet access for Gradle, the toolchain and Maven artifacts. No API key is required.

```sh
./gradlew clean assembleDebug testDebugUnitTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n com.tiffin.daily/com.tiffin.app.MainActivity
```

On Windows use `gradlew.bat`. Run `./gradlew connectedDebugAndroidTest` with an unlocked device or emulator for the Compose tests. Stop any active UIAutomator inspection session first. The tests launch a debug-only Compose host with an in-memory membership repository.

## Reviewer walkthrough

1. On a fresh install, filter kitchens, open a menu, tap **Subscribe for ₹1**, read the two charges and close the offer.
2. Force-stop with `adb shell am force-stop com.tiffin.daily` and reopen. Repeat once. The offer appears automatically on launch three only.
3. Start the simulated trial. Open any kitchen and select different days. Force-stop and reopen again. The Member badge and menu access should persist and the offer should stay away.

For a new demo only, `adb shell pm clear com.tiffin.daily` deletes **all** saved app data. A fresh task counts as a launch. Resuming, rotating or restoring the same task after system process death does not. A force-stop starts a new task on next open.

**Product assumption.** Free users can see today's meal and the week strip. The six upcoming meals and delivery windows unlock with the trial. The monthly plan starts 24 elapsed hours after purchase. The paywall shows that instant as a named local date. Meal prices are separate from membership.

## Implementation

- **Data** reads and validates `app/src/main/assets/kitchens.json` off the main thread. Preferences DataStore atomically records the last visit ID, count and first purchase timestamp.
- **Domain** defines the kitchen and membership models, repository interfaces and `PaywallPolicy`. The policy uses elapsed time even across daylight saving changes.
- **Presentation** uses Compose, Navigation, immutable screen states and two activity-scoped ViewModels. Only a kitchen ID travels in navigation. Saved state retains the visit ID, offer and dismissal. Compose saves the filter, list position and day selection. A membership read failure offers retry before making any paywall decision.
- **Analytics** uses one interface and Logcat. Run `adb logcat -s TiffinAnalytics:I`. The four events measure discovery (`kitchen_list_viewed`), kitchen interest (`kitchen_detail_viewed`), offer exposure (`paywall_viewed`) and a confirmed write (`trial_started`). The last two distinguish third launch from a subscription action.

The JVM tests cover malformed and empty catalogues, retry, asset completeness, restored visits, purchase failures, duplicate taps and date boundaries. To exercise empty and error states visually, temporarily replace the asset with `[]` or malformed JSON in a disposable checkout, then rebuild.


## Task 2 · Review of the generated list

| Problem | Consequence and fix |
| --- | --- |
| A new, ordinary mutable list is created during composition. | Mutating it does not notify Compose and recomposition discards it. Publish immutable results through a StateFlow. |
| The effect is keyed to the collection it mutates, and the ViewModel is ignored. | Changes in key equality or re-entering composition can refetch data. Load once per ViewModel and retry explicitly. |
| Blocking URL reads and parsing run in the UI coroutine without failure handling. | The screen can freeze or crash on network, I/O or decoding errors. Move the work to an I/O dispatcher and expose recoverable states. |
| A privileged key ships in the APK and URL. | Extraction or URL logging can lead to unauthorized charges. Revoke an exposed key and keep provider credentials on a server. This offline build needs none. |

### Corrected version

This compact version uses the same types as the app. The repository owns I/O, the ViewModel owns loading and the composable renders state. The shipping list also has filters and navigation.

```kotlin
class KitchenListViewModel(private val repository: KitchenRepository) : ViewModel() {
    private val _state = MutableStateFlow<Catalogue>(Catalogue.Loading)
    val state = _state.asStateFlow()

    init { reload() }

    fun reload() {
        _state.value = Catalogue.Loading
        viewModelScope.launch {
            _state.value = try {
                val rows = repository.kitchens()
                if (rows.isEmpty()) Catalogue.Empty else Catalogue.Ready(rows)
            } catch (_: IOException) {
                Catalogue.Failed
            } catch (_: IllegalArgumentException) {
                Catalogue.Failed
            }
        }
    }
}

class AssetKitchenRepository(private val assets: AssetManager) : KitchenRepository {
    override suspend fun kitchens(): List<Kitchen> = withContext(Dispatchers.IO) {
        decodeKitchens(assets.open("kitchens.json").bufferedReader().use { it.readText() })
    }
}

@Composable
fun KitchenList(vm: KitchenListViewModel, onOpen: (String) -> Unit) {
    when (val state = vm.state.collectAsStateWithLifecycle().value) {
        Catalogue.Loading -> StatusPanel()
        Catalogue.Empty -> StatusPanel("No kitchens nearby today.", vm::reload)
        Catalogue.Failed -> StatusPanel("Couldn’t load kitchens.", vm::reload)
        is Catalogue.Ready -> LazyColumn {
            items(state.kitchens, key = { it.id }) { kitchen ->
                KitchenRow(kitchen) { onOpen(kitchen.id) }
            }
        }
    }
}
```

## Task 3 · Release note

**Release candidate.** This build is suitable for an internal trial. Public billing needs verified purchases, cancellation and restore support first.

**Before rollout.** Test a small API 24 emulator, the Android 14 Xiaomi and an API 37 Pixel emulator. Check a clean install and an upgrade, offline startup, large text, TalkBack, gesture insets, rotation and process restoration. Dismiss a Subscribe offer, check the third launch, double-tap purchase and force-stop immediately after success. Check the named date around midnight, a time-zone change and a daylight saving transition.

**Biggest risk.** A returning subscriber sees the offer again after a storage or migration failure. Before production, compare offer impressions against server-verified active memberships. Alert on any confirmed overlap and track membership read failures by release. The demo logs locally and cannot send that alert.

**11 pm rollback.** Halt the staged rollout. Disable the automatic offer remotely if a production flag is available. For users already upgraded, rebuild the last known-good code with a higher version code, preserve the current storage schema, verify an upgrade with a paid fixture and ship a recovery update. Check that the alert clears.

**Next three changes, in order**

1. Verify and restore subscriptions with Play Billing and a backend.
2. Add entitlement monitoring and a remotely controlled offer switch.
3. Connect delivery windows to real kitchen capacity and booking.

## Task 4 · How I used AI

**Tools and contribution.** I used gemini and it  wrote at least 80% of the code. Codex handled most of the  Kotlin and tests. I chose the architecture and added locals assets and datas. I used ChatGPT for the [food photos](docs/photography.md) and i have added the prompt that i used in docs folder.

**My best prompt, as sent**


> I’ve outlined the architecture and folder structure for Tiffin. Use the requirements I’ve attached and follow the existing MVVM structure, keeping data, domain and presentation separate. Use the local menu data and photos in `app/src/main/assets` and the font in `app/src/main/res/font`.

**What the agent missed.** The weekly menu repeated “Members only” six times. On the phone, the last few days didn’t even fit on screen. After checking , I switched to a seven-day picker that fits in one row.
