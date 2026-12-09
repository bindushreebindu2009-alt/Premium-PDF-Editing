package com.example

import android.graphics.Color
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.DocumentWorkspaceScreen
import com.example.ui.LibraryScreen
import com.example.ui.StudioScreen
import com.example.ui.VisualAtlasScreen
import com.example.ui.theme.AtlasBlue
import com.example.ui.theme.AtlasHeaderNavy
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasPanel
import com.example.ui.theme.AtlasPdfTheme
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasTextWhite
import com.example.viewmodel.AtlasViewModel

private enum class MainTab {
    STUDIO,
    ATLAS,
    LIBRARY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        // Enable full-document WebView drawing so direct multi-page A4 PDF rendering never drops tiles.
        WebView.enableSlowWholeDocumentDraw()

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            AtlasPdfTheme {
                AtlasPdfApp()
            }
        }
    }
}

@Composable
private fun AtlasPdfApp(
    viewModel: AtlasViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedDocuments by viewModel.savedDocuments.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(MainTab.STUDIO) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.transientToast) {
        val msg = uiState.transientToast
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val activeDoc = uiState.activeDocument
    if (activeDoc != null) {
        DocumentWorkspaceScreen(
            activeState = activeDoc,
            onBack = { viewModel.closeActiveDocument() },
            onRenderPdf = { webView -> viewModel.renderActiveDocumentToPdf(webView) },
            onToggleTheme = { viewModel.toggleActiveDocumentTheme() },
            onExportPdfToUri = { uri -> viewModel.exportActivePdfToUri(uri) },
            onExportHtmlToUri = { uri -> viewModel.exportActiveHtmlToUri(uri) },
            onAppendDiagram = { instruction, visualId ->
                viewModel.appendDiagramOrRefinement(instruction, visualId)
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = AtlasObsidian,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                NavigationBar(
                    containerColor = AtlasPanel,
                    contentColor = AtlasTextWhite
                ) {
                    NavigationBarItem(
                        selected = currentTab == MainTab.STUDIO,
                        onClick = { currentTab = MainTab.STUDIO },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.STUDIO) {
                                    Icons.Filled.AutoAwesome
                                } else {
                                    Icons.Outlined.AutoAwesome
                                },
                                contentDescription = stringResource(R.string.tab_studio)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_studio)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AtlasBlue,
                            selectedTextColor = AtlasTextWhite,
                            indicatorColor = AtlasHeaderNavy,
                            unselectedIconColor = AtlasTextSecondary,
                            unselectedTextColor = AtlasTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_studio")
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.ATLAS,
                        onClick = { currentTab = MainTab.ATLAS },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.ATLAS) {
                                    Icons.Filled.Hub
                                } else {
                                    Icons.Outlined.Hub
                                },
                                contentDescription = stringResource(R.string.tab_atlas)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_atlas)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AtlasBlue,
                            selectedTextColor = AtlasTextWhite,
                            indicatorColor = AtlasHeaderNavy,
                            unselectedIconColor = AtlasTextSecondary,
                            unselectedTextColor = AtlasTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_atlas")
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.LIBRARY,
                        onClick = { currentTab = MainTab.LIBRARY },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.LIBRARY) {
                                    Icons.Filled.FolderCopy
                                } else {
                                    Icons.Outlined.FolderCopy
                                },
                                contentDescription = stringResource(R.string.tab_library)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_library)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AtlasBlue,
                            selectedTextColor = AtlasTextWhite,
                            indicatorColor = AtlasHeaderNavy,
                            unselectedIconColor = AtlasTextSecondary,
                            unselectedTextColor = AtlasTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_library")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.STUDIO -> StudioScreen(
                        uiState = uiState,
                        onSelectSubject = viewModel::selectSubject,
                        onExamLevelChange = viewModel::updateExamLevel,
                        onTopicPromptChange = viewModel::updateTopicPrompt,
                        onLoadSampleTopic = viewModel::applySampleTopicForCurrentSubject,
                        onSelectThemeVariant = viewModel::selectThemeVariant,
                        onAttachUri = viewModel::importReferenceUri,
                        onRemoveAttachment = viewModel::removeAttachment,
                        onOpenAtlasTab = { currentTab = MainTab.ATLAS },
                        onGeneratePlan = viewModel::generatePlan,
                        onDismissPlan = viewModel::dismissPlan,
                        onGeneratePdf = viewModel::generateVisualNotesDocument
                    )
                    MainTab.ATLAS -> VisualAtlasScreen(
                        pinnedVisualIds = uiState.pinnedVisualIds,
                        onTogglePin = viewModel::togglePinnedVisual
                    )
                    MainTab.LIBRARY -> LibraryScreen(
                        documents = savedDocuments,
                        onOpenDocument = viewModel::openSavedDocument,
                        onDeleteDocument = viewModel::deleteSavedDocument,
                        onStartNewInStudio = { currentTab = MainTab.STUDIO }
                    )
                }
            }
        }
    }
}
