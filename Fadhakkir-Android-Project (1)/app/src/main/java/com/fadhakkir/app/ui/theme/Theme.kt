package com.fadhakkir.app.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection

private val FadhakkirLightColors = lightColorScheme(
    primary = Color(0xFF1F4E3D),          // أخضر داكن هادئ
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD7EAE1),
    onPrimaryContainer = Color(0xFF0E2B20),
    secondary = Color(0xFF52677A),        // أزرق رمادي
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE6EE),
    onSecondaryContainer = Color(0xFF1C2B38),
    tertiary = Color(0xFF8C6D3F),         // ذهبي ترابي هادئ
    background = Color(0xFFF6F1E7),       // بيج دافئ مريح للعين
    onBackground = Color(0xFF1C2420),
    surface = Color(0xFFFFFBF2),
    onSurface = Color(0xFF1C2420),
    surfaceVariant = Color(0xFFEAE2D3),
    onSurfaceVariant = Color(0xFF47504B),
    outline = Color(0xFFBFB6A6)
)

private val FadhakkirDarkColors = darkColorScheme(
    primary = Color(0xFF84BFA6),
    onPrimary = Color(0xFF0C261C),
    primaryContainer = Color(0xFF1A3D30),
    onPrimaryContainer = Color(0xFFD7EAE1),
    secondary = Color(0xFFA2B7C9),
    onSecondary = Color(0xFF172633),
    secondaryContainer = Color(0xFF2B3D4D),
    onSecondaryContainer = Color(0xFFDCE6EE),
    tertiary = Color(0xFFD9BC8C),
    background = Color(0xFF111815),
    onBackground = Color(0xFFEDE7DC),
    surface = Color(0xFF1A2320),
    onSurface = Color(0xFFEDE7DC),
    surfaceVariant = Color(0xFF25302C),
    onSurfaceVariant = Color(0xFFB9C4BE),
    outline = Color(0xFF42504A)
)

val LocalUthmanicFont = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

private fun hasAssetFont(context: Context, assetPath: String): Boolean {
    return try {
        context.assets.open(assetPath).use { stream ->
            stream.available() > 1024
        }
    } catch (_: Exception) {
        false
    }
}

private fun loadCairoFontFamily(context: Context): FontFamily {
    val hasRegular = hasAssetFont(context, "fonts/cairo_regular.ttf")
    val hasBold = hasAssetFont(context, "fonts/cairo_bold.ttf")
    return when {
        hasRegular && hasBold -> FontFamily(
            Font("fonts/cairo_regular.ttf", context.assets, FontWeight.Normal),
            Font("fonts/cairo_bold.ttf", context.assets, FontWeight.Bold)
        )
        hasRegular -> FontFamily(
            Font("fonts/cairo_regular.ttf", context.assets, FontWeight.Normal)
        )
        else -> FontFamily.Default
    }
}

private fun loadUthmanicFontFamily(context: Context): FontFamily {
    return if (hasAssetFont(context, "fonts/uthmanic_hafs.ttf")) {
        FontFamily(Font("fonts/uthmanic_hafs.ttf", context.assets, FontWeight.Normal))
    } else {
        FontFamily.Serif
    }
}

@Composable
fun FadhakkirTheme(
    darkModeOverride: Int = 0, // 0 = النظام، 1 = نهاري، 2 = ليلي
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDark = when (darkModeOverride) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }

    val cairoFont = remember { loadCairoFontFamily(context) }
    val uthmanicFont = remember { loadUthmanicFontFamily(context) }

    val baseTypography = Typography()
    val arabicTypography = Typography(
        displayLarge = baseTypography.displayLarge.copy(fontFamily = cairoFont),
        displayMedium = baseTypography.displayMedium.copy(fontFamily = cairoFont),
        displaySmall = baseTypography.displaySmall.copy(fontFamily = cairoFont),
        headlineLarge = baseTypography.headlineLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        headlineMedium = baseTypography.headlineMedium.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        headlineSmall = baseTypography.headlineSmall.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        titleLarge = baseTypography.titleLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        titleMedium = baseTypography.titleMedium.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        titleSmall = baseTypography.titleSmall.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        bodyLarge = baseTypography.bodyLarge.copy(fontFamily = cairoFont),
        bodyMedium = baseTypography.bodyMedium.copy(fontFamily = cairoFont),
        bodySmall = baseTypography.bodySmall.copy(fontFamily = cairoFont),
        labelLarge = baseTypography.labelLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        labelMedium = baseTypography.labelMedium.copy(fontFamily = cairoFont),
        labelSmall = baseTypography.labelSmall.copy(fontFamily = cairoFont)
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalUthmanicFont provides uthmanicFont
    ) {
        MaterialTheme(
            colorScheme = if (useDark) FadhakkirDarkColors else FadhakkirLightColors,
            typography = arabicTypography,
            content = content
        )
    }
}
