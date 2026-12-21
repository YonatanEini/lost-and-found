# Review log

Real mistakes the coding agent made, how we noticed them, and how we fixed them, in the order they happened. Commit hashes refer to this repository's history.

---

## 1. The "Returned" checkbox touched its label

**The mistake:** In `ItemForm` (`Ui.kt`) the agent put the checkbox and its text in a `Row` with no space between them. Because the `Checkbox` has `onCheckedChange = null` (the whole row is the touch target), it also loses its built-in padding, so the box and the word "Returned" were glued together.

**How we noticed:** On the emulator, with the font at 200%, we looked at the Edit screen screenshot. The text started right at the edge of the box.

**The fix** (commit `c1f0c83`): one line, `horizontalArrangement = Arrangement.spacedBy(Spacing)` on the row, the same spacing as everywhere else.

**Rule:** CLAUDE.md, UI rules: spacing comes from `MaterialTheme.spacing`; a gap between two things is `spacedBy`, never nothing.

---

## 2. A blank details screen after Android killed the app

**The mistake:** The details and edit screens look up the item with `Model.find(id)` and draw nothing when it is `null`. The agent did not think about what happens when Android kills the app in the background: the Activity comes back, but the in-memory `Model` is empty, so the user got a screen with only a title and a back arrow.

**How we noticed:** We tested it on purpose: opened an item's details, pressed Home, ran `adb shell am kill com.example.lostandfound`, and opened the app again. The details screen was empty.

**The fix** (commit `e81a22c`): when the item is not found, close the screen with `LaunchedEffect(Unit) { finish() }`. This fix was wrong, see entry 3.

**Rule:** CLAUDE.md, Rules: "Details and Edit close in `onCreate` when `Model` is empty (the app was killed)."

---

## 3. The fix for entry 2 broke editing the id

**The mistake:** After the fix above, changing an item's id in Edit and pressing Save did not go back to the updated details screen. It went straight to the list. The reason: `Model.update` changes the id at once, so the details screen recomposes with the old id, finds nothing, and closes itself before the Edit result (with the new id) arrives. Before the fix, it just showed nothing for a moment and then the new id.

**How we noticed:** While checking the demo recording frame by frame. After Save, the video showed the list instead of the details, and the next "back" left the app. The unit tests passed, because the bug is in the order of Android events, not in the model.

**The fix** (commit `9b8c86b`): do not close the screen from inside the composition. Instead, check once in `onCreate`: `if (Model.items.isEmpty()) { finish(); return }`. If a details or edit screen is created and the model is empty, the app was killed, because you can only open these screens for an existing item. We re-tested both cases on the emulator: editing the id keeps the updated details open, and after `am kill` the app shows the list.

**Lesson:** after a fix, test again the flows it touches, not only the bug it fixes. We added this to CLAUDE.md.

**Rule:** CLAUDE.md, Rules: never call `finish()` from the composition, and "After any fix, re-test the flows it touches".

---

## 4. Save tapped twice could add the same item twice

**The mistake:** `Model.add` added any item it got. The Save button is disabled when the id is taken, but a very fast double tap can run `onClick` twice before the screen redraws. Two items with the same id would also crash the list, because the id is the `LazyColumn` key.

**How we noticed:** Reviewing `NewItemActivity` line by line, we asked "what if Save runs twice?". We tried a double tap with `adb shell input tap` and could not reproduce it (adb taps are too slow), so this one was found by reading the code, not by seeing a crash.

**The fix** (commit `c441e11`): `Model.add` ignores an item whose id already exists, plus a unit test (`addIgnoresDuplicateId`).

**Rule:** CLAUDE.md, Rules: "Ids are unique and required". The model enforces it, not only the button.

---

## 5. In Hebrew, the "no items" message stayed on the left

**The mistake:** After adding the Hebrew translation (`values-iw/strings.xml`), almost everything flipped right-to-left by itself: the top bar title, the back arrow, the list rows, the checkbox rows and the + button. But the empty-list message "אין פריטים עדיין..." was stuck at the left edge. The reason: Material 3's `Scaffold` places its body at x = 0 without mirroring it for RTL. The other screens didn't show the problem only because their content is full width (a `fillMaxWidth` button or text field stretches the column). The message is narrower than the screen, so it stayed on the left. The agent wrote `Screen` in English and never checked it in RTL.

