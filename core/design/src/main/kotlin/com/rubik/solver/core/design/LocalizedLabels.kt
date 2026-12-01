package com.rubik.solver.core.design

import com.rubik.solver.core.model.Move
import com.rubik.solver.core.model.ValidationIssue
import com.rubik.solver.core.model.ValidationIssueType

/**
 * Turns the structured domain models into localized text.
 */

fun AppStrings.moveDescription(move: Move): String {
    val face = faceShortName(move.face)
    return when {
        move.notation.endsWith("2") -> moveHalfTurn(face)
        move.notation.endsWith("'") -> moveCounterClockwise(face)
        else -> moveClockwise(face)
    }
}

fun AppStrings.validationIssueMessage(issue: ValidationIssue): String = when (issue.type) {
    ValidationIssueType.INCOMPLETE_STICKERS ->
        incompleteStickers(issue.missingCount, 54 - issue.missingCount)

    ValidationIssueType.DUPLICATE_CENTER_COLORS ->
        duplicateCenters(issue.duplicateColors.joinToString(", ") { colorName(it) })

    ValidationIssueType.INVALID_COLOR_COUNT ->
        invalidColorCounts(
            issue.wrongColorCounts.entries.joinToString(", ") { (color, count) ->
                colorCountEntry(colorName(color), count)
            }
        )

    ValidationIssueType.UNSOLVABLE_CUBE_PARITY ->
        issue.solvabilityIssue?.let { solvabilityMessage(it) } ?: issue.messageVi
}
