# SPEC - Lost & Found (Assignment 2)

A simple lost and found board for Android, written in Kotlin with Jetpack Compose and Material 3. Course 681180, Mobile Application Development. Pair: Yonatan Eini and Aviv Zerahiahu. Assignments 3 and 4 will build on this app.

## Item

An item has: **title**, **id**, **contact phone**, **location** (where it was lost or found), and **returned** status (yes/no). Every item shows the same static picture that is stored in the project (no camera or gallery yet).

## Screens

Each screen is a separate Activity, opened with an Intent.

1. **Items list** (launcher). A `LazyColumn` of every reported item. Each row shows the picture, title, id and a checkbox for the returned status. Tapping the checkbox changes the status. Tapping the row opens the item's details. A button opens "New item". When the list is empty, a short message says so.
2. **New item.** A form with all the fields. Save adds the item and goes back to the list.
3. **Item details.** Shows every field of the selected item and an "Edit" button.
4. **Edit item.** The same form, filled with the item. Every field can be changed, including the id. Save updates the item; Delete removes it. After a save, details shows the updated item (even if its id changed). After a delete, the app goes back to the list.

## Rules

- Title and id are required. An id must be unique: Save stays disabled while the id is empty or used by another item.
- The "database" is an in-memory model (a singleton object), as in class. Data is gone when the app closes.
- The UI updates by itself when the model changes (Compose state), and nothing is lost when the screen rotates, including text typed in a form.
- All text is in `strings.xml`, in English and Hebrew; in Hebrew the layout is right-to-left. Colors and fonts come from `MaterialTheme`. Screens scroll, so text at 200% font size is not clipped. Dark mode follows the phone. On tablets and in landscape, content is at most 600dp wide and centred.
- The list screen has four states: Loading (skeleton cards), Error (message and Try again), Empty (a message) and Content. With in-memory data only Empty and Content happen; the other two are ready for A3/A4.

## Out of scope

Real database, camera or gallery, search, login, networking.