**How we noticed:** We set the app's language to Hebrew on the emulator (`adb shell cmd locale set-app-locales com.example.lostandfound --locales iw-IL`) and took a screenshot of the empty list. In the UI dump, the text bounds started at x=42 instead of ending at the right edge.

**The fix** (commit `cb85a42`): in `Screen` (`Ui.kt`), the Scaffold body is now `Box(Modifier.fillMaxSize()) { content(padding) }`. A `Box` places its children at the start, which is the right side in Hebrew. The fix is in one place, so future screens get it too. We checked again in Hebrew (the text now ends at the right edge) and in English (still on the left).

**Rule:** CLAUDE.md, Rules: keep each screen's content inside `Screen`, and check new screens with the app locale set to Hebrew.

---

## 6. "This ID already belongs to another item" right after saving a new item

**The mistake:** In `ItemForm` the id check was `Model.isIdTaken(id, item?.id)`, read from the live model on every redraw. When you press Save on a new item, `Model.add` puts it in the list, and the form redraws once more while the screen closes. Now it finds its own id in the model and shows the red error for a moment. Same for the disabled Save button.

**How we noticed:** Yonatan watched the Hebrew demo video and saw the error after adding the second item. We went through the recording frame by frame: the frame right after Save on item "Keys" (id 18) showed the red error under the id field, and the next frame was the list.

**The fix** (commit `c10809a`): the form reads the ids of the *other* items once, when it opens: `val otherIds = remember { Model.otherIds(item?.id) }`, and checks `id.trim() in otherIds`. After Save the new item is in the model, but not in that list, so no error. `Model.isIdTaken` became `Model.otherIds`, with an updated unit test. A tester subagent then recorded the moment of Save for several items and the error did not appear in any frame.

**Rule:** CLAUDE.md, State rules: `remember { Model.otherIds(…) }` has no key on purpose: it is a snapshot taken when the form opens.

---

## 7. The + button covered the last row's "returned" checkbox

**The mistake:** The list used only the Scaffold padding: `LazyColumn(contentPadding = padding)`. The floating + button sits on top of the list, so once there are enough items, the last row cannot scroll above it. In Hebrew (RTL) the button is bottom-left, exactly where the row's checkbox is. Tapping the checkbox opened "New item" instead of changing the status.

**How we noticed:** Yonatan reported "checking returned didn't update the UI". We could not reproduce that on the first rows (each toggle updated at once, also checked with `uiautomator`). The tester subagent then filled the list with 9+ items and found that the last checkbox could not be tapped at all, in portrait, landscape and at 200% font. This is the case where checking "returned" does nothing visible to the item, so we think it is what Yonatan saw.

**The fix** (commit `95f60d9`): extra bottom padding for the list, the size of the button and its margin: `bottom = padding.calculateBottomPadding() + 56.dp + Spacing * 2`. The tester re-checked that the last checkbox is above the button and toggles, in all four cases.

**Rule:** CLAUDE.md, Rules: re-test add, edit, toggle, delete and rotate after a fix, with enough items to fill the screen.

---

Entries 8-14 come from checking the code against the L4 and L5 class patterns (`docs/lectures/`). From here on we use the class format.

## 8 · No app theme and no dark mode

**Generated:** `Screen` (`Ui.kt`) wrapped every screen in a plain `MaterialTheme { }`: the default light colours, always, with no app theme and nowhere to put the spacing scale.
**Why wrong:** L4: colours, type and shapes come from the app's `MaterialTheme`, in light and dark. With the default scheme the app ignored the phone's dark setting, and the dark preview could never be right.
**Found by:** the L4 check, by reading `Ui.kt:57` (`grep isSystemInDarkTheme` found nothing).
**Fix** (commit `e2a9218`): `LostFoundTheme` in `Theme.kt` picks `darkColorScheme()` or `lightColorScheme()` from `isSystemInDarkTheme()` and provides the spacing scale. `Screen` uses it.
**Rule:** CLAUDE.md, UI rules: "Colours, type and shapes come from `MaterialTheme` only, through `LostFoundTheme`."

## 9 · Spacing was a global constant, plus a 56.dp literal

