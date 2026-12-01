package com.rubik.solver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rubik.solver.core.design.AppBackdrop
import com.rubik.solver.core.design.LocalAppSettings
import com.rubik.solver.core.design.LocalAppStrings
import com.rubik.solver.core.design.RubikSolverTheme
import com.rubik.solver.core.design.SettingsRepository
import com.rubik.solver.core.design.stringsFor
import com.rubik.solver.feature.editor.EditorScreen
import com.rubik.solver.feature.editor.EditorViewModel
import com.rubik.solver.feature.scanner.ScannerScreen
import com.rubik.solver.feature.scanner.ScannerViewModel
import com.rubik.solver.feature.solver3d.Solver3DScreen
import com.rubik.solver.feature.solver3d.Solver3DViewModel
import com.rubik.solver.ui.settings.SettingsDialog

private object Routes {
    const val SCANNER = "scanner"
    const val EDITOR = "editor"
    const val SOLVER_3D = "solver3d"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsRepository = remember { SettingsRepository(context) }
            val settings by settingsRepository.settings.collectAsState()
            var showSettings by rememberSaveable { mutableStateOf(false) }

            CompositionLocalProvider(
                LocalAppSettings provides settings,
                LocalAppStrings provides stringsFor(settings.language)
            ) {
                RubikSolverTheme(style = settings.themeStyle) {
                    AppBackdrop {
                        val navController = rememberNavController()
                        val scannerViewModel: ScannerViewModel = viewModel()
                        val editorViewModel: EditorViewModel = viewModel()
                        val solver3DViewModel: Solver3DViewModel = viewModel()

                        NavHost(
                            navController = navController,
                            startDestination = Routes.SCANNER,
                            enterTransition = {
                                fadeIn(tween(280)) + slideInHorizontally(tween(320)) { it / 10 }
                            },
                            exitTransition = {
                                fadeOut(tween(180))
                            },
                            popEnterTransition = {
                                fadeIn(tween(280)) + slideInHorizontally(tween(320)) { -it / 10 }
                            },
                            popExitTransition = {
                                fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 10 }
                            }
                        ) {
                            composable(Routes.SCANNER) {
                                ScannerScreen(
                                    viewModel = scannerViewModel,
                                    onProceedToEditor = { scannedState, lowConfidence ->
                                        editorViewModel.loadState(scannedState, lowConfidence)
                                        navController.navigate(Routes.EDITOR)
                                    },
                                    onOpenSettings = { showSettings = true }
                                )
                            }

                            composable(Routes.EDITOR) {
                                EditorScreen(
                                    viewModel = editorViewModel,
                                    onBackToScanner = { navController.popBackStack() },
                                    onNavigateToSolver3D = { validatedState, solveSuccess ->
                                        solver3DViewModel.loadSolution(
                                            initialState = validatedState,
                                            moves = solveSuccess.moves,
                                            solveDurationMs = solveSuccess.solveDurationMs
                                        )
                                        navController.navigate(Routes.SOLVER_3D)
                                    }
                                )
                            }

                            composable(Routes.SOLVER_3D) {
                                Solver3DScreen(
                                    viewModel = solver3DViewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        if (showSettings) {
                            SettingsDialog(
                                settings = settings,
                                onLanguageSelected = settingsRepository::setLanguage,
                                onThemeStyleSelected = settingsRepository::setThemeStyle,
                                onDismiss = { showSettings = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
