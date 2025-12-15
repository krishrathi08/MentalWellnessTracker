package eu.tutorials.mentalwellnesstracker.ui.theme

import android.app.Activity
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
    primary = LightPrimary, // Use light primary for dark mode
    secondary = LightPrimary,
    tertiary = LightPrimary,
    background = Color.Black,
    surface = Color.Black,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue, // Calming Teal/Blue
    onPrimary = Color.White,
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    background = BackgroundLight,
    surface = Color.White,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color.DarkGray,
    error = ErrorRed
)

@Composable
fun MentalWellnessTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}