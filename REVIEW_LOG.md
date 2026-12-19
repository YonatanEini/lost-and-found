# Review log

Real mistakes the coding agent made, how we noticed them, and how we fixed them, in the order they happened. Commit hashes refer to this repository's history.

---

## 1. The "Returned" checkbox touched its label

**The mistake:** In `ItemForm` (`Ui.kt`) the agent put the checkbox and its text in a `Row` with no space between them. Because the `Checkbox` has `onCheckedChange = null` (the whole row is the touch target), it also loses its built-in padding, so the box and the word "Returned" were glued together.

**How we noticed:** On the emulator, with the font at 200%, we looked at the Edit screen screenshot. The text started right at the edge of the box.

**The fix** (commit `c1f0c83`): one line, `horizontalArrangement = Arrangement.spacedBy(Spacing)` on the row, the same spacing as everywhere else.

---

## 2. A blank details screen after Android killed the app

**The mistake:** The details and edit screens look up the item with `Model.find(id)` and draw nothing when it is `null`. The agent did not think about what happens when Android kills the app in the background: the Activity comes back, but the in-memory `Model` is empty, so the user got a screen with only a title and a back arrow.

**How we noticed:** We tested it on purpose: opened an item's details, pressed Home, ran `adb shell am kill com.example.lostandfound`, and opened the app again. The details screen was empty.

**The fix** (commit `e81a22c`): when the item is not found, close the screen with `LaunchedEffect(Unit) { finish() }`. This fix was wrong, see entry 3.

---

## 3. The fix for entry 2 broke editing the id

**The mistake:** After the fix above, changing an item's id in Edit and pressing Save did not go back to the updated details screen. It went straight to the list. The reason: `Model.update` changes the id at once, so the details screen recomposes with the old id, finds nothing, and closes itself before the Edit result (with the new id) arrives. Before the fix, it just showed nothing for a moment and then the new id.

**How we noticed:** While checking the demo recording frame by frame. After Save, the video showed the list instead of the details, and the next "back" left the app. The unit tests passed, because the bug is in the order of Android events, not in the model.

**The fix** (commit `9b8c86b`): do not close the screen from inside the composition. Instead, check once in `onCreate`: `if (Model.items.isEmpty()) { finish(); return }`. If a details or edit screen is created and the model is empty, the app was killed, because you can only open these screens for an existing item. We re-tested both cases on the emulator: editing the id keeps the updated details open, and after `am kill` the app shows the list.

**Lesson:** after a fix, test again the flows it touches, not only the bug it fixes. We added this to CLAUDE.md.

---

## 4. Save tapped twice could add the same item twice

**The mistake:** `Model.add` added any item it got. The Save button is disabled when the id is taken, but a very fast double tap can run `onClick` twice before the screen redraws. Two items with the same id would also crash the list, because the id is the `LazyColumn` key.

**How we noticed:** Reviewing `NewItemActivity` line by line, we asked "what if Save runs twice?". We tried a double tap with `adb shell input tap` and could not reproduce it (adb taps are too slow), so this one was found by reading the code, not by seeing a crash.

**The fix** (commit `c441e11`): `Model.add` ignores an item whose id already exists, plus a unit test (`addIgnoresDuplicateId`).

---

## 5. In Hebrew, the "no items" message stayed on the left

**The mistake:** After adding the Hebrew translation (`values-iw/strings.xml`), almost everything flipped right-to-left by itself: the top bar title, the back arrow, the list rows, the checkbox rows and the + button. But the empty-list message "אין פריטים עדיין..." was stuck at the left edge. The reason: Material 3's `Scaffold` places its body at x = 0 without mirroring it for RTL. The other screens didn't show the problem only because their content is full width (a `fillMaxWidth` button or text field stretches the column). The message is narrower than the screen, so it stayed on the left. The agent wrote `Screen` in English and never checked it in RTL.

**How we noticed:** We set the app's language to Hebrew on the emulator (`adb shell cmd locale set-app-locales com.example.lostandfound --locales iw-IL`) and took a screenshot of the empty list. In the UI dump, the text bounds started at x=42 instead of ending at the right edge.

**The fix** (commit `cb85a42`): in `Screen` (`Ui.kt`), the Scaffold body is now `Box(Modifier.fillMaxSize()) { content(padding) }`. A `Box` places its children at the start, which is the right side in Hebrew. The fix is in one place, so future screens get it too. We checked again in Hebrew (the text now ends at the right edge) and in English (still on the left).

---

## 6. "This ID already belongs to another item" right after saving a new item

**The mistake:** In `ItemForm` the id check was `Model.isIdTaken(id, item?.id)`, read from the live model on every redraw. When you press Save on a new item, `Model.add` puts it in the list, and the form redraws once more while the screen closes. Now it finds its own id in the model and shows the red error for a moment. Same for the disabled Save button.

**How we noticed:** John watched the Hebrew demo video and saw the error after adding the second item. We went through the recording frame by frame: the frame right after Save on item "Keys" (id 18) showed the red error under the id field, and the next frame was the list.

**The fix** (commit `c10809a`): the form reads the ids of the *other* items once, when it opens: `val otherIds = remember { Model.otherIds(item?.id) }`, and checks `id.trim() in otherIds`. After Save the new item is in the model, but not in that list, so no error. `Model.isIdTaken` became `Model.otherIds`, with an updated unit test. A tester subagent then recorded the moment of Save for several items and the error did not appear in any frame.

---

## 7. The + button covered the last row's "returned" checkbox

**The mistake:** The list used only the Scaffold padding: `LazyColumn(contentPadding = padding)`. The floating + button sits on top of the list, so once there are enough items, the last row cannot scroll above it. In Hebrew (RTL) the button is bottom-left, exactly where the row's checkbox is. Tapping the checkbox opened "New item" instead of changing the status.

**How we noticed:** John reported "checking returned didn't update the UI". We could not reproduce that on the first rows (each toggle updated at once, also checked with `uiautomator`). The tester subagent then filled the list with 9+ items and found that the last checkbox could not be tapped at all, in portrait, landscape and at 200% font. This is the case where checking "returned" does nothing visible to the item, so we think it is what John saw.

**The fix** (commit `95f60d9`): extra bottom padding for the list, the size of the button and its margin: `bottom = padding.calculateBottomPadding() + 56.dp + Spacing * 2`. The tester re-checked that the last checkbox is above the button and toggles, in all four cases.