**Generated:** `val Spacing = 16.dp` in `Ui.kt:45`, and `56.dp + Spacing * 2` for the list's bottom padding (`ItemsListActivity.kt:55`).
**Why wrong:** L4: spacing comes from a `MaterialTheme.spacing` CompositionLocal with a scale (xs to xxl), never an invented dp. A global constant can't be changed per theme, and `56.dp` was a magic number with no name.
**Found by:** the L4 check (`grep "\.dp"` outside the theme).
**Fix** (commit `e2a9218`): `Spacing` data class, `LocalSpacing` and the `MaterialTheme.spacing` getter in `Theme.kt`. Every gap is now `MaterialTheme.spacing.l` (or `.s`). The `+` button size is the named token `FabSize`, next to `PictureSize`.
**Rule:** CLAUDE.md, UI rules: "Spacing comes from `MaterialTheme.spacing`... A dp literal is allowed only for the size of a thing, and only in `Theme.kt`."

## 10 · The list row was a clickable Row, and long titles had no limit

**Generated:** `ItemRow` was `Row(Modifier.fillMaxWidth().clickable(...).padding(...))` with a divider, and the title `Text` had no `maxLines`.
**Why wrong:** L4: a tappable item is `Card(onClick)`, so the whole card is one touch target with the right ripple and semantics. A very long title pushed the row to many lines.
**Found by:** the L4 check (`ItemsListActivity.kt:81-91`), then on the emulator with a long Hebrew title.
**Fix** (commit `e2a9218`): `Card(onClick = onClick)` around the row, cards spaced with `spacing.s`. The title has `maxLines = 2` and an ellipsis, and the id line `maxLines = 1`. The details screen still shows the full title.
**Rule:** CLAUDE.md, UI rules: "A clickable card is `Card(onClick)`" and "Text that can be long in a list has `maxLines` and an ellipsis."

## 11 · Content stretched across the whole tablet or landscape screen

**Generated:** no screen limited its width. In landscape the text fields and buttons were 2400 px wide.
**Why wrong:** L4: content is at most 600 dp wide and centred, so lines stay readable on tablets and in landscape.
**Found by:** the L4 check (`grep widthIn` found nothing), and a landscape screenshot.
**Fix** (commit `e2a9218`): in `Screen`, the full-size `Box` (kept for RTL, entry 5) now centres an inner `Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxSize())`. One place, every screen. We checked the list and details in landscape, in Hebrew.
**Rule:** CLAUDE.md, UI rules: "Content is at most `ContentMaxWidth` (600 dp) wide and centred."

## 12 · No previews at all

**Generated:** not one `@Preview`. Every look had to be checked by running the app on the emulator.
**Why wrong:** L4: every component has `@ThemePreviews` (light, dark, Hebrew, 200% font, 320 dp, tablet), so problems in dark mode, RTL or big fonts show up in Android Studio without running the app.
**Found by:** the L4 check (`grep Preview`).
**Fix** (commit `e2a9218`): the `@ThemePreviews` annotation and `SampleItems` in `Theme.kt`. Previews for `ItemPicture`, `ItemRow`, the list (full and empty), the details, `Field`, and the form (new, and edit with an id error). The Hebrew preview uses `locale = "iw"`, to match our `values-iw` folder.
**Rule:** CLAUDE.md, UI rules: "Every component takes its data as parameters and has a `@ThemePreviews` preview."

## 13 · Screens read Model directly, so they could not be previewed

**Generated:** each Activity's `setContent` built its UI while reading `Model.items` inline, and `ItemForm` called `Model.otherIds(...)` itself (`Ui.kt:107`).
**Why wrong:** L5: screens are stateless, `Content(state, onEvent)`, and the lowest common parent owns the state. A composable that reaches into the `Model` singleton can't get a preview or a test without a filled-in `Model`.
**Found by:** the L5 check, when we tried to write the previews for entry 12.
**Fix** (commit `e2a9218`): `ItemsListContent(items, onEvent)`, `ItemDetailsContent(item, onEvent)` and `ItemFormContent(state, onEvent)`, each with a small sealed `Event` type. The Activity's `setContent` is the route: it reads `Model` and turns each event into a `Model` change or an Intent. `ItemForm` stays the owner of the typed values (`rememberSaveable`). The screen gets `otherIds` from its caller, taken once with `remember` when the form opens. No ViewModel or Navigation (those are lectures 6-7). Typing this also caught a hidden type issue: `Model.otherIds` returned `List<String?>`, which we fixed in `Model`.
**Rule:** CLAUDE.md, Screen and list rules: "Screens are stateless: `XxxContent(state, onEvent)`... The Activity's `setContent` is the route."

