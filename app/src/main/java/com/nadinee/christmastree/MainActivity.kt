package com.nadinee.christmastree

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nadinee.christmastree.presentation.components.StudioBottomBar
import com.nadinee.christmastree.presentation.components.StudioDestination
import com.nadinee.christmastree.presentation.screens.CustomizeScreen
import com.nadinee.christmastree.presentation.screens.PreviewShareScreen
import com.nadinee.christmastree.presentation.screens.SavedTreesScreen
import com.nadinee.christmastree.presentation.screens.SettingsScreen
import com.nadinee.christmastree.presentation.screens.StudioScreen
import com.nadinee.christmastree.presentation.theme.ChristmasStudioTheme
import com.nadinee.christmastree.presentation.theme.DarkForest
import com.nadinee.christmastree.presentation.theme.DeepEvergreen
import com.nadinee.christmastree.presentation.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(DarkForest.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(DeepEvergreen.toArgb())
        )
        setContent {
            ChristmasStudioTheme {
                ChristmasStudioApp()
            }
        }
    }
}

private object Routes {
    const val STUDIO = "studio"
    const val CUSTOMIZE = "customize"
    const val GALLERY = "gallery"
    const val SETTINGS = "settings"
    const val PREVIEW = "preview"
}

@Composable
fun ChristmasStudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.STUDIO
    val context = LocalContext.current

    val showBottomBar = currentRoute in setOf(
        StudioDestination.STUDIO.route,
        StudioDestination.MY_TREES.route,
        StudioDestination.SETTINGS.route
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = Routes.STUDIO
            ) {
                composable(Routes.STUDIO) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    StudioScreen(
                        uiState = uiState,
                        onGenerateNew = viewModel::generateNewTree,
                        onOpenCustomize = { navController.navigate(Routes.CUSTOMIZE) },
                        onSaveTree = viewModel::saveCurrentTreeToFavorites,
                        onOpenGallery = {
                            navController.navigate(Routes.GALLERY) {
                                popUpTo(Routes.STUDIO) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenPreview = { navController.navigate(Routes.PREVIEW) }
                    )
                }

                composable(Routes.CUSTOMIZE) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    CustomizeScreen(
                        uiState = uiState,
                        onUpdateTree = viewModel::updateTree,
                        onRandomizeSeed = viewModel::randomizeSeed,
                        onBack = { navController.popBackStack() },
                        onOpenPreview = { navController.navigate(Routes.PREVIEW) }
                    )
                }

                composable(Routes.GALLERY) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    SavedTreesScreen(
                        uiState = uiState,
                        onOpenTree = { saved ->
                            viewModel.openSavedTree(saved)
                            navController.navigate(Routes.STUDIO) {
                                popUpTo(Routes.STUDIO) { inclusive = true }
                            }
                        },
                        onEditTree = { saved ->
                            viewModel.openSavedTree(saved)
                            navController.navigate(Routes.CUSTOMIZE)
                        },
                        onShareTree = { saved ->
                            viewModel.openSavedTree(saved)
                            navController.navigate(Routes.PREVIEW)
                        },
                        onDeleteTree = { saved ->
                            viewModel.deleteSavedTree(saved.id)
                        },
                        onOpenStudio = {
                            navController.navigate(Routes.STUDIO) {
                                popUpTo(Routes.STUDIO) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.SETTINGS) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    SettingsScreen(
                        uiState = uiState,
                        onUpdateSettings = viewModel::updateSettings,
                        onClearSavedTrees = viewModel::clearAllSavedTrees
                    )
                }

                composable(Routes.PREVIEW) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    PreviewShareScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onReturnToCustomize = {
                            navController.navigate(Routes.CUSTOMIZE) {
                                launchSingleTop = true
                            }
                        },
                        onShareImage = { config ->
                            viewModel.shareTree(config) { intent ->
                                context.startActivity(intent)
                            }
                        },
                        onSaveToGallery = { config ->
                            viewModel.saveTreeImageToGallery(config)
                        }
                    )
                }
            }
        }

        if (showBottomBar) {
            StudioBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.STUDIO) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
