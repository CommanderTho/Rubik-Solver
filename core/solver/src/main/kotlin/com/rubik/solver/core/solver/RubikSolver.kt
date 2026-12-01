package com.rubik.solver.core.solver

import com.rubik.solver.core.model.Move
import com.rubik.solver.core.model.RubikCubeState
import com.rubik.solver.core.model.SolvabilityVerifier
import com.rubik.solver.core.model.ValidationIssue

/**
 * Language-neutral solver engine failures, translated by the UI layer.
 */
enum class SolverError {
    SEARCH_DEPTH_LIMIT,
    SEARCH_TIMEOUT,
    UNKNOWN
}

sealed interface SolveResult {
    data class Success(
        val moves: List<Move>,
        val faceletString: String,
        val solveDurationMs: Long
    ) : SolveResult {
        val isAlreadySolved: Boolean get() = moves.isEmpty()
    }

    data class Failure(
        val messageVi: String,
        val validationIssue: ValidationIssue? = null,
        val solverError: SolverError? = null,
        val errorDetail: String? = null
    ) : SolveResult
}

interface RubikSolver : SolvabilityVerifier {
    suspend fun warmUp()
    suspend fun solve(
        state: RubikCubeState,
        maxSearchTimeMs: Long = DEFAULT_SEARCH_TIME_MS
    ): SolveResult
    suspend fun solveFacelets(
        faceletString: String,
        maxSearchTimeMs: Long = DEFAULT_SEARCH_TIME_MS
    ): SolveResult

    companion object {
        const val DEFAULT_SEARCH_TIME_MS = 2000L
        const val MIN_SEARCH_TIME_MS = 500L
        const val MAX_SEARCH_TIME_MS = 15000L
    }
}
