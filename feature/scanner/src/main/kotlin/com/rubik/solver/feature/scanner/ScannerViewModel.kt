package com.rubik.solver.feature.scanner

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rubik.solver.core.cv.FaceScanResult
import com.rubik.solver.core.cv.RubikFaceDetector
import com.rubik.solver.core.design.StringsVi
import com.rubik.solver.core.model.CubeColor
import com.rubik.solver.core.model.CubeFace
import com.rubik.solver.core.model.RubikCubeState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ScannerUiState(
    val currentFace: CubeFace = CubeFace.FRONT,
    val capturedFaces: Map<CubeFace, List<CubeColor>> = emptyMap(),
    val lowConfidenceByFace: Map<CubeFace, Set<Int>> = emptyMap(),
    val livePreviewColors: List<CubeColor>? = null,
    val isLowLight: Boolean = false,
    val hasGlareRisk: Boolean = false,
    val isTorchEnabled: Boolean = false,
    val isCapturing: Boolean = false,
    val manualFaceLock: Boolean = false,
    val instruction: ScannerInstruction = ScannerInstruction.Initial,
    val justCapturedFace: CubeFace? = null,
    val guideRotationDirection: GuideRotationDirection = GuideRotationDirection.NONE,
    val captureErrorDetail: String? = null
) {
    val scannedCount: Int get() = capturedFaces.size
    val allFacesScanned: Boolean get() = scannedCount == CubeFace.entries.size

    /** Vietnamese rendering kept for previews/tests; the UI uses [instruction] + the active language. */
    val rotationInstructionVi: String get() = instruction.toDisplayText(StringsVi)

    fun toRubikCubeState(): RubikCubeState {
        val map = CubeFace.entries.associateWith { face ->
            capturedFaces[face] ?: List(9) { null }
        }
        return RubikCubeState(map)
    }
}

