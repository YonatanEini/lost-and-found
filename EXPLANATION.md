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
  - `update(oldId, item)` - מחפש לפי ה-id **הישן**, כי בעריכה ה-id עצמו יכול להשתנות. מחליף את הפריט באותו מקום ברשימה. אם לא נמצא (`index == -1`), לא עושה כלום.
  - `delete(id)` - מוחק את הפריט.
  - `otherIds(ownId)` - רשימת ה-ids של כל הפריטים **האחרים**. ב"פריט חדש" `ownId` הוא `null`, אז כל ה-ids נחשבים; בעריכה מוציאים את ה-id המקורי של הפריט, כך שהשארת אותו id לא נחשבת כפילות.
- ההערה `shortcut:` מסמנת שזה זמני: במטלות 3-4 יבוא מסד נתונים אמיתי.

## Ui.kt - רכיבים משותפים

- `Spacing = 16.dp`, `PictureSize = 56.dp` - ריווח אחד וגודל תמונה אחד לכל האפליקציה, כדי שהכל יהיה עקבי ולא יהיו מספרים מפוזרים בקוד.
- `Screen(title, onBack, floatingActionButton, content)` - המסגרת של כל מסך: `MaterialTheme`, `Scaffold` ו-`TopAppBar` עם כותרת. אם `onBack` לא `null`, מוצג חץ חזרה. החץ הוא `Icons.AutoMirrored.Filled.ArrowBack`, שמתהפך לבד בשפות מימין לשמאל. `@OptIn(ExperimentalMaterial3Api::class)` נדרש כי `TopAppBar` עדיין מסומן ניסיוני ב-Material 3. ה-`content` מקבל `PaddingValues` כדי שהתוכן לא יוסתר מתחת לסרגל העליון. את התוכן עוטפים ב-`Box(Modifier.fillMaxSize())`: ה-`Scaffold` של Material 3 מניח את התוכן בקצה השמאלי גם בעברית, ו-`Box` מניח את הילדים שלו ב-start, שהוא הצד הימני בעברית (REVIEW_LOG #5).
- `ItemPicture` - התמונה הסטטית האחת (`R.drawable.item_picture`), צבועה בצבע `primary` של ה-Theme. `contentDescription = null` כי היא קישוטית: הכותרת שלידה כבר אומרת מה הפריט (קורא מסך לא יקריא אותה).
- `ItemForm(item, onSave, modifier, onDelete)` - הטופס של "פריט חדש" (`item = null`) ושל "עריכה" (הפריט, ועוד כפתור מחיקה כש-`onDelete` לא `null`). טופס אחד במקום שניים.
  - חמשת המשתנים עם `rememberSaveable { mutableStateOf(...) }` - הערך ההתחלתי מהפריט (או ריק), ונשמר בסיבוב מסך.
  - `otherIds = remember { Model.otherIds(item?.id) }` - את ה-ids של הפריטים האחרים קוראים **פעם אחת**, כשהטופס נפתח. למה? אחרי Save הפריט החדש כבר נמצא ב-Model, והטופס מצטייר עוד פעם לפני שהמסך נסגר. אם היינו בודקים מול ה-Model החי, הטופס היה מוצא את ה-id של עצמו ומציג לרגע "המזהה כבר שייך לפריט אחר" (REVIEW_LOG #6). `remember` מספיק כאן (לא `rememberSaveable`): אחרי סיבוב הרשימה פשוט נקראת שוב, וזה עדיין לפני ה-Save.
  - `idTaken = id.trim() in otherIds`, ו-`canSave` מחושבים מחדש בכל ציור. Save מושבת (`enabled = canSave`) כשהכותרת או ה-id ריקים או כשה-id תפוס. אין צורך ב-if ידני: משנים State והכפתור מתעדכן לבד.
  - `Column` עם `verticalScroll` - כדי שבגופן 200% או במצב שוכב אפשר לגלול ושום דבר לא נחתך.
  - `OutlinedTextField` לכל שדה. ב-id: `isError = idTaken`, וטקסט העזרה מתחלף ל"ה-id תפוס". בטלפון: מקלדת טלפון (`KeyboardType.Phone`).
  - שורת "הוחזר": כל ה-`Row` הוא `toggleable` עם `Role.Checkbox`, כך שגם לחיצה על הטקסט מסמנת, וקורא מסך מבין שזו תיבת סימון. לכן ל-`Checkbox` עצמו יש `onCheckedChange = null`. `spacedBy(Spacing)` שם רווח בין התיבה לטקסט (REVIEW_LOG #1).
  - Save קורא ל-`onSave` עם `Item` חדש, אחרי `trim()` (מוריד רווחים מיותרים בהתחלה ובסוף).
  - כפתור המחיקה בצבע `colorScheme.error` מה-Theme, לא צבע קשיח.

## ItemsListActivity.kt - רשימת הפריטים (מסך הפתיחה)

- מוגדר ב-Manifest כ-`LAUNCHER`.
- `Screen` עם `onBack = null` (אין לאן לחזור) וכפתור `+` (`FloatingActionButton`) שפותח את `NewItemActivity` עם `Intent`.
- אם הרשימה ריקה מוצגת הודעה "No items yet".
- `LazyColumn` עם `items(Model.items, key = { it.id })` - ה-key עוזר ל-Compose לדעת איזו שורה היא איזו כשמשהו משתנה.
- `contentPadding` של הרשימה: למעלה ולמטה הריווח של ה-Scaffold, ולמטה עוד `56.dp + Spacing * 2` (גובה כפתור ה-+ והשוליים שלו). בלי זה, כשיש הרבה פריטים, הכפתור מסתיר את ה-Checkbox של השורה האחרונה, ולחיצה עליו פותחת "פריט חדש" במקום לסמן (REVIEW_LOG #7).
- סימון ה-Checkbox: `Model.update(item.id, item.copy(returned = it))` - מחליפים את הפריט בעותק, הרשימה משתנה, והשורה מצטיירת מחדש לבד.
- לחיצה על שורה: `Intent` ל-`ItemDetailsActivity` עם `putExtra(EXTRA_ID, item.id)`.
- `ItemRow` הוא Stateless: מקבל פריט ושתי פונקציות (lambda), ומדווח על לחיצות. ה-State נשאר במודל (State hoisting). `Modifier.weight(1f)` נותן לטקסט את כל הרוחב הפנוי, כך שכותרת ארוכה או גופן גדול נשברים לשורה חדשה ולא דוחפים את ה-Checkbox החוצה. ל-Checkbox יש `contentDescription` לקורא מסך.

## NewItemActivity.kt - פריט חדש

- `ItemForm(item = null, ...)`. ב-Save: `Model.add(it)` ואז `finish()` - חוזרים לרשימה, והיא כבר מציגה את הפריט כי היא קוראת מה-Model.

## ItemDetailsActivity.kt - פרטי פריט

- בתחילת `onCreate`: אם `Model.items` ריק, סוגרים את המסך. זה קורה רק אם Android הרג את האפליקציה ברקע (המודל בזיכרון נמחק). בלי זה הוצג מסך ריק (REVIEW_LOG #2, #3).
- `var id by rememberSaveable { ... }` - ה-id נשמר ב-State ולא נקרא רק מה-Intent, כי אחרי עריכה ה-id יכול להשתנות, והוא צריך לשרוד סיבוב.
- `rememberLauncherForActivityResult(StartActivityForResult())` - פותחים את העריכה ומקבלים תשובה:
  - אחרי Save, העריכה מחזירה את ה-id החדש, ואנחנו מעדכנים את `id`, והמסך מציג את הפריט המעודכן.
  - אחרי Delete היא מחזירה בלי id, ואז `finish()` חוזר לרשימה.
- `Model.find(id)?.let { ... }` - לרגע קצר אחרי שינוי id או מחיקה התוצאה היא `null` (עד שהתשובה מהעריכה מגיעה), ואז פשוט לא מציירים כלום.
- `ItemDetails` מציג תמונה, כותרת, `Field` (תווית מעל ערך) לכל שדה, סטטוס החזרה וכפתור Edit. גם כאן יש גלילה בשביל גופן 200%.

## EditItemActivity.kt - עריכה

- אותה בדיקה של מודל ריק ב-`onCreate`.
- `oldId` מה-Intent: ה-id שהיה לפריט כשהמסך נפתח. הוא נשאר נכון עד ה-Save, גם אחרי סיבוב.
- `ItemForm(item, ...)` עם הערכים הקיימים.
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

- `ModelTest.kt` - חמש בדיקות JUnit: עדכון שמשנה id, סימון "הוחזר", מחיקה, התעלמות מ-id כפול ב-`add`, ו-`otherIds`. `@Before` מנקה את הרשימה לפני כל בדיקה, כי `Model` הוא אובייקט יחיד שמשותף לכל הבדיקות.
- להריץ: `gradlew.bat assembleDebug test`.

## שאלות שכדאי להתכונן אליהן

- **למה `object` ולא ViewModel?** הנתונים צריכים להיות משותפים לארבעה Activities. ViewModel שייך ל-Activity אחד. אובייקט יחיד הוא המודל בזיכרון שהמטלה ביקשה.
- **איך הרשימה מתעדכנת אחרי עריכה?** היא קוראת מ-`mutableStateListOf`. כל שינוי ברשימה גורם לציור מחדש של מי שקורא ממנה.
- **מה קורה בסיבוב באמצע הקלדה?** הטקסט ב-`rememberSaveable`, אז הוא נשמר. ה-Activity נבנה מחדש, ה-Model לא.
- **איך עובד ה-RTL?** שפת הטלפון עברית, אז נבחר `values-iw/strings.xml` והפריסה מתהפכת. משתמשים ב-start/end ובאייקון AutoMirrored. ה-`Box` ב-`Screen` מתקן את ה-Scaffold.
- **איך עריכת id עובדת?** עדכון לפי ה-id הישן, ומסך הפרטים מקבל את ה-id החדש דרך Activity Result.
