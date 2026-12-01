package com.rubik.solver.feature.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rubik.solver.core.cv.OpenCvInitializer
import com.rubik.solver.core.cv.RubikFaceDetector
import com.rubik.solver.core.design.GlassIconButton
import com.rubik.solver.core.design.LocalAppStrings
import com.rubik.solver.core.design.glassBorder
import com.rubik.solver.core.design.glassSurface
import com.rubik.solver.core.design.isGlassTheme
import com.rubik.solver.core.model.CubeColor
import com.rubik.solver.core.model.CubeFace
import com.rubik.solver.core.model.RubikCubeState
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

private const val OVERLAY_FRACTION = 0.64f

@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel,
    onProceedToEditor: (RubikCubeState, Map<CubeFace, Set<Int>>) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        OpenCvInitializer.init()
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        CameraPermissionGate(
            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onManualFallback = {
                onProceedToEditor(uiState.toRubikCubeState(), uiState.lowConfidenceByFace)
            },
            onOpenSettings = onOpenSettings,
            modifier = modifier
        )
        return
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val detector = remember { RubikFaceDetector() }
    val lastAnalyzedMs = remember { AtomicLong(0L) }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var hudVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { hudVisible = true }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Text(strings.resetCubeTitle)
            },
            text = {
                Text(strings.resetCubeMessage(uiState.scannedCount))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAll()
                        showResetConfirmDialog = false
                    }
                ) {
                    Text(strings.reset, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { imageAnalysis ->
                        imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                            val now = System.currentTimeMillis()
                            if (now - lastAnalyzedMs.get() >= 210L) {
                                lastAnalyzedMs.set(now)
                                try {
                                    val bmp = imageProxy.toBitmap()
                                    val scan = detector.detectFromBitmap(
                                        bitmap = bmp,
                                        rotationDegrees = imageProxy.imageInfo.rotationDegrees,
                                        overlaySizeFraction = OVERLAY_FRACTION,
                                        viewWidth = previewView.width,
                                        viewHeight = previewView.height
                                    )
                                    bmp.recycle()
                                    viewModel.onLiveFrameAnalyzed(scan)
                                } catch (t: Throwable) {
                                    Log.w("ScannerScreen", "Frame analysis skipped", t)
                                }
                            }
                            imageProxy.close()
                        }
                    }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture,
                    analysis
                )
                imageCapture = capture
                boundCamera = camera
            } catch (t: Throwable) {
                Log.e("ScannerScreen", "Camera bind failed", t)
            }
        }
        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            analysisExecutor.shutdown()
        }
    }

    LaunchedEffect(uiState.isTorchEnabled, boundCamera) {
        boundCamera?.cameraControl?.enableTorch(uiState.isTorchEnabled)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        RubikOverlayGrid(
            previewColors = uiState.capturedFaces[uiState.currentFace] ?: uiState.livePreviewColors,
            isCaptured = uiState.currentFace in uiState.capturedFaces,
            modifier = Modifier.fillMaxSize()
        )

        // Top HUD: progress + quick actions, then the guide panel and face chips
        AnimatedVisibility(
            visible = hudVisible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(tween(320)) + slideInVertically(tween(380)) { -it / 4 },
            exit = fadeOut(tween(160))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScanProgressPill(
                        scanned = uiState.scannedCount,
                        total = CubeFace.entries.size
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassIconButton(
                            icon = if (uiState.isTorchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = strings.toggleFlashlight,
                            onClick = viewModel::toggleTorch,
                            active = uiState.isTorchEnabled,
                            tint = Color.White
                        )
                        GlassIconButton(
                            icon = Icons.Default.Settings,
                            contentDescription = strings.settingsButtonDescription,
                            onClick = onOpenSettings,
                            tint = Color.White
                        )
                    }
                }

                // Guide panel: animated 3D cube + localized instruction
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .cameraGlass(RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Rubik3DGuideCube(
                            targetFace = uiState.currentFace,
                            capturedFaces = uiState.capturedFaces,
                            rotationDirection = uiState.guideRotationDirection,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F172A))
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.faceCounter(
                                    strings.faceName(uiState.currentFace),
                                    uiState.scannedCount
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            AnimatedContent(
                                targetState = uiState.instruction.toDisplayText(strings),
                                transitionSpec = {
                                    (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 3 }) togetherWith
                                        (fadeOut(tween(120)) + slideOutVertically(tween(140)) { -it / 3 })
                                },
                                label = "scanInstruction"
                            ) { text ->
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF7DD3FC),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            AnimatedContent(
                                targetState = strings.faceOrientationHint(uiState.currentFace),
                                transitionSpec = {
                                    fadeIn(tween(220)) togetherWith fadeOut(tween(120))
                                },
                                label = "orientationHint"
                            ) { hint ->
                                Surface(
                                    color = Color(0x26FDE047),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, Color(0x66FDE047))
                                ) {
                                    Text(
                                        text = "🧭 $hint",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE047),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 6-Face step selector (any face can be scanned in any order)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CubeFace.SCAN_ORDER.forEach { face ->
                        FaceStatusChip(
                            face = face,
                            isScanned = face in uiState.capturedFaces,
                            isSelected = face == uiState.currentFace,
                            onClick = { viewModel.selectFace(face) }
                        )
                    }
                }

                // Adaptive CV warnings for low light / specular glare
                AnimatedVisibility(
                    visible = uiState.isLowLight || uiState.hasGlareRisk,
                    enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(160)) + shrinkVertically(tween(160))
                ) {
                    Surface(
                        color = Color(0xFFF59E0B).copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.hasGlareRisk) strings.glareWarning else strings.lowLightWarning,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Bottom capture & navigation bar
        AnimatedVisibility(
            visible = hudVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(320)) + slideInVertically(tween(380)) { it / 3 },
            exit = fadeOut(tween(160))
        ) {
            val bottomShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .cameraGlass(bottomShape)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = uiState.captureErrorDetail != null,
                    enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(140))
                ) {
                    Text(
                        text = uiState.captureErrorDetail?.let { strings.captureFailed(it) }.orEmpty(),
                        color = Color(0xFFF87171),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassIconButton(
                            icon = Icons.Default.RestartAlt,
                            contentDescription = strings.reset,
                            onClick = { showResetConfirmDialog = true },
                            enabled = uiState.scannedCount > 0,
                            tint = Color(0xFFF87171),
                            activeTint = Color(0xFFF87171)
                        )
                        GlassIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = strings.retakeFace,
                            onClick = { viewModel.clearFace(uiState.currentFace) },
                            enabled = uiState.currentFace in uiState.capturedFaces,
                            tint = Color.White
                        )
                    }

                    CaptureButton(
                        isCapturing = uiState.isCapturing,
                        onClick = {
                            val capture = imageCapture ?: return@CaptureButton
                            capture.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        try {
                                            val bmp = image.toBitmap()
                                            viewModel.captureFromBitmap(
                                                bitmap = bmp,
                                                rotationDegrees = image.imageInfo.rotationDegrees,
                                                overlayFraction = OVERLAY_FRACTION,
                                                viewWidth = previewView.width,
                                                viewHeight = previewView.height
                                            )
                                        } finally {
                                            image.close()
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        Log.e("ScannerScreen", "Capture failed", exception)
                                    }
                                }
                            )
                        }
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        val editContainerColor by animateColorAsState(
                            targetValue = if (uiState.allFacesScanned) {
                                Color(0xFF16A34A)
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            animationSpec = tween(300),
                            label = "editButtonColor"
                        )
                        Button(
                            onClick = {
                                onProceedToEditor(uiState.toRubikCubeState(), uiState.lowConfidenceByFace)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = editContainerColor,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(strings.editFaces(uiState.scannedCount), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dark glass panel that works on top of the camera preview in both themes.
 */
@Composable
private fun Modifier.cameraGlass(shape: Shape): Modifier =
    if (isGlassTheme()) {
        glassSurface(shape = shape, tint = Color(0x590B1120))
    } else {
        background(Color(0xCC0B1120), shape).border(1.dp, Color.White.copy(alpha = 0.08f), shape)
    }

@Composable
private fun ScanProgressPill(scanned: Int, total: Int) {
    val strings = LocalAppStrings.current
    val progress by animateFloatAsState(
        targetValue = if (total == 0) 0f else scanned.toFloat() / total,
        animationSpec = tween(520),
        label = "scanProgress"
    )
    val ringColor = if (scanned >= total) Color(0xFF22C55E) else Color(0xFF38BDF8)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.38f))
            .glassBorder(RoundedCornerShape(50), alpha = 0.24f)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val stroke = 2.5.dp.toPx()
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = strings.scanProgress(scanned, total),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CaptureButton(
    isCapturing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "captureScale"
    )

    Box(
        modifier = modifier
            .size(78.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
        )
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(bounded = true, color = Color.White),
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isCapturing,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                },
                label = "captureState"
            ) { capturing ->
                if (capturing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = strings.captureRubikFace,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FaceStatusChip(
    face: CubeFace,
    isScanned: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary
            isScanned -> Color(0xFF16A34A).copy(alpha = 0.85f)
            else -> Color.White.copy(alpha = 0.16f)
        },
        animationSpec = tween(280),
        label = "chipBackground"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.28f),
        animationSpec = tween(280),
        label = "chipBorder"
    )
    val borderWidth by animateFloatAsState(
        targetValue = if (isSelected) 2f else 1f,
        animationSpec = tween(220),
        label = "chipBorderWidth"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "chipScale"
    )
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background)
            .border(borderWidth.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimatedVisibility(
            visible = isScanned,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.4f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.4f)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = "${face.symbol}",
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RubikOverlayGrid(
    previewColors: List<CubeColor>?,
    isCaptured: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val side = minOf(size.width, size.height) * OVERLAY_FRACTION
        val left = (size.width - side) / 2f
        val top = (size.height - side) / 2f

        // Dim outside the 3x3 capture square
        val holePath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset(left, top), Size(side, side)),
                    cornerRadius = CornerRadius(18f, 18f)
                )
            )
        }
        clipPath(holePath, clipOp = ClipOp.Difference) {
            drawRect(Color.Black.copy(alpha = 0.52f))
        }

        // Outer frame border
        val frameColor = if (isCaptured) Color(0xFF22C55E) else Color.White
        drawRoundRect(
            color = frameColor,
            topLeft = Offset(left, top),
            size = Size(side, side),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = 4.dp.toPx())
        )

        // 3x3 inner grid lines
        val cell = side / 3f
        for (i in 1..2) {
            val x = left + i * cell
            val y = top + i * cell
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(x, top),
                end = Offset(x, top + side),
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(left, y),
                end = Offset(left + side, y),
                strokeWidth = 1.5.dp.toPx()
            )
        }

        // Live / captured color preview badges in each cell center
        if (previewColors != null && previewColors.size == 9) {
            for (row in 0..2) {
                for (col in 0..2) {
                    val color = Color(previewColors[row * 3 + col].argb)
                    val cx = left + col * cell + cell * 0.5f
                    val cy = top + row * cell + cell * 0.5f
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.45f),
                        radius = 12.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = color,
                        radius = 9.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionGate(
    onRequestPermission: () -> Unit,
    onManualFallback: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { contentVisible = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GlassIconButton(
            icon = Icons.Default.Settings,
            contentDescription = strings.settingsButtonDescription,
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp)
        )

        AnimatedVisibility(
            visible = contentVisible,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(tween(320)) + scaleIn(initialScale = 0.94f, animationSpec = tween(320)),
            exit = fadeOut(tween(160))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = strings.cameraPermissionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.cameraPermissionDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(28.dp))
                Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.grantCameraPermission, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onManualFallback, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.switchToManualEntry)
                }
            }
        }
    }
}
