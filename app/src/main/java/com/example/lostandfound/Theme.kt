package com.example.lostandfound

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The spacing scale. Screens read it as MaterialTheme.spacing.l, never as 16.dp.
@Immutable
data class Spacing(
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current

// Sizes of things (not gaps), so dp literals are allowed here.
val ContentMaxWidth = 600.dp // on tablets and in landscape, content is at most this wide and centred
val PictureSize = 56.dp
val FabSize = 56.dp // the Material 3 floating action button

// The app theme: light or dark colours from the system setting, plus the spacing scale.
@Composable
fun LostFoundTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialTheme(
            colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
            content = content,
        )
    }
}

// One annotation, six previews: every component is checked in all of them.
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(name = "Hebrew", showBackground = true, locale = "iw") // "iw" matches res/values-iw
@Preview(name = "Font 200%", showBackground = true, fontScale = 2f)
@Preview(name = "Small phone", showBackground = true, widthDp = 320)
@Preview(name = "Tablet", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
annotation class ThemePreviews

// Fixed data for previews only. What the user typed is data, so it is not translated.
val SampleItems = listOf(
    Item("Brown wallet with a long name that does not fit on one line", "42", "050-1234567", "Library"),
    Item("Keys", "7", "052-7654321", "Cafeteria", returned = true),
)
