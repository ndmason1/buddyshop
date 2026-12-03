BuddyShop is a collaborative shopping app for android.

## Scope (v1)

A simple personal grocery list, installed by sideloading (not published). Keep it simple:
no backend, no accounts, all data stored locally on the device.

Features: add/remove items, check/uncheck items, alphabetical sorting, custom categories.

## Data model

- `Category`: id, name.
- `Item`: id, name, optional category, `checked` flag.
- **Checked means "already bought"** (Google Keep style). Unchecked items are what's still needed.
- Items are sorted alphabetically, grouped by category ("Uncategorized" for none).

## Stack

- Kotlin + Jetpack Compose (Material 3), single activity, one ViewModel, no DI framework.
- Room 2.8 (via KSP) for local storage. Code is in `app.buddyshop.data`, and exported schemas in `app/schemas/` are committed. Any schema change needs a version bump and a migration, because the data on the phone is real.
- Item and category names are unique, ignoring case. Adding an existing item un-checks it instead of creating a duplicate, and keeps its category unless a different one is chosen.
- UI: one screen (`ui/ShoppingListScreen.kt`). Tap an item to check it, long-press to edit or delete. The add bar is at the bottom, and the overflow menu has "Manage categories" (create, rename and delete, in `ui/ManageCategoriesDialog.kt`) and "Delete checked items". Icons are vector drawables in `res/drawable`, not the material-icons library.
- `BuddyShopApp` owns the repository, and `ShoppingListViewModel` uses it through `ShoppingListViewModel.Factory`.
- `.\gradlew.bat testDebugUnitTest` runs the unit tests.
- AGP 9 with built-in Kotlin support, so there's no `kotlin-android` plugin. Versions live in `gradle/libs.versions.toml`.
- Package / applicationId: `app.buddyshop`. minSdk 26, compile/targetSdk 37.

## Build

- `.\gradlew.bat assembleDebug` builds `app/build/outputs/apk/debug/app-debug.apk`.
- `.\gradlew.bat installDebug` installs on a USB-connected phone with USB debugging on.
