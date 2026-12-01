package com.rubik.solver.core.design

import com.rubik.solver.core.model.CubeColor
import com.rubik.solver.core.model.CubeFace
import com.rubik.solver.core.model.SolvabilityIssue

object StringsEn : AppStrings {

    override val appName = "Rubik Solver 3D"
    override val settingsTitle = "Settings"
    override val settingsSubtitle = "Customize the appearance and language"
    override val settingsButtonDescription = "Open settings"
    override val appearanceSection = "Appearance"
    override val languageSection = "Language"
    override val themeClassicTitle = "Classic"
    override val themeClassicDescription = "Clean Material 3 with high contrast"
    override val themeGlassTitle = "Glassmorphism"
    override val themeGlassDescription = "Frosted glass surfaces over gradients"
    override val done = "Done"
    override val cancel = "Cancel"
    override val reset = "Reset"

    override val resetCubeTitle = "Reset Rubik's Cube"
    override fun resetCubeMessage(scannedFaces: Int) =
        "Are you sure you want to remove all $scannedFaces scanned faces and start over?"

    override val scanAllFacesDone = "All 6/6 faces scanned! Tap \"Edit (6/6)\" to review & solve."
    override val scanInitialInstruction = "Scan any face — the app will detect it and guide you next"
    override fun scanManualInstruction(face: String) =
        "Manual selection: $face — press the capture button to confirm"
    override fun scanRetakeInstruction(face: String) = "Retake $face — press the capture button"
    override fun captureFailed(detail: String) = "Could not recognize the image: $detail"
    override val retakeFace = "Retake"
    override fun editFaces(scanned: Int) = "Edit ($scanned/6)"
    override val toggleFlashlight = "Toggle flashlight"
    override val captureRubikFace = "Capture Rubik face"
    override val glareWarning = "Strong glare detected — tilt the cube slightly to avoid reflections."
    override val lowLightWarning = "Low light — turn on the flashlight or verify colors after capturing."
    override val cameraPermissionTitle = "Camera permission is required to scan all 6 faces"
    override val cameraPermissionDescription =
        "You can also enter the colors manually with the 2D editor if your device has no camera."
    override val grantCameraPermission = "Grant camera permission"
    override val switchToManualEntry = "Switch to manual color entry"
    override fun faceCounter(face: String, scanned: Int) = "$face ($scanned/6)"
    override fun scanProgress(scanned: Int, total: Int) = "$scanned/$total faces"

    override fun faceName(face: CubeFace): String = when (face) {
        CubeFace.UP -> "Up Face (White)"
        CubeFace.RIGHT -> "Right Face (Red)"
        CubeFace.FRONT -> "Front Face (Green)"
        CubeFace.DOWN -> "Down Face (Yellow)"
        CubeFace.LEFT -> "Left Face (Orange)"
        CubeFace.BACK -> "Back Face (Blue)"
    }

    override fun faceShortName(face: CubeFace): String = when (face) {
        CubeFace.UP -> "Up"
        CubeFace.RIGHT -> "Right"
        CubeFace.FRONT -> "Front"
        CubeFace.DOWN -> "Down"
        CubeFace.LEFT -> "Left"
        CubeFace.BACK -> "Back"
    }

    override fun faceOrientationHint(face: CubeFace): String = when (face) {
        CubeFace.UP -> "WHITE center: top edge is BLUE, bottom edge is GREEN"
        CubeFace.RIGHT -> "RED center: top edge is WHITE, right edge is BLUE"
        CubeFace.FRONT -> "GREEN center: top edge is WHITE, right edge is RED"
        CubeFace.DOWN -> "YELLOW center: top edge is GREEN, bottom edge is BLUE"
        CubeFace.LEFT -> "ORANGE center: top edge is WHITE, right edge is GREEN"
        CubeFace.BACK -> "BLUE center: top edge is WHITE, right edge is ORANGE"
    }

    override fun colorName(color: CubeColor): String = when (color) {
        CubeColor.WHITE -> "White"
        CubeColor.YELLOW -> "Yellow"
        CubeColor.RED -> "Red"
        CubeColor.ORANGE -> "Orange"
        CubeColor.GREEN -> "Green"
        CubeColor.BLUE -> "Blue"
    }

