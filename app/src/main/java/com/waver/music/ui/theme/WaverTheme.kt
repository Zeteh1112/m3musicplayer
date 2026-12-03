package com.waver.music.ui.theme

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val ExpressiveDarkScheme = darkColorScheme(
    primary = Color(0xFFB8C4FF),
    onPrimary = Color(0xFF10205C),
    primaryContainer = Color(0xFF7B4DFF),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFE0B6FF),
    secondaryContainer = Color(0xFF3E2659),
    background = Color(0xFF0B0B0E),
    surface = Color(0xFF121216),
    surfaceContainerHigh = Color(0xFF1E1D24)
)

private val ExpressiveLightScheme = lightColorScheme(
    primary = Color(0xFF6B38FB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF22005D),
    background = Color(0xFFFDF8FF),
    surface = Color(0xFFF7F1FF),
    surfaceContainerHigh = Color(0xFFECE2FA)
)

val WaverTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 54.sp,
        lineHeight = 52.sp,
        letterSpacing = (-2.2).sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.8).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp
    )
)

suspend fun extractSeedColor(context: Context, artworkUri: Uri?): Color? = withContext(Dispatchers.IO) {
    if (artworkUri == null) return@withContext null
    runCatching {
        context.contentResolver.openInputStream(artworkUri)?.use { stream ->
            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bitmap = BitmapFactory.decodeStream(stream, null, options) ?: return@use null
            val palette = Palette.from(bitmap).generate()
            val rgb = palette.vibrantSwatch?.rgb
                ?: palette.lightVibrantSwatch?.rgb
                ?: palette.dominantSwatch?.rgb
            bitmap.recycle()
            rgb?.let { Color(it) }
        }
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WaverTheme(
    artworkSeedColor: Color? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ExpressiveDarkScheme
        else -> ExpressiveLightScheme
    }

    val targetPrimary = artworkSeedColor?.let {
        if (darkTheme) lerp(it, Color.White, 0.25f) else lerp(it, Color.Black, 0.15f)
    } ?: baseScheme.primary

    val targetPrimaryContainer = artworkSeedColor?.let {
        if (darkTheme) lerp(it, Color.Black, 0.45f) else lerp(it, Color.White, 0.72f)
    } ?: baseScheme.primaryContainer

    val targetSecondaryContainer = artworkSeedColor?.let {
        if (darkTheme) lerp(it, Color(0xFF18181F), 0.65f) else lerp(it, Color.White, 0.82f)
    } ?: baseScheme.secondaryContainer

    val animSpec = tween<Color>(durationMillis = 550)
    val animatedPrimary by animateColorAsState(targetPrimary, animSpec, label = "Primary")
    val animatedPrimaryContainer by animateColorAsState(targetPrimaryContainer, animSpec, label = "PrimaryContainer")
    val animatedSecondaryContainer by animateColorAsState(targetSecondaryContainer, animSpec, label = "SecondaryContainer")

    val onPrimary = if (animatedPrimary.luminance() > 0.45f) Color(0xFF111116) else Color.White
    val onPrimaryContainer = if (animatedPrimaryContainer.luminance() > 0.45f) Color(0xFF111116) else Color.White

    val finalScheme = baseScheme.copy(
        primary = animatedPrimary,
        onPrimary = onPrimary,
        primaryContainer = animatedPrimaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondaryContainer = animatedSecondaryContainer
    )

    MaterialExpressiveTheme(
        colorScheme = finalScheme,
        motionScheme = MotionScheme.expressive(),
        typography = WaverTypography,
        content = content
    )
}