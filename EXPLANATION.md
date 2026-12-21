# הסבר הקוד - Lost & Found (מטלה 2)

מסמך קצר שעובר על כל קובץ, כדי שתוכלו להסביר כל שורה בבדיקה בלי הסוכן.

## התמונה הכללית

- ארבעה מסכים, כל מסך הוא `Activity` נפרד. עוברים ביניהם עם `Intent`, ומעבירים רק את ה-id של הפריט (`EXTRA_ID`).
- ה"מסד נתונים" הוא `Model`: אובייקט יחיד (`object`, כלומר Singleton) שמחזיק רשימה בזיכרון. כשהאפליקציה נסגרת הנתונים נעלמים, כמו שהמטלה ביקשה.
- הרשימה היא `mutableStateListOf`, כלומר State של Compose. כל מסך שקורא ממנה מצטייר מחדש לבד כשהיא משתנה. אף פעם לא מעדכנים UI ידנית, רק משנים את הנתונים (UI דקלרטיבי).
- סיבוב מסך: ה-`Model` לא נהרס בסיבוב (הוא חי כל עוד התהליך חי), ושדות הטופס נשמרים עם `rememberSaveable`.

## Model.kt

- `const val EXTRA_ID = "id"` - שם המפתח של ה-id ב-Intent. קבוע אחד, כדי שלא תהיה שגיאת כתיב בין המסכים.
- `data class Item(...)` - פריט: כותרת, id, טלפון, מיקום, והאם הוחזר (`returned`, ברירת מחדל `false`). כל השדות `val`, כלומר הפריט לא משתנה. כדי לשנות יוצרים עותק עם `copy(...)` ומחליפים אותו ברשימה. ככה Compose מזהה את השינוי.
- `object Model` - המודל היחיד באפליקציה.
  - `items` - הרשימה עצמה, `mutableStateListOf<Item>()`.
  - `find(id)` - מחזיר את הפריט עם ה-id, או `null`.
  - `add(item)` - מוסיף, אבל רק אם ה-id לא קיים כבר (הגנה מלחיצה כפולה על Save, ראו REVIEW_LOG #4). ה-id חייב להיות ייחודי, כי הוא ה-key של ה-`LazyColumn`.
  - `update(oldId, item)` - מחפש לפי ה-id **הישן**, כי בעריכה ה-id עצמו יכול להשתנות. מחליף את הפריט באותו מקום ברשימה. אם לא נמצא (`index == -1`), לא עושה כלום. אם ה-id החדש שונה מהישן וכבר שייך לפריט אחר, גם לא עושה כלום: ה-id הוא ה-key של הרשימה, אז המודל עצמו שומר שהוא ייחודי, לא רק הכפתור בטופס (REVIEW_LOG #18).
  - `delete(id)` - מוחק את הפריט.
  - `otherIds(ownId)` - רשימת ה-ids של כל הפריטים **האחרים**. ב"פריט חדש" `ownId` הוא `null`, אז כל ה-ids נחשבים; בעריכה מוציאים את ה-id המקורי של הפריט, כך שהשארת אותו id לא נחשבת כפילות.
- ההערה `shortcut:` מסמנת שזה זמני: במטלות 3-4 יבוא מסד נתונים אמיתי.

## Theme.kt - ה-Theme, הריווח וה-Previews (לפי הרצאה 4)

- `Spacing` - סולם ריווח: `xs` 4, `s` 8, `m` 12, `l` 16, `xl` 24, `xxl` 32 (ב-dp). `@Immutable` אומר ל-Compose שהוא לא משתנה.
- `LocalSpacing = staticCompositionLocalOf { Spacing() }` - CompositionLocal: ערך שעובר לכל העץ בלי להעביר אותו כפרמטר. `static` כי הוא אף פעם לא משתנה בזמן ריצה, אז הקריאה שלו זולה.
- `MaterialTheme.spacing` - getter שמחזיר את `LocalSpacing.current`, כך שבקוד כותבים `MaterialTheme.spacing.l` בדיוק כמו `MaterialTheme.colorScheme`. אסור להמציא `16.dp` לריווח.
- `ContentMaxWidth = 600.dp`, `PictureSize = 56.dp`, `FabSize = 56.dp` - גדלים של דברים (לא רווחים), ולכן מותר להם להיות מספר dp, אבל רק כאן.
- `LostFoundTheme` - ה-Theme של האפליקציה: `CompositionLocalProvider(LocalSpacing provides Spacing())` מסביב ל-`MaterialTheme`, עם `darkColorScheme()` או `lightColorScheme()` לפי `isSystemInDarkTheme()`. כך האפליקציה עוברת למצב כהה כשהטלפון במצב כהה.
- `@ThemePreviews` - אנוטציה אחת שמחזיקה שש `@Preview`: בהיר, כהה, עברית (`locale = "iw"`, כמו התיקייה `values-iw`), גופן 200%, טלפון קטן (320dp) וטאבלט. כל רכיב מקבל אותה, ו-Android Studio מצייר אותו בכל השישה בלי להריץ את האפליקציה.
- `SampleItems` - שני פריטים קבועים רק בשביל ה-Previews (אחד עם כותרת ארוכה, לבדוק חיתוך).

## Ui.kt - רכיבים משותפים

- `Screen(title, onBack, floatingActionButton, content)` - המסגרת של כל מסך: `LostFoundTheme`, `Scaffold` ו-`TopAppBar` עם כותרת. אם `onBack` לא `null`, מוצג חץ חזרה. החץ הוא `Icons.AutoMirrored.Filled.ArrowBack`, שמתהפך לבד בשפות מימין לשמאל. `@OptIn(ExperimentalMaterial3Api::class)` נדרש כי `TopAppBar` עדיין מסומן ניסיוני ב-Material 3. ה-`content` מקבל `PaddingValues` כדי שהתוכן לא יוסתר מתחת לסרגל העליון. את התוכן עוטפים ב-`Box(Modifier.fillMaxSize())`: ה-`Scaffold` של Material 3 מניח את התוכן בקצה השמאלי גם בעברית, ו-`Box` מניח את הילדים שלו ב-start, שהוא הצד הימני בעברית (REVIEW_LOG #5). בתוכו `Box` נוסף עם `widthIn(max = ContentMaxWidth)`, ממורכז (`Alignment.TopCenter`): בטאבלט או במצב שוכב התוכן לא רחב מ-600dp (REVIEW_LOG #11). לכותרת יש `maxLines = 1` עם שלוש נקודות.
- `ItemPicture` - התמונה הסטטית האחת (`R.drawable.item_picture`), צבועה בצבע `primary` של ה-Theme. `contentDescription = null` כי היא קישוטית: הכותרת שלידה כבר אומרת מה הפריט (קורא מסך לא יקריא אותה).
- הטופס של "פריט חדש" ושל "עריכה" בנוי בשני חלקים, לפי הרצאה 5 (Route + Content):
- `FormState(draft, idTaken, canDelete)` - מה שהטופס מציג: `draft` הוא `Item` עם מה שהוקלד עד עכשיו. `canSave` מחושב ממנו: כותרת ו-id לא ריקים וה-id לא תפוס.
- `FormEvent` - `sealed interface` עם שלושה אירועים: `Change(draft)` (שדה השתנה), `Save`, `Delete`. `sealed` אומר שאין אירועים אחרים, וה-`when` חייב לטפל בכולם.
- `ItemForm(item, otherIds, onSave, modifier, onDelete)` - ה-Route של הטופס: **הוא** מחזיק את ה-State.
  - חמשת המשתנים עם `rememberSaveable { mutableStateOf(...) }` - הערך ההתחלתי מהפריט (או ריק), ונשמר בסיבוב מסך. שומרים מחרוזות ו-Boolean, לא אובייקט, כי `rememberSaveable` שומר רק מה שנכנס ל-Bundle.
  - `otherIds` מגיע מבחוץ: ה-Activity קורא `remember { Model.otherIds(...) }` **פעם אחת** כשהמסך נפתח. למה? אחרי Save הפריט החדש כבר נמצא ב-Model, והטופס מצטייר עוד פעם לפני שהמסך נסגר. אם היינו בודקים מול ה-Model החי, הטופס היה מוצא את ה-id של עצמו ומציג לרגע "המזהה כבר שייך לפריט אחר" (REVIEW_LOG #6). וגם: רכיב שקורא ישר מ-`Model` אי אפשר להציג ב-Preview (REVIEW_LOG #13).
  - הוא מעביר ל-`ItemFormContent` את ה-`FormState`, ובכל אירוע: `Change` מעתיק את הערכים החדשים למשתנים, `Save` קורא ל-`onSave` עם `Item` אחרי `trim()`, `Delete` קורא ל-`onDelete`.
- `ItemFormContent(state, onEvent)` - הטופס עצמו, Stateless: מציג את ה-state ומדווח על כל שינוי כאירוע, למשל `onEvent(FormEvent.Change(draft.copy(title = it)))`. אין בו `remember` של נתונים, ולכן אפשר להציג אותו ב-Preview עם כל state שרוצים.
  - Save מושבת (`enabled = state.canSave`). אין צורך ב-if ידני: משנים State והכפתור מתעדכן לבד. כפתור המחיקה מוצג רק כש-`canDelete`.
  - `Column` עם `verticalScroll` - כדי שבגופן 200% או במצב שוכב אפשר לגלול ושום דבר לא נחתך.
  - `OutlinedTextField` לכל שדה. ב-id: `isError = idTaken`, וטקסט העזרה מתחלף ל"ה-id תפוס". בטלפון: מקלדת טלפון (`KeyboardType.Phone`).
  - שורת "הוחזר": כל ה-`Row` הוא `toggleable` עם `Role.Checkbox`, כך שגם לחיצה על הטקסט מסמנת, וקורא מסך מבין שזו תיבת סימון. לכן ל-`Checkbox` עצמו יש `onCheckedChange = null`. `spacedBy(spacing.l)` שם רווח בין התיבה לטקסט (REVIEW_LOG #1).
  - כפתור המחיקה בצבע `colorScheme.error` מה-Theme, לא צבע קשיח.
- בסוף הקובץ: Previews עם `@ThemePreviews` לתמונה, לטופס חדש ולטופס עריכה עם שגיאת id.

## ItemsListActivity.kt - רשימת הפריטים (מסך הפתיחה)

- מוגדר ב-Manifest כ-`LAUNCHER`.
- `ListEvent` - שלושה אירועים: `Add`, `Open(id)`, `SetReturned(id, returned)`. מעבירים id, לא את הפריט.
- ה-Route הוא ה-`setContent` של ה-Activity: הוא קורא את `Model.items` ומעביר אותם ל-`ItemsListContent`, ומתרגם כל אירוע לפעולה: `Add` פותח `NewItemActivity` עם `Intent`, `Open` פותח `ItemDetailsActivity` עם `putExtra(EXTRA_ID, id)`, ו-`SetReturned` עושה `Model.update(it.id, it.copy(returned = ...))` - מחליפים את הפריט בעותק, הרשימה משתנה, והשורה מצטיירת מחדש לבד.
- `ItemsListContent(items, onEvent)` - המסך עצמו, Stateless: `Screen` עם `onBack = null` (אין לאן לחזור) וכפתור `+` (`FloatingActionButton`).
- `ListUiState` - `sealed interface` עם שלושה מצבים: `Loading`, `Error(message)` ו-`Content(items)`. סוג אחד במקום `isLoading` + `error` + רשימה, כך שאי אפשר להגיע למצב חסר משמעות (טוען וגם שגיאה). ה-`when` במסך חייב לטפל בכל מצב.
- מצבים במסך: `Loading` - שישה כרטיסי שלד (`LoadingList`) בגודל של שורה, בלי טקסט, עם תיאור "טוען פריטים…" לקורא מסך. `Error` - הודעת השגיאה בצבע `colorScheme.error` וכפתור "נסו שוב" ששולח `ListEvent.Retry`. `Content` עם רשימה ריקה - ההודעה "No items yet" (זה מצב Empty). `Content` עם פריטים - הכרטיסים (`ItemList`).
- ה-Route שולח היום תמיד `Content(Model.items.toList())` (`toList()` נותן עותק לקריאה בלבד, כי State מחזיק `List` ולא `MutableList`, REVIEW_LOG #17), ו-`Retry` לא עושה כלום: נתונים בזיכרון מוכנים מיד ולא נכשלים. ההערה `shortcut:` מסמנת שבמטלות 3-4, עם מסד נתונים, ה-Route ישלח `Loading` ו-`Error`.
- `LazyColumn` עם `items(items, key = { it.id })` - ה-key עוזר ל-Compose לדעת איזו שורה היא איזו כשמשהו משתנה. הכרטיסים עם רווח `spacing.s` ביניהם.
- `contentPadding` של הרשימה: ריווח בצדדים (`start`/`end`), למעלה הריווח של ה-Scaffold, ולמטה עוד `FabSize + spacing.l * 2` (גובה כפתור ה-+ והשוליים שלו). בלי זה, כשיש הרבה פריטים, הכפתור מסתיר את ה-Checkbox של השורה האחרונה (REVIEW_LOG #7).
- `ItemRow` הוא Stateless: מקבל פריט ושתי פונקציות (lambda), ומדווח על לחיצות. הוא `Card(onClick)`, כך שכל הכרטיס הוא אזור לחיצה אחד (REVIEW_LOG #10). לכותרת `maxLines = 2` ולשורת ה-id `maxLines = 1`, עם שלוש נקודות (`TextOverflow.Ellipsis`), כדי שכותרת ארוכה מאוד לא תמתח את הכרטיס. `Modifier.weight(1f)` נותן לטקסט את כל הרוחב הפנוי, כך שכותרת ארוכה או גופן גדול נשברים לשורה חדשה ולא דוחפים את ה-Checkbox החוצה. ל-Checkbox יש `contentDescription` לקורא מסך.
- בסוף הקובץ: Previews לשורה ולכל מצב: רשימה מלאה, ריקה, טוען ושגיאה.

## NewItemActivity.kt - פריט חדש

- `otherIds = remember { Model.otherIds(null) }` - כל ה-ids הקיימים, פעם אחת כשהמסך נפתח. `ItemForm(item = null, otherIds, ...)`. ב-Save: `Model.add(it)` ואז `finish()` - חוזרים לרשימה, והיא כבר מציגה את הפריט כי היא קוראת מה-Model.

## ItemDetailsActivity.kt - פרטי פריט

- בתחילת `onCreate`: אם `Model.items` ריק, סוגרים את המסך. זה קורה רק אם Android הרג את האפליקציה ברקע (המודל בזיכרון נמחק). בלי זה הוצג מסך ריק (REVIEW_LOG #2, #3).
- `var id by rememberSaveable { ... }` - ה-id נשמר ב-State ולא נקרא רק מה-Intent, כי אחרי עריכה ה-id יכול להשתנות, והוא צריך לשרוד סיבוב.
- `rememberLauncherForActivityResult(StartActivityForResult())` - פותחים את העריכה ומקבלים תשובה:
  - אחרי Save, העריכה מחזירה את ה-id החדש, ואנחנו מעדכנים את `id`, והמסך מציג את הפריט המעודכן.
  - אחרי Delete היא מחזירה בלי id, ואז `finish()` חוזר לרשימה.
- `DetailsEvent` - `Back` ו-`Edit`. ה-Route (ה-`setContent`) מתרגם: `Back` הוא `finish()`, `Edit` פותח את העריכה עם ה-id.
- `ItemDetailsContent(Model.find(id), ...)` - `find` הוא חיפוש של פריט אחד לפי id, לא סינון או מיון של רשימה. הוא חייב לרוץ בכל ציור כי הפריט יכול להשתנות. לרגע קצר אחרי שינוי id או מחיקה התוצאה היא `null` (עד שהתשובה מהעריכה מגיעה), ואז פשוט לא מציירים כלום (`return@Screen`).
- `ItemDetailsContent` מציג תמונה, כותרת מלאה (בלי `maxLines`, כאן רואים את כל הטקסט), `Field` (תווית מעל ערך) לכל שדה, סטטוס החזרה וכפתור Edit. גם כאן יש גלילה בשביל גופן 200%. Previews לפרטים ול-`Field`.

## EditItemActivity.kt - עריכה

- אותה בדיקה של מודל ריק ב-`onCreate`.
- `oldId` מה-Intent: ה-id שהיה לפריט כשהמסך נפתח. הוא נשאר נכון עד ה-Save, גם אחרי סיבוב.
- `otherIds = remember { Model.otherIds(oldId) }` - כל ה-ids חוץ מזה של הפריט, פעם אחת כשהמסך נפתח. `ItemForm(item, otherIds, ...)` עם הערכים הקיימים.
- Save: `Model.update(oldId, it)`, ואז `setResult(RESULT_OK, Intent().putExtra(EXTRA_ID, it.id))` כדי שמסך הפרטים יידע את ה-id החדש, ואז `finish()`.
- Delete: `Model.delete(oldId)`, `setResult(RESULT_OK)` בלי id (הסימן שהפריט נמחק), ו-`finish()`.

## משאבים ו-Manifest

- `res/values/strings.xml` (אנגלית) ו-`res/values-iw/strings.xml` (עברית) - כל הטקסטים במסך, עם אותם מפתחות בשני הקבצים. Android בוחר את הקובץ לפי שפת הטלפון (`iw` הוא הקוד הישן של עברית, וזה מה ש-Android מחפש). אין טקסט קשיח בקוד (`stringResource(R.string...)`). `id_label` הוא `ID: %1$s`, ו-`stringResource(R.string.id_label, item.id)` משבץ בו את ה-id.
- `res/drawable/item_picture.xml` - התמונה הסטטית (Vector, אייקון "inventory_2" של Material). זה XML של תמונה, לא Layout. אין באפליקציה אף Layout ב-XML.
- `AndroidManifest.xml` - ארבעת ה-Activities, `supportsRtl="true"`, ו-Theme מובנה בלי ActionBar (הסרגל העליון הוא של Compose).

## עברית ו-RTL (מימין לשמאל)

- בקוד עצמו לא היה צריך לשנות כמעט כלום. כשהשפה עברית, Compose הופך את כיוון הפריסה (`LayoutDirection.Rtl`) לבד: `Row` מסדר מימין לשמאל, `start` הוא ימין, טקסט מיושר לימין, וכפתור ה-+ עובר לשמאל.
- לכן בקוד אין `left` או `right`, רק `start` ו-`end` (ברירת המחדל של `Row`, `Column` ו-`padding`).
- חץ החזרה הוא `Icons.AutoMirrored`, ולכן בעברית הוא מצביע ימינה.
- `android:supportsRtl="true"` ב-Manifest מאפשר את כל זה.
- השינוי היחיד בקוד: ה-`Box` ב-`Screen` (ראו למעלה).
- טקסט באנגלית או מספרים בתוך מסך עברי (למשל טלפון או כותרת באנגלית) מוצגים נכון, כי Android מטפל בטקסט דו-כיווני.

## בדיקות

- `ModelTest.kt` - שש בדיקות JUnit: עדכון שמשנה id, סימון "הוחזר", מחיקה, התעלמות מ-id כפול ב-`add` וב-`update`, ו-`otherIds`. `@Before` מנקה את הרשימה לפני כל בדיקה, כי `Model` הוא אובייקט יחיד שמשותף לכל הבדיקות.
- להריץ: `gradlew.bat assembleDebug test`.

## שאלות שכדאי להתכונן אליהן

- **למה `object` ולא ViewModel?** הנתונים צריכים להיות משותפים לארבעה Activities. ViewModel שייך ל-Activity אחד. אובייקט יחיד הוא המודל בזיכרון שהמטלה ביקשה.
- **איך הרשימה מתעדכנת אחרי עריכה?** היא קוראת מ-`mutableStateListOf`. כל שינוי ברשימה גורם לציור מחדש של מי שקורא ממנה.
- **מה קורה בסיבוב באמצע הקלדה?** הטקסט ב-`rememberSaveable`, אז הוא נשמר. ה-Activity נבנה מחדש, ה-Model לא.
- **איך עובד ה-RTL?** שפת הטלפון עברית, אז נבחר `values-iw/strings.xml` והפריסה מתהפכת. משתמשים ב-start/end ובאייקון AutoMirrored. ה-`Box` ב-`Screen` מתקן את ה-Scaffold.
- **מה זה Route ו-Content?** ה-Content (למשל `ItemsListContent`) מקבל רק ערכים ופונקציה אחת `onEvent`, ולכן אפשר להציג אותו ב-Preview. ה-Route מחזיק את ה-State ומחליט מה לעשות בכל אירוע. אצלנו ה-Route הוא ה-`setContent` של כל Activity (ובטופס: `ItemForm`). ViewModel ו-Navigation יגיעו בהרצאות 6-7.
- **למה `MaterialTheme.spacing` ולא `16.dp`?** כל הרווחים מסולם אחד, במקום אחד. אם רוצים לשנות, משנים ב-`Theme.kt` וכל האפליקציה מתעדכנת.
- **למה יש Loading ו-Error אם הנתונים בזיכרון?** כך לימדו בהרצאה 5: לכל מסך רשימה ארבעה מצבים. היום ה-Route שולח רק `Content`, אבל המסך כבר יודע להציג טעינה ושגיאה, ורואים אותם ב-Previews. במטלות 3-4, עם מסד נתונים, רק ה-Route ישתנה.
- **איך עריכת id עובדת?** עדכון לפי ה-id הישן, ומסך הפרטים מקבל את ה-id החדש דרך Activity Result.
