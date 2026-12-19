# CLAUDE.md

Lost & Found board for Android in Jetpack Compose. University assignment (course 681180, Assignment 2) done by a pair of students. Assignments 3 and 4 build on it. See SPEC.md for what to build.

## Stack

- Kotlin 2.0, AGP 8.5, Gradle 8.7, JDK 17, single module `app`, package `com.example.lostandfound`
- minSdk 24, compileSdk and targetSdk 34 (only SDK 34 is installed)
- Jetpack Compose (Compose BOM) and Material 3; dependencies in `gradle/libs.versions.toml`

## File layout (`app/src/main/java/com/example/lostandfound/`)

- `Model.kt` - `Item` data class and `Model`, the in-memory "database" (a singleton `object` with a `mutableStateListOf`)
- `Ui.kt` - shared composables: `Screen` (theme + top bar), `ItemPicture`, `ItemForm` (used by New and Edit)
- `ItemsListActivity.kt` (launcher), `NewItemActivity.kt`, `ItemDetailsActivity.kt`, `EditItemActivity.kt` - one Activity per screen
- `res/values/strings.xml` (English) and `res/values-iw/strings.xml` (Hebrew) - every user-visible string, same keys in both; `res/drawable/item_picture.xml` - the one static picture
- `app/src/test/...` - JUnit tests for `Model`

## Rules

- Compose and Material 3 only. Never add XML layouts, Views, Fragments or the Navigation library.
- Each screen is its own Activity, opened with an explicit Intent. Pass only the item id as an extra (`EXTRA_ID`).
- Data lives only in `Model`. No Room, files, SharedPreferences or network in A2.
- Declarative UI: change state (Model or `rememberSaveable`), never update UI by hand. Form fields use `rememberSaveable` so they survive rotation.
- Items are immutable: change one by replacing it in the list (`copy`), so Compose sees the change.
- Ids are unique and required; titles are required.
- Details and Edit close in `onCreate` when `Model` is empty (the app was killed). Never call `finish()` from the composition when `Model.find` is null: it races with the Edit result after an id change (see REVIEW_LOG #3).
- After any fix, re-test the flows it touches on the emulator: add, edit (including the id), toggle, delete, rotate.
- Colors and fonts from `MaterialTheme`, spacing from the `Spacing` constant, text from `strings.xml`. No hard-coded strings or colors.
- Every new string goes in both strings.xml files. RTL must work: use start/end (never left/right), `Icons.AutoMirrored` for arrows, and keep each screen's content inside `Screen` (its full-size `Box` makes the body start on the right in Hebrew). Check new screens with the app locale set to Hebrew.
- Screens must work with font scale 200%: scroll long content, let text wrap, no fixed heights on text.
- Keep the code minimal; the students must explain every line. No extra architecture, libraries or features they did not ask for.
- Never put secrets in git. Never commit build outputs or the screen recording (`*.mp4`).
- Do not create remote repositories, push, or invite anyone. Small commits, one change each.
- Before saying something works, run `./gradlew assembleDebug test` and check it passes.

## How to run

- Windows CLI: set `JAVA_HOME` to Android Studio's `jbr` (JDK 17), then `gradlew.bat assembleDebug test`
- Install on a running emulator: `gradlew.bat installDebug`
