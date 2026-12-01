package com.rubik.solver.core.design

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------------------------
// Classic (Material 3) palettes
// ---------------------------------------------------------------------------------------------

private val ClassicDarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF34D399),
    background = Color(0xFF0B1120),
    surface = Color(0xFF111827),
    surfaceVariant = Color(0xFF1E293B)
)

private val ClassicLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF059669),
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    surfaceVariant = Color(0xFFE2E8F0)
)

// ---------------------------------------------------------------------------------------------
// Glassmorphism palettes: translucent surfaces over the gradient drawn by [AppBackdrop]
// ---------------------------------------------------------------------------------------------

private val GlassDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF06263A),
    primaryContainer = Color(0x3322D3EE),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF6EE7B7),
    onSecondary = Color(0xFF06281D),
    secondaryContainer = Color(0x3322C55E),
    onSecondaryContainer = Color(0xFFD1FAE5),
    background = Color.Transparent,
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0x1FFFFFFF),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0x24FFFFFF),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0x66E2E8F0),
    outlineVariant = Color(0x33E2E8F0),
    error = Color(0xFFFF8A8A),
    errorContainer = Color(0x33EF4444),
    onErrorContainer = Color(0xFFFFE0E0)
).copy(
    surfaceContainerLowest = Color(0x0DFFFFFF),
    surfaceContainerLow = Color(0x14FFFFFF),
    surfaceContainer = Color(0x1AFFFFFF),
    surfaceContainerHigh = Color(0x24FFFFFF),
    surfaceContainerHighest = Color(0x2EFFFFFF),
    surfaceTint = Color.Transparent
)

private val GlassLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0x3322D3EE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    secondaryContainer = Color(0x3322C55E),
    onSecondaryContainer = Color(0xFF064E3B),
    background = Color.Transparent,
    onBackground = Color(0xFF0F172A),
    surface = Color(0x66FFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0x59FFFFFF),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0x66FFFFFF),
    outlineVariant = Color(0x40FFFFFF)
).copy(
    surfaceContainerLowest = Color(0x33FFFFFF),
    surfaceContainerLow = Color(0x4DFFFFFF),
    surfaceContainer = Color(0x59FFFFFF),
    surfaceContainerHigh = Color(0x70FFFFFF),
    surfaceContainerHighest = Color(0x85FFFFFF),
    surfaceTint = Color.Transparent
)

// ---------------------------------------------------------------------------------------------
// Theme
// ---------------------------------------------------------------------------------------------

@Composable
fun RubikSolverTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    style: ThemeStyle = LocalAppSettings.current.themeStyle,
    content: @Composable () -> Unit
) {
    val colorScheme = when (style) {
        ThemeStyle.CLASSIC -> if (darkTheme) ClassicDarkColorScheme else ClassicLightColorScheme
        ThemeStyle.GLASS -> if (darkTheme) GlassDarkColorScheme else GlassLightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

// ---------------------------------------------------------------------------------------------
// Helpers used by feature screens
// ---------------------------------------------------------------------------------------------

@Composable
fun isGlassTheme(): Boolean = LocalAppSettings.current.themeStyle == ThemeStyle.GLASS

/**
 * Scaffold/TopAppBar container color: transparent in glass mode so the gradient backdrop shows.
 */
@Composable
fun appContainerColor(): Color =
    if (isGlassTheme()) Color.Transparent else MaterialTheme.colorScheme.background

/**
 * Adds a subtle 1dp highlight border around glass panels. No-op in classic mode.
 */
@Composable
fun Modifier.glassBorder(
    shape: Shape = RoundedCornerShape(20.dp),
    alpha: Float = if (isSystemInDarkTheme()) 0.32f else 0.65f
): Modifier =
    if (isGlassTheme()) {
        border(1.dp, Color.White.copy(alpha = alpha), shape)
    } else {
        this
    }

/**
 * Root backdrop. In glass mode it paints a soft gradient with colored light blobs; in classic
 * mode it is fully transparent and each screen paints its own solid background.
 */
@Composable
fun AppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isGlass = isGlassTheme()
    val dark = isSystemInDarkTheme()

    // Slow ambient drift keeps the glass backdrop alive without distracting from the UI.
    val transition = rememberInfiniteTransition(label = "glassAmbient")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassDrift"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (isGlass) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseColors = if (dark) {
                    listOf(Color(0xFF070D1B), Color(0xFF16204A), Color(0xFF07191F))
                } else {
                    listOf(Color(0xFFF1F7FF), Color(0xFFE3ECFF), Color(0xFFEFFCF9))
                }
                drawRect(Brush.verticalGradient(baseColors))

                val glowA = if (dark) Color(0x5538BDF8) else Color(0x5522D3EE)
                val glowB = if (dark) Color(0x4A7C3AED) else Color(0x446366F1)
                val glowC = if (dark) Color(0x3D34D399) else Color(0x44F472B6)

                drawGlow(
                    this,
                    glowA,
                    Offset(
                        x = size.width * (0.10f + 0.06f * drift),
                        y = size.height * (0.10f + 0.03f * drift)
                    )
                )
                drawGlow(
                    this,
                    glowB,
                    Offset(
                        x = size.width * (0.94f - 0.07f * drift),
                        y = size.height * (0.26f + 0.06f * drift)
                    )
                )
                drawGlow(
                    this,
                    glowC,
                    Offset(
                        x = size.width * (0.32f + 0.10f * drift),
                        y = size.height * (0.94f - 0.05f * drift)
                    )
                )
            }
        }
        content()
    }
}

private fun drawGlow(
    scope: androidx.compose.ui.graphics.drawscope.DrawScope,
    color: Color,
    center: Offset
) {
    val radius = scope.size.maxDimension * 0.55f
    scope.drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}
