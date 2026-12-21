# CLAUDE.md

Lost & Found board for Android in Jetpack Compose. University assignment (course 681180, Assignment 2) done by a pair of students. Assignments 3 and 4 build on it. See SPEC.md for what to build.

## Stack

- Kotlin 2.0, AGP 8.5, Gradle 8.7, JDK 17, single module `app`, package `com.example.lostandfound`
- minSdk 24, compileSdk and targetSdk 34 (only SDK 34 is installed)
- Jetpack Compose (Compose BOM) and Material 3; dependencies in `gradle/libs.versions.toml`

## File layout (`app/src/main/java/com/example/lostandfound/`)

- `Model.kt` - `Item` data class and `Model`, the in-memory "database" (a singleton `object` with a `mutableStateListOf`)
- `Theme.kt` - `LostFoundTheme` (light/dark), the `MaterialTheme.spacing` scale, size tokens (`ContentMaxWidth`, `PictureSize`, `FabSize`), `@ThemePreviews` and `SampleItems` for previews
- `Ui.kt` - shared composables: `Screen` (theme + top bar + max width), `ItemPicture`, `ItemForm` (route of the New/Edit form) and `ItemFormContent` (stateless form)
- `ItemsListActivity.kt` (launcher), `NewItemActivity.kt`, `ItemDetailsActivity.kt`, `EditItemActivity.kt` - one Activity per screen
- `res/values/strings.xml` (English) and `res/values-iw/strings.xml` (Hebrew) - every user-visible string, same keys in both; `res/drawable/item_picture.xml` - the one static picture
- `app/src/test/...` - JUnit tests for `Model`

## Rules

- Compose and Material 3 only. Never add XML layouts, Views, Fragments or the Navigation library.
- Each screen is its own Activity, opened with an explicit Intent. Pass only the item id as an extra (`EXTRA_ID`).
- Data lives only in `Model`. No Room, files, SharedPreferences or network in A2.
- Declarative UI: change state (Model or `rememberSaveable`), never update UI by hand. Form fields use `rememberSaveable` so they survive rotation.
- Items are immutable: change one by replacing it in the list (`copy`), so Compose sees the change.
- Ids are unique and required; titles are required. `Model.add` and `Model.update` ignore an id another item already has.
- Details and Edit close in `onCreate` when `Model` is empty (the app was killed). Never call `finish()` from the composition when `Model.find` is null: it races with the Edit result after an id change (see REVIEW_LOG #3).
- After any fix, re-test the flows it touches on the emulator: add, edit (including the id), toggle, delete, rotate.
- Every new string goes in both strings.xml files. RTL must work: use start/end (never left/right), `Icons.AutoMirrored` for arrows, and keep each screen's content inside `Screen` (its full-size `Box` makes the body start on the right in Hebrew). Check new screens with the app locale set to Hebrew.
- Screens must work with font scale 200%: scroll long content, let text wrap, no fixed heights on text.
- Keep the code minimal; the students must explain every line. No extra architecture, libraries or features they did not ask for.
- Never put secrets in git. Never commit build outputs or the screen recording (`*.mp4`).
- Do not create remote repositories, push, or invite anyone. Small commits, one change each.
- Before saying something works, run `./gradlew assembleDebug test` and check it passes.

## UI rules (L4)

- Colours, type and shapes come from `MaterialTheme` only, through `LostFoundTheme`. No `Color(0x…)`, no `fontSize = …sp`, no `RoundedCornerShape(…)` outside `Theme.kt`.
- Spacing comes from `MaterialTheme.spacing` (`Theme.kt`). Never invent a dp value for padding or a gap. A dp literal is allowed only for the size of a thing, and only in `Theme.kt`.
- No fixed height or width on anything that holds text. Text that can be long in a list has `maxLines` and an ellipsis; the details screen shows it in full.
- Every user-facing string is in `res/values/strings.xml`, with its Hebrew in `res/values-iw/strings.xml`. Counts use `<plurals>`. What the user typed is data and is never translated.
- Material 3 only (`androidx.compose.material3`). No Material 2 components from `androidx.compose.material` (its `icons` package is allowed), no XML layouts.
- `start` and `end`, never `left` and `right`. Icons that point a direction are `Icons.AutoMirrored`.
- Modifier order: size, then `clickable`, then the inner `padding`. A clickable card is `Card(onClick)`, so the whole card is the touch target. Every touch target is at least 48 dp.
- Content is at most `ContentMaxWidth` (600 dp) wide and centred; `Screen` does this for every screen.
- Every component takes its data as parameters and has a `@ThemePreviews` preview with `SampleItems` (light, dark, Hebrew, 200% font, 320 dp, tablet).

## State rules (L5)

- For every piece of state, say how long it must live: one recomposition, while the screen is shown, across rotation, or across process death. Data that must live for good is in `Model` (a database in A3/A4).
- `remember { mutableStateOf(…) }` survives recomposition only. Anything the user typed or picked uses `rememberSaveable`.
- `rememberSaveable` holds only what a Bundle can hold: save an item's id, never the item.
- `remember(key) { … }` for a cached value: list every input as a key, or do not cache. `remember { Model.otherIds(…) }` has no key on purpose: it is a snapshot taken when the form opens.
- Lazy lists always pass `key = { it.id }`.
- Never create a `mutableStateOf` in a composable without `remember`.

## Screen and list rules (L5)

- Screens are stateless: `XxxContent(state, onEvent)` takes values and one `onEvent` lambda. The Activity's `setContent` is the route: it reads `Model` and turns each event (a sealed `XxxEvent`) into a `Model` change or an Intent. No ViewModel or Navigation yet (lectures 6-7).
- State holds immutable values: `List`, not `MutableList`. Replace a value, never mutate it in place.
- No I/O, sorting or filtering in a composable body: use `remember(keys) { … }` or a pure, tested function in `Model`.
- Side effects only in effect APIs (`LaunchedEffect`, `DisposableEffect` …) or in event handlers, never in the composable body.
- Lists longer than a screen are lazy, with `key = { it.id }`.
- Every list screen has Loading, Empty, Error and Content states: a sealed `XxxUiState` (`Loading`, `Error(message)`, `Content(items)`; Empty is `Content` with an empty list), skeleton cards for Loading, the message and Try again (`Retry` event) for Error, texts in both strings.xml files, and one `@ThemePreviews` preview per state. In A2 the route always sends `Content` (in-memory data cannot load or fail); A3/A4 use the other states.

## How to run

- Windows CLI: set `JAVA_HOME` to Android Studio's `jbr` (JDK 17), then `gradlew.bat assembleDebug test`
- Install on a running emulator: `gradlew.bat installDebug`