## 14 · CLAUDE.md had no class UI and state rules

**Generated:** our CLAUDE.md had general rules only, so nothing stopped the agent from making the mistakes in entries 8-13.
**Why wrong:** L4 and L5 each end with rules for CLAUDE.md, so the agent follows them next time without being told.
**Found by:** comparing our CLAUDE.md with the CLAUDE.md in the L5 class project (start zip, read outside the repo) and the rule slides in L4/L5.
**Fix:** added "UI rules (L4)", "State rules (L5)" and "Screen and list rules (L5)", adapted to our app: Activities as routes, `values-iw`. There are no plurals, because the app shows no counts. At first we also wrote that Loading and Error would wait for A3/A4, because in-memory data cannot load or fail. We changed that, see entry 15.
**Rule:** the three new sections themselves.

## 15 · The list screen had no Loading or Error state

**Generated:** `ItemsListContent(items: List<Item>, ...)` could show only Empty or Content. In entry 14 the agent called Loading and Error "not needed yet", because the data is in memory.
**Why wrong:** L5 (slide 50, take-home T.4): every list screen has Loading, Empty, Error and Content, as one sealed type, so impossible mixes (loading and error at once) can't happen, and each state has its preview. A3/A4 will load from a database, and the screen should already know how to show waiting and failure. Yonatan asked for it.
**Found by:** Yonatan, reading the report of the L4/L5 check.
**Fix** (commit `546a9e6`): `sealed interface ListUiState { Loading; Error(message); Content(items) }`, and `ItemsListContent(state, onEvent)` switches on it with `when`. Loading shows 6 skeleton cards (the size of a row, no text, with a "Loading items…" description for screen readers). Error shows the message and a Try again button that sends `ListEvent.Retry`. Empty is `Content` with an empty list. New strings `loading`, `load_error`, `try_again` are in English and Hebrew. There are four previews, one per state. The route still sends only `Content(Model.items)`, and `Retry` does nothing yet. Both are marked with a `shortcut:` comment until A3/A4.
**Rule:** CLAUDE.md, Screen and list rules: "Every list screen has Loading, Empty, Error and Content states: a sealed `XxxUiState`..."

## 16 · An unused ViewModel library

**Generated:** in round 1 the agent added `lifecycle-viewmodel-compose` to `app/build.gradle.kts` and `libs.versions.toml`, "for later". No code ever used it.
**Why wrong:** ViewModel is lecture 7, and CLAUDE.md says no extra libraries. A grader would ask why it is there, and we would have no answer.
**Found by:** the side reviewer subagent (a fresh agent that checked the repo against the brief and L4/L5).
**Fix:** deleted the dependency and its two lines in `libs.versions.toml`. The build still passes.
**Rule:** CLAUDE.md, Rules: "No extra architecture, libraries or features they did not ask for."

## 17 · The list state held the model's mutable list

**Generated:** the route passed `ListUiState.Content(Model.items)`. `Model.items` is a `SnapshotStateList`, which is a `MutableList`, so the "immutable" state could be changed behind the screen's back.
**Why wrong:** L5 slide 55: "State holds immutable values: List, not MutableList." Our own CLAUDE.md says the same, and the code broke it.
**Found by:** the side reviewer subagent.
**Fix:** `ListUiState.Content(Model.items.toList())`, a read-only copy. Reading the list to copy it still subscribes the screen, so it still redraws when the model changes (checked on the emulator).
**Rule:** CLAUDE.md, Screen and list rules: "State holds immutable values: `List`, not `MutableList`."

## 18 · `Model.update` accepted an id that another item had

**Generated:** `Model.add` ignored a duplicate id (entry 4), but `Model.update` did not. Only the Edit form's disabled Save button stopped a duplicate. A duplicate id would crash the `LazyColumn`, because ids are its keys.
**Why wrong:** a rule about the data belongs in the model, not only in one screen's button, so it holds for any future caller (A3/A4).
**Found by:** the side reviewer subagent.
**Fix:** `update` returns without a change when the new id differs from the old one and another item already has it, plus a unit test (`updateIgnoresAnIdAnotherItemHas`).
**Rule:** CLAUDE.md, Rules: "Ids are unique and required". `Model` enforces it in `add` and `update`.
