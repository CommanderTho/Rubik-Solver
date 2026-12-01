package com.rubik.solver.feature.editor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rubik.solver.core.design.AppStrings
import com.rubik.solver.core.design.LocalAppStrings
import com.rubik.solver.core.design.glassBorder
import com.rubik.solver.core.design.glassSurface
import com.rubik.solver.core.design.isGlassTheme
import com.rubik.solver.core.design.validationIssueMessage
import com.rubik.solver.core.model.CubeColor
import com.rubik.solver.core.model.CubeFace
import com.rubik.solver.core.model.RubikCubeState
import com.rubik.solver.core.solver.SolveResult
import com.rubik.solver.core.solver.SolverError

private enum class SolveButtonState { SOLVING, READY, INCOMPLETE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onBackToScanner: () -> Unit,
    onNavigateToSolver3D: (RubikCubeState, SolveResult.Success) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val glass = isGlassTheme()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (glass) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(strings.editorTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (glass) Color.Transparent else MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onBackToScanner) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToScanner)
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::loadSampleScramble) {
                        Icon(Icons.Default.Shuffle, contentDescription = strings.loadSampleScramble)
                    }
                    IconButton(onClick = viewModel::clearAll) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = strings.clearAll)
                    }
                }
            )
        },
        bottomBar = {
            val bottomShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (glass) {
                            Modifier.glassSurface(
                                shape = bottomShape,
                                tint = MaterialTheme.colorScheme.surface
                            )
                        } else {
                            Modifier.background(MaterialTheme.colorScheme.surface)
                        }
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = uiState.solveFailure != null,
                    enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(140))
                ) {
                    val failure = uiState.solveFailure
                    Text(
                        text = failure?.let { strings.solveFailureText(it) }.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Search Time / Optimization Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.searchTimeLabel(uiState.searchTimeSeconds),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = when (uiState.searchTimeSeconds) {
                            1 -> strings.searchSpeedFast
                            in 2..3 -> strings.searchSpeedBalanced
                            in 4..6 -> strings.searchSpeedOptimal
                            else -> strings.searchSpeedShortest
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        1 to "1s",
                        3 to "3s",
                        5 to "5s",
                        10 to "10s"
                    ).forEach { (sec, label) ->
                        val isSelected = uiState.searchTimeSeconds == sec
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setSearchTimeSeconds(sec) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.solveCube(onNavigateToSolver3D) },
                    enabled = uiState.canSolve,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    val buttonState = when {
                        uiState.isSolving -> SolveButtonState.SOLVING
                        uiState.validationResult.isValid -> SolveButtonState.READY
                        else -> SolveButtonState.INCOMPLETE
                    }
                    AnimatedContent(
                        targetState = buttonState,
                        transitionSpec = {
                            (fadeIn(tween(200)) + scaleIn(initialScale = 0.96f)) togetherWith
                                (fadeOut(tween(120)) + scaleOut(targetScale = 0.96f))
                        },
                        label = "solveButtonContent"
                    ) { state ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            when (state) {
                                SolveButtonState.SOLVING -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.solvingKociemba)
                                }

                                SolveButtonState.READY -> {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = strings.solveAndView3d,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                SolveButtonState.INCOMPLETE -> {
                                    Text(
                                        text = strings.invalidStickerCount(
                                            uiState.validationResult.filledCount
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ValidationBanner(uiState = uiState)

            // 2D Unfolded Cube Net (T/Cross layout)
            Text(
                text = strings.cubeNetTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            UnfoldedCubeNet(
                state = uiState.cubeState,
                selectedFace = uiState.selectedFace,
                lowConfidenceByFace = uiState.lowConfidenceByFace,
                onSelectFace = viewModel::selectFace
            )

            // Zoomed 3x3 Grid for Selected Face
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.editingFace(strings.faceName(uiState.selectedFace)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(onClick = viewModel::resetSolved) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.resetToSolved, style = MaterialTheme.typography.labelMedium)
                }
            }

            ZoomedFaceGrid(
                face = uiState.selectedFace,
                stickers = uiState.cubeState.getFace(uiState.selectedFace),
                lowConfidenceIndices = uiState.lowConfidenceByFace[uiState.selectedFace].orEmpty(),
                onTapSticker = { index -> viewModel.paintSticker(uiState.selectedFace, index) },
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .align(Alignment.CenterHorizontally)
            )

            // 6-Color Palette with real-time x/9 counters
            Text(
                text = strings.colorPaletteTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ColorPaletteBar(
                activeColor = uiState.activePaletteColor,
                colorCounts = uiState.validationResult.colorCounts,
                onSelectColor = viewModel::selectPaletteColor
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun AppStrings.solveFailureText(failure: SolveResult.Failure): String {
    failure.validationIssue?.let { return validationIssueMessage(it) }
    return when (failure.solverError) {
        SolverError.SEARCH_DEPTH_LIMIT -> solverDepthLimit
        SolverError.SEARCH_TIMEOUT -> solverTimeout
        SolverError.UNKNOWN -> solverUnknown(failure.errorDetail ?: "unknown")
        null -> failure.messageVi
    }
}

@Composable
private fun ValidationBanner(uiState: EditorUiState) {
    val strings = LocalAppStrings.current
    val validation = uiState.validationResult
    val isValid = validation.isValid

    val containerColor by animateColorAsState(
        targetValue = if (isValid) {
            Color(0xFF16A34A).copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
        },
        animationSpec = tween(320),
        label = "validationContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isValid) {
            if (isSystemInDarkTheme()) Color(0xFF4ADE80) else Color(0xFF15803D)
        } else {
            MaterialTheme.colorScheme.onErrorContainer
        },
        animationSpec = tween(320),
        label = "validationContent"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .glassBorder(RoundedCornerShape(14.dp))
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedContent(
                targetState = isValid,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.6f)) togetherWith
                        (fadeOut(tween(120)) + scaleOut(targetScale = 0.6f))
                },
                label = "validationIcon"
            ) { valid ->
                Icon(
                    imageVector = if (valid) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = contentColor
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isValid) {
                        strings.validStateBanner
                    } else {
                        strings.invalidStateBanner
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
                validation.issues.forEach { issue ->
                    Text(
                        text = "• ${strings.validationIssueMessage(issue)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun UnfoldedCubeNet(
    state: RubikCubeState,
    selectedFace: CubeFace,
    lowConfidenceByFace: Map<CubeFace, Set<Int>>,
    onSelectFace: (CubeFace) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Row 1: [Empty] [UP] [Empty] [Empty]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Spacer(Modifier.weight(1f))
            MiniFaceCell(
                face = CubeFace.UP,
                stickers = state.getFace(CubeFace.UP),
                isSelected = selectedFace == CubeFace.UP,
                hasWarning = lowConfidenceByFace[CubeFace.UP].orEmpty().isNotEmpty(),
                onClick = { onSelectFace(CubeFace.UP) },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }

        // Row 2: [LEFT] [FRONT] [RIGHT] [BACK]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(CubeFace.LEFT, CubeFace.FRONT, CubeFace.RIGHT, CubeFace.BACK).forEach { face ->
                MiniFaceCell(
                    face = face,
                    stickers = state.getFace(face),
                    isSelected = selectedFace == face,
                    hasWarning = lowConfidenceByFace[face].orEmpty().isNotEmpty(),
                    onClick = { onSelectFace(face) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 3: [Empty] [DOWN] [Empty] [Empty]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Spacer(Modifier.weight(1f))
            MiniFaceCell(
                face = CubeFace.DOWN,
                stickers = state.getFace(CubeFace.DOWN),
                isSelected = selectedFace == CubeFace.DOWN,
                hasWarning = lowConfidenceByFace[CubeFace.DOWN].orEmpty().isNotEmpty(),
                onClick = { onSelectFace(CubeFace.DOWN) },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniFaceCell(
    face: CubeFace,
    stickers: List<CubeColor?>,
    isSelected: Boolean,
    hasWarning: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary
            hasWarning -> Color(0xFFF59E0B)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(240),
        label = "miniFaceBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.5.dp else 1.dp,
        animationSpec = tween(200),
        label = "miniFaceBorderWidth"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "miniFaceScale"
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(borderWidth, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (col in 0..2) {
                    val idx = row * 3 + col
                    val color by animateColorAsState(
                        targetValue = stickers[idx]?.let { Color(it.argb) } ?: Color(0xFF475569),
                        animationSpec = tween(240),
                        label = "miniSticker$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(2.dp))
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        if (idx == RubikCubeState.CENTER_INDEX) {
                            Text(
                                text = face.symbol.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomedFaceGrid(
    face: CubeFace,
    stickers: List<CubeColor?>,
    lowConfidenceIndices: Set<Int>,
    onTapSticker: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isGlassTheme()) Color(0x8C1E293B) else Color(0xFF1E293B))
            .glassBorder(RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0..2) {
                    val idx = row * 3 + col
                    val stickerColor = stickers[idx]
                    val bg by animateColorAsState(
                        targetValue = stickerColor?.let { Color(it.argb) } ?: Color(0xFF334155),
                        animationSpec = tween(260),
                        label = "zoomedSticker$idx"
                    )
                    val isUncertain = idx in lowConfidenceIndices
                    val strokeWidth by animateDpAsState(
                        targetValue = if (isUncertain) 3.dp else 1.dp,
                        animationSpec = tween(200),
                        label = "zoomedBorderWidth$idx"
                    )
                    val strokeColor by animateColorAsState(
                        targetValue = if (isUncertain) {
                            Color(0xFFF59E0B)
                        } else {
                            Color.Black.copy(alpha = 0.25f)
                        },
                        animationSpec = tween(240),
                        label = "zoomedBorder$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .border(
                                width = strokeWidth,
                                color = strokeColor,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onTapSticker(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (idx == RubikCubeState.CENTER_INDEX) {
                            Text(
                                text = strings.centerStickerLabel(face.symbol.toString()),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black.copy(alpha = 0.75f),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        } else if (stickerColor == null) {
                            Text(
                                text = "?",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPaletteBar(
    activeColor: CubeColor,
    colorCounts: Map<CubeColor, Int>,
    onSelectColor: (CubeColor) -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CubeColor.entries.forEach { color ->
            val count = colorCounts.getValue(color)
            val isSelected = color == activeColor
            val isCountExact = count == RubikCubeState.STICKERS_PER_COLOR
            val shape = RoundedCornerShape(12.dp)
            val background by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                animationSpec = tween(240),
                label = "paletteBackground"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                },
                animationSpec = tween(240),
                label = "paletteBorder"
            )
            val countColor by animateColorAsState(
                targetValue = when {
                    isCountExact -> Color(0xFF16A34A)
                    count > RubikCubeState.STICKERS_PER_COLOR -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(260),
                label = "paletteCount"
            )
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.06f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                label = "paletteScale"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(shape)
                    .background(background)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = borderColor,
                        shape = shape
                    )
                    .clickable { onSelectColor(color) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(color.argb))
                        .border(1.dp, Color.Black.copy(alpha = 0.35f), CircleShape)
                )
                Text(
                    text = strings.colorName(color),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
                Text(
                    text = strings.colorCountLabel(count),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = countColor
                )
            }
        }
    }
}
