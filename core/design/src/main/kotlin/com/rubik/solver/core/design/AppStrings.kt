package com.rubik.solver.core.design

import com.rubik.solver.core.model.CubeColor
import com.rubik.solver.core.model.CubeFace
import com.rubik.solver.core.model.SolvabilityIssue

/**
 * Every piece of user-facing copy of the application. Implemented once per language so the
 * language can be switched at runtime without recreating the activity.
 */
interface AppStrings {

    // App / settings
    val appName: String
    val settingsTitle: String
    val settingsSubtitle: String
    val settingsButtonDescription: String
    val appearanceSection: String
    val languageSection: String
    val themeClassicTitle: String
    val themeClassicDescription: String
    val themeGlassTitle: String
    val themeGlassDescription: String
    val done: String
    val cancel: String
    val reset: String

    // Scanner
    val resetCubeTitle: String
    fun resetCubeMessage(scannedFaces: Int): String
    val scanAllFacesDone: String
    val scanInitialInstruction: String
    fun scanManualInstruction(face: String): String
    fun scanRetakeInstruction(face: String): String
    fun captureFailed(detail: String): String
    val retakeFace: String
    fun editFaces(scanned: Int): String
    val toggleFlashlight: String
    val captureRubikFace: String
    val glareWarning: String
    val lowLightWarning: String
    val cameraPermissionTitle: String
    val cameraPermissionDescription: String
    val grantCameraPermission: String
    val switchToManualEntry: String
    fun faceCounter(face: String, scanned: Int): String
    fun scanProgress(scanned: Int, total: Int): String
    fun faceName(face: CubeFace): String
    fun faceOrientationHint(face: CubeFace): String

    // Scanner rotation prompts
    fun promptPlaceFace(face: String): String
    fun promptRotateLeft(face: String): String
    fun promptRotateRight(face: String): String
    fun promptTiltDown(face: String): String
    fun promptTiltUp(face: String): String
    fun promptFlip180(face: String): String
    fun promptGreenThenTiltDown(face: String): String
    fun promptGreenThenTiltUp(face: String): String

    // Editor
    val editorTitle: String
    val backToScanner: String
    val loadSampleScramble: String
    val clearAll: String
    fun searchTimeLabel(seconds: Int): String
    val searchSpeedFast: String
    val searchSpeedBalanced: String
    val searchSpeedOptimal: String
    val searchSpeedShortest: String
    val solvingKociemba: String
    val solveAndView3d: String
    fun invalidStickerCount(filled: Int): String
    val cubeNetTitle: String
    fun editingFace(face: String): String
    val resetToSolved: String
    val colorPaletteTitle: String
    val validStateBanner: String
    val invalidStateBanner: String
    fun centerStickerLabel(symbol: String): String
    fun colorCountLabel(count: Int): String

    // Validation messages
    fun incompleteStickers(missing: Int, filled: Int): String
    fun duplicateCenters(colors: String): String
    fun invalidColorCounts(detail: String): String
    fun colorCountEntry(color: String, count: Int): String
    fun solvabilityMessage(issue: SolvabilityIssue): String

    // Solver engine failures
    val solverDepthLimit: String
    val solverTimeout: String
    fun solverUnknown(detail: String): String

    // Solver 3D
    val solver3dTitle: String
    val alreadySolved: String
    fun solutionSummary(steps: Int, durationMs: Long): String
    fun stepProgress(current: Int, total: Int): String
    fun nextMoveHint(notation: String): String
    val progressLabel: String
    val solutionCompleted: String
    val gestureHint: String
    val resetFromStart: String
    val previousStep: String
    val nextStep: String
    val pausePlayback: String
    val playPlayback: String
    val back: String
    fun moveClockwise(face: String): String
    fun moveCounterClockwise(face: String): String
    fun moveHalfTurn(face: String): String
    fun faceShortName(face: CubeFace): String
    fun colorName(color: CubeColor): String
}
