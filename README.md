# Lost & Found (Jetpack Compose)

A simple lost and found board for Android, written in Kotlin with Jetpack Compose and Material 3. Assignment 2 for course 681180, Mobile Application Development. Assignments 3 and 4 build on it.

## Features

- **Items list** (`LazyColumn`): picture, title, id and a "returned" checkbox per item. Tap the checkbox to change the status, tap the row to open the details.
- **New item**: title, id, contact phone, location, returned. Title and id are required; the id must be unique.
- **Item details**: every field of the item, and an "Edit" button.
- **Edit item**: change any field, including the id, or delete the item.
- Each screen is its own Activity, opened with an Intent.
- Data lives in an in-memory model (`Model`), so it is gone when the app closes.
- Nothing is lost on rotation, including text typed in a form. Works with font size at 200%.
- Hebrew and English. The app follows the phone's language (Hebrew phone: Hebrew app), and the layout flips right-to-left in Hebrew.

## Requirements to build

- JDK 17 (Android Studio's bundled `jbr` works)
- Android SDK 34
- Gradle is downloaded by the wrapper (`gradlew`)

## How to run

**Android Studio:** open the project folder and run the `app` configuration on an emulator or device.

**Command line (Windows):**

```
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
gradlew.bat assembleDebug test
gradlew.bat installDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`. On macOS/Linux use `./gradlew`.

## Project structure

Under `app/src/main/java/com/example/lostandfound/`:

- `Model.kt` - the `Item` data class and `Model`, the in-memory list of items
- `Theme.kt` - the app theme (light/dark), the spacing scale, size tokens and the `@ThemePreviews` annotation
- `Ui.kt` - shared composables: `Screen` (theme, top bar, max width), `ItemPicture`, `ItemForm` and `ItemFormContent` (New and Edit)
- `ItemsListActivity.kt`, `NewItemActivity.kt`, `ItemDetailsActivity.kt`, `EditItemActivity.kt` - one Activity per screen

`app/src/test/.../ModelTest.kt` - JUnit tests for the model. Strings are in `res/values/strings.xml` (English) and `res/values-iw/strings.xml` (Hebrew), the item picture is `res/drawable/item_picture.xml`.

## Screen recording

Demo video (2:45, Hebrew UI, shows add, toggle, rotation, edit including the id, delete): https://drive.google.com/file/d/15w4VxgGvYgq2gP7rJSwtkg98gyK758Gs/view

The file is private for now; share it with the lecturer (or "anyone with the link") before submitting.

## Docs

- [SPEC.md](SPEC.md) - what the app must do
- [CLAUDE.md](CLAUDE.md) - rules and context for the coding agent
- [REVIEW_LOG.md](REVIEW_LOG.md) - mistakes the agent made and how we fixed them
- [EXPLANATION.md](EXPLANATION.md) - a Hebrew walkthrough of the code
- AI declaration form: submitted separately on Moodle (TODO: Yonatan and Aviv fill it in)

## Students

- יונתן עיני (Yonatan Eini), ID: TODO-FILL-IN
- אביב זרחיהו (Aviv Zerahiahu), ID: TODO-FILL-IN
