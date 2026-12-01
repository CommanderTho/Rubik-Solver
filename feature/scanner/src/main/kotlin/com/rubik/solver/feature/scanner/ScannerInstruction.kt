package com.rubik.solver.feature.scanner

import com.rubik.solver.core.design.AppStrings
import com.rubik.solver.core.model.CubeFace

/**
 * What the scanner HUD should tell the user next. Stored language-neutral so the text can be
 * rendered in the currently selected language.
 */
sealed interface ScannerInstruction {

    data object Initial : ScannerInstruction

    data class ManualSelection(val face: CubeFace) : ScannerInstruction

    data class Retake(val face: CubeFace) : ScannerInstruction

    data object AllFacesScanned : ScannerInstruction

    data class Rotation(val from: CubeFace, val to: CubeFace) : ScannerInstruction
}

fun ScannerInstruction.toDisplayText(strings: AppStrings): String = when (this) {
    ScannerInstruction.Initial -> strings.scanInitialInstruction
    is ScannerInstruction.ManualSelection -> strings.scanManualInstruction(strings.faceName(face))
    is ScannerInstruction.Retake -> strings.scanRetakeInstruction(strings.faceName(face))
    ScannerInstruction.AllFacesScanned -> strings.scanAllFacesDone
    is ScannerInstruction.Rotation -> rotationPromptText(strings, from, to)
}

private fun rotationPromptText(strings: AppStrings, from: CubeFace, to: CubeFace): String {
    val target = strings.faceName(to)
    return when (from to to) {
        CubeFace.LEFT to CubeFace.UP,
        CubeFace.RIGHT to CubeFace.UP,
        CubeFace.BACK to CubeFace.UP -> strings.promptGreenThenTiltDown(target)

        CubeFace.LEFT to CubeFace.DOWN,
        CubeFace.RIGHT to CubeFace.DOWN,
        CubeFace.BACK to CubeFace.DOWN -> strings.promptGreenThenTiltUp(target)

        CubeFace.UP to CubeFace.DOWN,
        CubeFace.DOWN to CubeFace.UP -> strings.promptFlip180(target)

        CubeFace.FRONT to CubeFace.UP -> strings.promptTiltDown(target)
        CubeFace.FRONT to CubeFace.DOWN -> strings.promptTiltUp(target)
        CubeFace.UP to CubeFace.FRONT -> strings.promptTiltUp(target)
        CubeFace.DOWN to CubeFace.FRONT -> strings.promptTiltDown(target)

        else -> when (FaceAdjacencyGuide.getRotationDirection(from, to)) {
            GuideRotationDirection.ROTATE_LEFT -> strings.promptRotateLeft(target)
            GuideRotationDirection.ROTATE_RIGHT -> strings.promptRotateRight(target)
            GuideRotationDirection.TILT_DOWN -> strings.promptTiltDown(target)
            GuideRotationDirection.TILT_UP -> strings.promptTiltUp(target)
            GuideRotationDirection.FLIP_180 -> strings.promptFlip180(target)
            GuideRotationDirection.NONE -> strings.promptPlaceFace(target)
        }
    }
}
