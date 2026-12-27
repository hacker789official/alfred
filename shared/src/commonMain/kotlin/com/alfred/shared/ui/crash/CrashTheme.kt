package com.alfred.shared.ui.crash

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.text.font.FontFamily
import com.alfred.shared.settings.ThemePaletteStyle
import com.alfred.shared.ui.theme.DefaultThemeColor
import com.alfred.shared.ui.theme.AlfredShapes
import com.alfred.shared.ui.theme.AlfredTypography
import com.alfred.shared.ui.theme.themeColorScheme

/** The app theme with default values. Recovery must not read settings, because they can be what crashed. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CrashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorScheme: ColorScheme = remember(darkTheme) { crashColorScheme(darkTheme) },
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = remember { MotionScheme.expressive() },
        shapes = AlfredShapes,
        typography = AlfredTypography(LocalLocaleList.current, FontFamily.Default),
        content = content,
    )
}

fun crashColorScheme(darkTheme: Boolean): ColorScheme = themeColorScheme(DefaultThemeColor, darkTheme, ThemePaletteStyle.TONAL_SPOT)
