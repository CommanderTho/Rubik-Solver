package com.rubik.solver.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rubik.solver.core.design.AppLanguage
import com.rubik.solver.core.design.AppSettings
import com.rubik.solver.core.design.LocalAppStrings
import com.rubik.solver.core.design.ThemeStyle
import com.rubik.solver.core.design.glassSurface
import com.rubik.solver.core.design.isGlassTheme

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onLanguageSelected: (AppLanguage) -> Unit,
    onThemeStyleSelected: (ThemeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val glass = isGlassTheme()
    val shape = RoundedCornerShape(28.dp)
    val visibleState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(tween(200)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = 0.75f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.95f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .then(
                        if (glass) {
                            Modifier.shadow(elevation = 26.dp, shape = shape, clip = false)
                        } else {
                            Modifier.shadow(elevation = 14.dp, shape = shape, clip = false)
                        }
                    )
                    .clip(shape)
                    .background(
                        color = if (glass) Color.Transparent
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = shape
                    )
                    .then(
                        if (glass) {
                            Modifier.glassSurface(
                                shape = shape,
                                tint = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Header(
                        title = strings.settingsTitle,
                        subtitle = strings.settingsSubtitle,
                        onClose = onDismiss,
                        closeDescription = strings.done
                    )

                    SectionHeader(
                        icon = Icons.Default.Palette,
                        title = strings.appearanceSection
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SelectableCard(
                            selected = settings.themeStyle == ThemeStyle.CLASSIC,
                            onClick = { onThemeStyleSelected(ThemeStyle.CLASSIC) },
                            modifier = Modifier.weight(1f)
                        ) {
                            ThemePreview(style = ThemeStyle.CLASSIC)
                            OptionTitle(
                                title = strings.themeClassicTitle,
                                selected = settings.themeStyle == ThemeStyle.CLASSIC
                            )
                            Text(
                                text = strings.themeClassicDescription,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SelectableCard(
                            selected = settings.themeStyle == ThemeStyle.GLASS,
                            onClick = { onThemeStyleSelected(ThemeStyle.GLASS) },
                            modifier = Modifier.weight(1f)
                        ) {
                            ThemePreview(style = ThemeStyle.GLASS)
                            OptionTitle(
                                title = strings.themeGlassTitle,
                                selected = settings.themeStyle == ThemeStyle.GLASS
                            )
                            Text(
                                text = strings.themeGlassDescription,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    SectionHeader(
                        icon = Icons.Default.Language,
                        title = strings.languageSection
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SelectableCard(
                            selected = settings.language == AppLanguage.VIETNAMESE,
                            onClick = { onLanguageSelected(AppLanguage.VIETNAMESE) },
                            modifier = Modifier.weight(1f)
                        ) {
                            LanguageRow(
                                flag = "🇻🇳",
                                name = AppLanguage.VIETNAMESE.nativeName,
                                selected = settings.language == AppLanguage.VIETNAMESE
                            )
                        }
                        SelectableCard(
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
                            modifier = Modifier.weight(1f)
                        ) {
                            LanguageRow(
                                flag = "🇺🇸",
                                name = AppLanguage.ENGLISH.nativeName,
                                selected = settings.language == AppLanguage.ENGLISH
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(strings.done, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    closeDescription: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Default.Close, contentDescription = closeDescription)
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = tween(260),
        label = "optionContainer"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(260),
        label = "optionBorder"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.975f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "optionScale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(containerColor, shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun OptionTitle(title: String, selected: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.5f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.5f)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LanguageRow(
    flag: String,
    name: String,
    selected: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = flag, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.5f),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.5f)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ThemePreview(
    style: ThemeStyle,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    val background = if (style == ThemeStyle.GLASS) {
        Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F766E), Color(0xFF7C3AED)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0B1120), Color(0xFF1E293B)))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(2) {
                if (style == ThemeStyle.GLASS) {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(22.dp)
                            .glassSurface(
                                shape = RoundedCornerShape(6.dp),
                                tint = Color.White.copy(alpha = 0.20f)
                            )
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF111827))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                    )
                }
            }
        }
    }
}
