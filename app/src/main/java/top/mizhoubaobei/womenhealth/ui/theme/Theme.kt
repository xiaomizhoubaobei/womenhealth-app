package top.mizhoubaobei.womenhealth.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGlowRose,
    secondary = SecondaryGlowPlum,
    tertiary = AccentGlowCoral,
    background = DarkCocoaBg,
    surface = SurfaceCocoaCard,
    onPrimary = Color(0xFF1D1416),
    onSecondary = Color.White,
    onBackground = TextLight,
    onSurface = TextLight
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRose,
    secondary = SecondaryPlum,
    tertiary = AccentCoral,
    background = SoftPeachBg,
    surface = SurfaceShell,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark
)

private val PeriodDarkColorScheme = darkColorScheme(
    primary = PeriodPrimaryDark,
    secondary = PeriodSecondaryDark,
    background = PeriodBackgroundDark,
    surface = PeriodSurfaceDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = PeriodTextDark,
    onSurface = PeriodTextDark
)

private val PeriodLightColorScheme = lightColorScheme(
    primary = PeriodPrimaryLight,
    secondary = PeriodSecondaryLight,
    background = PeriodBackgroundLight,
    surface = PeriodSurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = PeriodTextLight,
    onSurface = PeriodTextLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors to keep our premium pink/lavender brand accent coherent!
    isPeriodMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isPeriodMode && darkTheme -> PeriodDarkColorScheme
        isPeriodMode && !darkTheme -> PeriodLightColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
