package com.rubik.solver.core.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Frosted-glass panel styling: a translucent tint, a soft vertical sheen and a light gradient
 * hairline border that is brighter on the top edge (the classic glassmorphism highlight).
 *
 * Call [isGlassTheme] at the call site when the panel should fall back to a classic surface.
 */
@Composable
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color = MaterialTheme.colorScheme.surface,
    strength: Float = 1f
): Modifier {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val sheenTop = Color.White.copy(alpha = (if (dark) 0.10f else 0.30f) * strength)
    val sheenBottom = Color.White.copy(alpha = (if (dark) 0.02f else 0.08f) * strength)
    val borderTop = Color.White.copy(alpha = (if (dark) 0.30f else 0.78f) * strength)
    val borderBottom = Color.White.copy(alpha = (if (dark) 0.06f else 0.22f) * strength)

    return this.drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(outline, color = tint)
        drawOutline(
            outline,
            brush = Brush.verticalGradient(listOf(sheenTop, sheenBottom))
        )
        drawOutline(
            outline,
            brush = Brush.linearGradient(
                listOf(borderTop, borderBottom, borderTop.copy(alpha = borderTop.alpha * 0.45f))
            ),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Glass panel that automatically degrades to a plain Material 3 surface in the classic theme.
 */
@Composable
fun Modifier.glassPanel(
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color = MaterialTheme.colorScheme.surface
): Modifier =
    if (isGlassTheme()) {
        glassSurface(shape = shape, tint = tint)
    } else {
        background(MaterialTheme.colorScheme.surface, shape)
    }

/**
 * Circular, press-animated icon button with glass styling. Unlike [androidx.compose.material3.IconButton]
 * it keeps the requested size (no extra minimum touch padding), so stacked buttons never overlap.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    tint: Color = Color.Unspecified,
    activeTint: Color = Color(0xFFFACC15),
    enabled: Boolean = true,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp
) {
    val glass = isGlassTheme()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassIconScale"
    )

    val resolvedTint = when {
        !enabled -> (if (glass) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
            .copy(alpha = 0.38f)
        active -> activeTint
        tint != Color.Unspecified -> tint
        glass -> Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val onDarkSurface = glass || tint == Color.White
    val background = when {
        active -> activeTint.copy(alpha = 0.20f)
        onDarkSurface -> Color.White.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val shape = CircleShape

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background, shape)
            .then(
                if (glass) {
                    Modifier.glassBorder(shape, alpha = if (active) 0.55f else 0.28f)
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = if (onDarkSurface) Color.White.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.outlineVariant,
                        shape = shape
                    )
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = true, color = resolvedTint),
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(iconSize)
        )
    }
}