class ScannerViewModel(
    private val detector: RubikFaceDetector = RubikFaceDetector(),
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var pendingAutoFace: CubeFace? = null
    private var pendingAutoFaceStreak: Int = 0

    fun selectFace(face: CubeFace) {
        pendingAutoFace = null
        pendingAutoFaceStreak = 0
        _uiState.update {
            val direction = FaceAdjacencyGuide.getRotationDirection(from = it.currentFace, to = face)
            it.copy(
                currentFace = face,
                manualFaceLock = true,
                guideRotationDirection = direction,
                instruction = ScannerInstruction.ManualSelection(face),
                captureErrorDetail = null
            )
        }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchEnabled = !it.isTorchEnabled) }
    }

    fun onLiveFrameAnalyzed(result: FaceScanResult) {
        val state = _uiState.value

        var updatedFace = state.currentFace

        val centerColor = result.colors.getOrNull(RubikCubeState.CENTER_INDEX)
        val detectedFace = centerColor?.let(::faceForCenterColor)

        // Only before the first face is captured, adapt currentFace to whichever face is held in front of camera
        if (state.capturedFaces.isEmpty() && !state.manualFaceLock && detectedFace != null) {
            if (detectedFace == pendingAutoFace) {
                pendingAutoFaceStreak++
            } else {
                pendingAutoFace = detectedFace
                pendingAutoFaceStreak = 1
            }

            if (pendingAutoFaceStreak >= FACE_SWITCH_STREAK && detectedFace != state.currentFace) {
                updatedFace = detectedFace
            }
        } else {
            pendingAutoFace = null
            pendingAutoFaceStreak = 0
        }

        _uiState.update {
            it.copy(
                currentFace = updatedFace,
                livePreviewColors = result.colors,
                isLowLight = result.isLowLight,
                hasGlareRisk = result.hasGlareRisk
            )
        }
    }

    fun captureFromBitmap(
        bitmap: Bitmap,
        rotationDegrees: Int,
        overlayFraction: Float = 0.64f,
        viewWidth: Int = 0,
        viewHeight: Int = 0
    ) {
        if (_uiState.value.isCapturing) return
        _uiState.update { it.copy(isCapturing = true, captureErrorDetail = null) }

        viewModelScope.launch {
            try {
                val result = withContext(computeDispatcher) {
                    detector.detectFromBitmap(
                        bitmap = bitmap,
                        rotationDegrees = rotationDegrees,
                        overlaySizeFraction = overlayFraction,
                        viewWidth = viewWidth,
                        viewHeight = viewHeight
                    )
                }
                applyCaptureResult(result)
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isCapturing = false,
                        captureErrorDetail = t.message ?: "processing error"
                    )
                }
            }
        }
    }

    internal fun applyCaptureResult(result: FaceScanResult) {
        pendingAutoFace = null
        pendingAutoFaceStreak = 0

        _uiState.update { state ->
            val targetFace = resolveTargetFaceForCapture(state, result)
            val updatedFaces = state.capturedFaces + (targetFace to result.colors)
            val updatedLowConf = state.lowConfidenceByFace + (targetFace to result.lowConfidenceIndices)

            // Select next face prioritizing adjacent neighbors of the face just scanned
            val nextUnscanned = FaceAdjacencyGuide.findNextGuidedFace(
                justScanned = targetFace,
                capturedFaces = updatedFaces.keys
            )

            val nextDirection = if (nextUnscanned != null) {
                FaceAdjacencyGuide.getRotationDirection(from = targetFace, to = nextUnscanned)
            } else {
                GuideRotationDirection.NONE
            }

            val nextInstruction = if (nextUnscanned == null) {
                ScannerInstruction.AllFacesScanned
            } else {
                ScannerInstruction.Rotation(from = targetFace, to = nextUnscanned)
            }

            state.copy(
                capturedFaces = updatedFaces,
                lowConfidenceByFace = updatedLowConf,
                currentFace = nextUnscanned ?: targetFace,
                manualFaceLock = false,
                justCapturedFace = targetFace,
                guideRotationDirection = nextDirection,
                instruction = nextInstruction,
                isLowLight = result.isLowLight,
                hasGlareRisk = result.hasGlareRisk,
                isCapturing = false,
                captureErrorDetail = null
            )
        }
    }

    fun clearFace(face: CubeFace) {
        pendingAutoFace = null
        pendingAutoFaceStreak = 0
        _uiState.update { state ->
            state.copy(
                capturedFaces = state.capturedFaces - face,
                lowConfidenceByFace = state.lowConfidenceByFace - face,
                currentFace = face,
                manualFaceLock = true,
                guideRotationDirection = GuideRotationDirection.NONE,
                instruction = ScannerInstruction.Retake(face)
            )
        }
    }

    fun resetAll() {
        pendingAutoFace = null
        pendingAutoFaceStreak = 0
        _uiState.update { state ->
            ScannerUiState(
                currentFace = CubeFace.FRONT,
                capturedFaces = emptyMap(),
                lowConfidenceByFace = emptyMap(),
                livePreviewColors = state.livePreviewColors,
                isLowLight = state.isLowLight,
                hasGlareRisk = state.hasGlareRisk,
                isTorchEnabled = state.isTorchEnabled,
                manualFaceLock = false,
                instruction = ScannerInstruction.Initial,
                guideRotationDirection = GuideRotationDirection.NONE
            )
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(captureErrorDetail = null) }
    }

    private fun resolveTargetFaceForCapture(state: ScannerUiState, result: FaceScanResult): CubeFace {
        if (state.manualFaceLock) return state.currentFace
        val detected = result.colors.getOrNull(RubikCubeState.CENTER_INDEX)?.let(::faceForCenterColor)
        return if (detected != null && detected !in state.capturedFaces) {
            detected
        } else {
            state.currentFace
        }
    }

    companion object {
        private const val FACE_SWITCH_STREAK = 2

        fun faceForCenterColor(color: CubeColor): CubeFace =
            CubeFace.entries.first { it.defaultColor == color }
    }
}