    override fun promptPlaceFace(face: String) = "Place $face inside the frame and capture"
    override fun promptRotateLeft(face: String) = "Rotate the cube LEFT 90° following the arrow ➔ Capture $face"
    override fun promptRotateRight(face: String) = "Rotate the cube RIGHT 90° following the arrow ➔ Capture $face"
    override fun promptTiltDown(face: String) = "Tilt the cube DOWN 90° following the arrow ➔ Capture $face"
    override fun promptTiltUp(face: String) = "Tilt the cube UP 90° following the arrow ➔ Capture $face"
    override fun promptFlip180(face: String) = "Flip the cube 180° following the arrow ➔ Capture $face"
    override fun promptGreenThenTiltDown(face: String) =
        "Turn to the GREEN face then tilt DOWN ➔ Capture $face"
    override fun promptGreenThenTiltUp(face: String) =
        "Turn to the GREEN face then tilt UP ➔ Capture $face"

    override val editorTitle = "Review & Edit Colors (2D)"
    override val backToScanner = "Back to scanner"
    override val loadSampleScramble = "Load a sample state"
    override val clearAll = "Clear all"
    override fun searchTimeLabel(seconds: Int) = "Search time: ${seconds}s"
    override val searchSpeedFast = "Fast (≤21 moves)"
    override val searchSpeedBalanced = "Balanced (≤20 moves)"
    override val searchSpeedOptimal = "Optimal (≤19 moves)"
    override val searchSpeedShortest = "Shortest possible"
    override val solvingKociemba = "Searching for a Kociemba solution..."
    override val solveAndView3d = "Solve & View in 3D"
    override fun invalidStickerCount(filled: Int) = "Not valid yet ($filled/54 stickers)"
    override val cubeNetTitle = "Cube net (tap a face to zoom & edit)"
    override fun editingFace(face: String) = "Editing: $face"
    override val resetToSolved = "Set to solved"
    override val colorPaletteTitle = "Color palette (pick a color, then tap a sticker to fix)"
    override val validStateBanner = "Valid state (54/54 stickers, 9 of each color, solvable)."
    override val invalidStateBanner = "Cannot solve yet — please review:"
    override fun centerStickerLabel(symbol: String) = "Center $symbol"
    override fun colorCountLabel(count: Int) = "$count/9"

    override fun incompleteStickers(missing: Int, filled: Int) =
        "$missing stickers missing ($filled/54 stickers filled)."
    override fun duplicateCenters(colors: String) =
        "Duplicate center colors: $colors. Every face needs its own center color."
    override fun invalidColorCounts(detail: String) = "Each color needs exactly 9 stickers ($detail)."
    override fun colorCountEntry(color: String, count: Int) = "$color: $count/9"

    override fun solvabilityMessage(issue: SolvabilityIssue): String = when (issue) {
        SolvabilityIssue.INVALID_LENGTH -> "The state string must contain 54 characters."
        SolvabilityIssue.COLOR_COUNT_MISMATCH -> "Color counts are uneven (exactly 9 stickers per color are required)."
        SolvabilityIssue.INVALID_EDGES -> "Missing or malformed edges (12 valid edges required)."
        SolvabilityIssue.EDGE_FLIP_PARITY -> "Edge flip parity: an edge is flipped and cannot be solved."
        SolvabilityIssue.INVALID_CORNERS -> "Missing or malformed corners (8 valid corners required)."
        SolvabilityIssue.CORNER_TWIST_PARITY -> "Corner twist parity: a corner is twisted the wrong way."
        SolvabilityIssue.PERMUTATION_PARITY -> "Permutation parity: two pieces are physically swapped."
        SolvabilityIssue.UNKNOWN -> "The cube state is not physically solvable."
    }

    override val solverDepthLimit = "Search depth limit exceeded."
    override val solverTimeout = "Search timed out, please try again."
    override fun solverUnknown(detail: String) = "Unable to solve the cube ($detail)."

    override val solver3dTitle = "3D Solution Playback"
    override val alreadySolved = "The cube is already solved!"
    override fun solutionSummary(steps: Int, durationMs: Long) =
        "$steps moves total • Kociemba (${durationMs} ms)"
    override fun stepProgress(current: Int, total: Int) = "Step $current / $total"
    override fun nextMoveHint(notation: String) = "Next move: $notation • Press Play to begin"
    override val progressLabel = "Progress"
    override val solutionCompleted = "Done! The cube is solved."
    override val gestureHint = "Drag to orbit • Pinch to zoom in/out"
    override val resetFromStart = "Reset to start"
    override val previousStep = "Previous step"
    override val nextStep = "Next step"
    override val pausePlayback = "Pause"
    override val playPlayback = "Auto play"
    override val back = "Back"
    override fun moveClockwise(face: String) = "Turn the $face face 90° clockwise"
    override fun moveCounterClockwise(face: String) = "Turn the $face face 90° counter-clockwise"
    override fun moveHalfTurn(face: String) = "Turn the $face face 180°"
}
