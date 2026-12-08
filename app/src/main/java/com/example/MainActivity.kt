package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ColorPickerSheet
import com.example.ui.screens.LibraryExportScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.ColorStudioTheme
import com.example.viewmodel.ThemeStudioViewModel

private const val ROUTE_STUDIO = "studio"
private const val ROUTE_PREVIEW = "preview"
private const val ROUTE_LIBRARY = "library"

private data class NavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(
        route = ROUTE_STUDIO,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Rounded.Palette,
        unselectedIcon = Icons.Outlined.Palette
    ),
    NavItem(
        route = ROUTE_PREVIEW,
        labelRes = R.string.nav_preview,
        selectedIcon = Icons.Rounded.Visibility,
        unselectedIcon = Icons.Outlined.Visibility
    ),
    NavItem(
        route = ROUTE_LIBRARY,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ColorStudioApp()
        }
    }
}

@Composable
fun ColorStudioApp(
    viewModel: ThemeStudioViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.statusBannerAr) {
        val message = uiState.statusBannerAr
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatus()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ColorStudioTheme(config = uiState.config) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                navItems.forEach { item ->
                                    val selected = currentDestination?.hierarchy?.any {
                                        it.route == item.route
                                    } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        modifier = Modifier.testTag("nav_tab_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                navItems.forEach { item ->
                                    val selected = currentDestination?.hierarchy?.any {
                                        it.route == item.route
                                    } == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        modifier = Modifier.testTag("nav_rail_${item.route}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_STUDIO,
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxSize()
                            ) {
                                composable(ROUTE_STUDIO) {
                                    StudioScreen(
                                        uiState = uiState,
                                        onSelectThemeMode = viewModel::setThemeMode,
                                        onSelectEditingPalette = viewModel::setEditingDarkPalette,
                                        onSyncOppositeMode = viewModel::syncOppositePalette,
                                        onSelectHarmony = viewModel::setHarmonyType,
                                        onGenerateFromSeed = viewModel::generateFromSeed,
                                        onCornerRadiusChanged = viewModel::updateCornerRadius,
                                        onSelectGroupFilter = viewModel::selectGroupFilter,
                                        onEditRole = viewModel::openColorEditor,
                                        onResetTheme = viewModel::resetToDefault
                                    )
                                }
                                composable(ROUTE_PREVIEW) {
                                    PreviewScreen(
                                        uiState = uiState,
                                        onSelectThemeMode = viewModel::setThemeMode
                                    )
                                }
                                composable(ROUTE_LIBRARY) {
                                    LibraryExportScreen(
                                        uiState = uiState,
                                        onApplyPreset = viewModel::applyPreset,
                                        onDeleteCustomPreset = viewModel::deleteCustomPreset,
                                        onOpenSaveDialog = viewModel::openSavePresetDialog,
                                        onCloseSaveDialog = viewModel::closeSavePresetDialog,
                                        onSavePreset = viewModel::saveCurrentAsPreset,
                                        onSelectExportFormat = viewModel::setExportFormat,
                                        onCopiedCode = {
                                            viewModel.showMessage(
                                                context.getString(R.string.copied_feedback)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                val editingRole = uiState.activeEditorRole
                if (editingRole != null) {
                    ColorPickerSheet(
                        role = editingRole,
                        currentScheme = uiState.editingScheme,
                        onColorChanged = { argb, autoFix ->
                            viewModel.updateRoleColor(editingRole, argb, autoFix)
                        },
                        onAutoFixContrast = {
                            viewModel.autoFixContrastForRole(editingRole)
                        },
                        onDismiss = viewModel::closeColorEditor
                    )
                }
            }
        }
    }
}
