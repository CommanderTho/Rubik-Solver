package com.rubik.solver.core.solver

import com.rubik.solver.core.model.CubeValidator
import com.rubik.solver.core.model.Move
import com.rubik.solver.core.model.RubikCubeState
import com.rubik.solver.core.model.SolvabilityIssue
import com.rubik.solver.core.model.ValidationIssue
import com.rubik.solver.core.model.ValidationIssueType
import cs.min2phase.Search
import cs.min2phase.Tools
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Kociemba Two-Phase Algorithm implementation backed by Chen Shuang's `min2phase` engine.
 * Finds solutions typically <= 20 moves (HTM) in milliseconds once pruning tables are initialized.
 */
class KociembaRubikSolver(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : RubikSolver {

    override suspend fun warmUp() {
        withContext(dispatcher) {
            if (!Search.isInited()) {
                Search.init()
            }
        }
    }

    override fun verify(faceletString: String): SolvabilityIssue? {
        if (faceletString.length != RubikCubeState.TOTAL_STICKERS) {
            return SolvabilityIssue.INVALID_LENGTH
        }
        return when (Tools.verify(faceletString)) {
            0 -> null
            -1 -> SolvabilityIssue.COLOR_COUNT_MISMATCH
            -2 -> SolvabilityIssue.INVALID_EDGES
            -3 -> SolvabilityIssue.EDGE_FLIP_PARITY
            -4 -> SolvabilityIssue.INVALID_CORNERS
            -5 -> SolvabilityIssue.CORNER_TWIST_PARITY
            -6 -> SolvabilityIssue.PERMUTATION_PARITY
            else -> SolvabilityIssue.UNKNOWN
        }
    }

    override suspend fun solve(
        state: RubikCubeState,
        maxSearchTimeMs: Long
    ): SolveResult {
        val validation = CubeValidator.validate(state, solvabilityVerifier = this)
        if (!validation.isValid || validation.faceletString == null) {
            val issue = validation.issues.firstOrNull()
            return SolveResult.Failure(
                messageVi = issue?.messageVi ?: "Trạng thái khối Rubik chưa hợp lệ.",
                validationIssue = issue
            )
        }
        return solveFacelets(validation.faceletString!!, maxSearchTimeMs)
    }

    override suspend fun solveFacelets(
        faceletString: String,
        maxSearchTimeMs: Long
    ): SolveResult = withContext(dispatcher) {
        val verifyError = verify(faceletString)
        if (verifyError != null) {
            return@withContext SolveResult.Failure(
                messageVi = "Trạng thái Rubik không hợp lệ về mặt vật lý.",
                validationIssue = ValidationIssue(
                    type = ValidationIssueType.UNSOLVABLE_CUBE_PARITY,
                    messageVi = "Trạng thái Rubik không hợp lệ về mặt vật lý.",
                    solvabilityIssue = verifyError
                )
            )
        }

        if (isFaceletAlreadySolved(faceletString)) {
            return@withContext SolveResult.Success(
                moves = emptyList(),
                faceletString = faceletString,
                solveDurationMs = 0L
            )
        }

        val startTime = System.currentTimeMillis()
        if (!Search.isInited()) {
            Search.init()
        }

        val search = Search()
        // Provide probeMin to encourage finding shorter solutions on initial pass
        val probeMin = if (maxSearchTimeMs >= 3000L) 10_000L else 500L
        var raw = search.solution(faceletString, 21, 5_000_000L, probeMin, 0)
        if (raw.startsWith("Error 7") || raw.startsWith("Error 8")) {
            raw = search.solution(faceletString, 24, 10_000_000L, 0L, 0)
        }

        if (raw.startsWith("Error")) {
            return@withContext failureFor(raw)
        }

        var bestMoves = Move.parseSequence(raw)
        var bestRaw = raw

        // Iteratively search for strictly shorter solutions within time budget
        val sliceProbeMax = 500_000L
        val sliceProbeMin = 100L

        while (System.currentTimeMillis() - startTime < maxSearchTimeMs && bestMoves.size > 18) {
            val remainingMs = maxSearchTimeMs - (System.currentTimeMillis() - startTime)
            if (remainingMs < 50) break

            val nextRaw = search.next(sliceProbeMax, sliceProbeMin, 0)
            if (nextRaw.startsWith("Error 7")) {
                // No shorter solution exists in phase 1 search tree
                break
            }
            if (nextRaw.startsWith("Error")) {
                continue
            }
            val candidate = Move.parseSequence(nextRaw)
            if (candidate.isNotEmpty() && candidate.size < bestMoves.size) {
                bestMoves = candidate
                bestRaw = nextRaw
            }
        }

        val durationMs = System.currentTimeMillis() - startTime

        SolveResult.Success(
            moves = bestMoves,
            faceletString = faceletString,
            solveDurationMs = durationMs
        )
    }

    private fun isFaceletAlreadySolved(facelets: String): Boolean {
        for (faceIdx in 0 until 6) {
            val start = faceIdx * 9
            val center = facelets[start]
            for (offset in 1 until 9) {
                if (facelets[start + offset] != center) return false
            }
        }
        return true
    }

    private fun failureFor(rawError: String): SolveResult.Failure = when {
        rawError.contains("Error 7") -> SolveResult.Failure(
            messageVi = "Quá giới hạn độ sâu tìm kiếm.",
            solverError = SolverError.SEARCH_DEPTH_LIMIT
        )
        rawError.contains("Error 8") -> SolveResult.Failure(
            messageVi = "Hết thời gian tìm lời giải, vui lòng thử lại.",
            solverError = SolverError.SEARCH_TIMEOUT
        )
        else -> SolveResult.Failure(
            messageVi = "Không thể giải khối Rubik ($rawError).",
            solverError = SolverError.UNKNOWN,
            errorDetail = rawError
        )
    }
}
