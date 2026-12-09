package com.example.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.atlas.VisualAtlasCatalog
import com.example.model.ThemeVariant
import com.example.pdf.AtlasPdfEngine
import com.example.ui.theme.AtlasBlue
import com.example.ui.theme.AtlasBlueBright
import com.example.ui.theme.AtlasBorder
import com.example.ui.theme.AtlasBoxFill
import com.example.ui.theme.AtlasErrorBg
import com.example.ui.theme.AtlasErrorRed
import com.example.ui.theme.AtlasGold
import com.example.ui.theme.AtlasGoldBg
import com.example.ui.theme.AtlasGoldBorder
import com.example.ui.theme.AtlasHeaderNavy
import com.example.ui.theme.AtlasLightBlue
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasPanel
import com.example.ui.theme.AtlasPanelAlt
import com.example.ui.theme.AtlasTeal
import com.example.ui.theme.AtlasTealBg
import com.example.ui.theme.AtlasTealBorder
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasTextWhite
import com.example.viewmodel.ActiveDocumentState
import java.io.File

private enum class WorkspaceTab {
    LIVE_HTML,
    PDF_QA_PAGES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentWorkspaceScreen(
    activeState: ActiveDocumentState,
    onBack: () -> Unit,
    onRenderPdf: (WebView) -> Unit,
    onToggleTheme: () -> Unit,
    onExportPdfToUri: (android.net.Uri) -> Unit,
    onExportHtmlToUri: (android.net.Uri) -> Unit,
    onAppendDiagram: (instruction: String, visualId: String?) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(WorkspaceTab.LIVE_HTML) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedVersion by remember(activeState.document.id) { mutableIntStateOf(-1) }
    var showRefineSheet by remember { mutableStateOf(false) }
    var zoomedPageIndex by remember { mutableStateOf<Int?>(null) }

    BackHandler {
        if (zoomedPageIndex != null) {
            zoomedPageIndex = null
        } else {
            onBack()
        }
    }

    val safeSlug = remember(activeState.document.title) {
        activeState.document.title
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(36)
            .ifBlank { "atlas_visual_notes" }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) onExportPdfToUri(uri)
    }

    val saveHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) onExportHtmlToUri(uri)
    }

    val isDarkDoc = activeState.document.themeVariantKey == ThemeVariant.DARK_BLUE_PRO.name
    val pdfReady = activeState.document.pdfFilePath?.let { File(it).exists() } == true

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AtlasObsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AtlasPanel)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("workspace_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = AtlasTextWhite
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeState.document.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = AtlasTextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeState.document.svgCount} SVGs · ${activeState.document.tableCount} Tables · ${if (pdfReady) "${activeState.document.pageCount} A4 Pages" else "Rendering PDF..."}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTeal
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("workspace_theme_toggle")
                ) {
                    Icon(
                        imageVector = if (isDarkDoc) Icons.Outlined.Nightlight else Icons.Outlined.LightMode,
                        contentDescription = "Switch PDF theme",
                        tint = AtlasGold
                    )
                }
                IconButton(
                    onClick = { webViewRef?.let(onRenderPdf) },
                    enabled = !activeState.isRenderingPdf && webViewRef != null,
                    modifier = Modifier.testTag("workspace_rerender_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.action_render_pdf),
                        tint = AtlasBlueBright
                    )
                }
            }

            // Segmented Switcher: Live HTML Preview vs Rendered PDF Pages (Visual QA)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AtlasPanel)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkspaceModePill(
                    label = "Live HTML & SVG",
                    selected = selectedTab == WorkspaceTab.LIVE_HTML,
                    onClick = { selectedTab = WorkspaceTab.LIVE_HTML },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_live_html")
                )
                WorkspaceModePill(
                    label = if (activeState.pdfQaPages.isNotEmpty()) {
                        "Rendered PDF QA (${activeState.pdfQaPages.size}p)"
                    } else {
                        "Rendered PDF QA"
                    },
                    selected = selectedTab == WorkspaceTab.PDF_QA_PAGES,
                    onClick = { selectedTab = WorkspaceTab.PDF_QA_PAGES },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_pdf_qa")
                )
            }

            if (activeState.isRenderingPdf || activeState.isRefining) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = AtlasTeal,
                    trackColor = AtlasBoxFill
                )
            }

            // Status / Error Banner
            if (activeState.errorMessage != null) {
                Surface(
                    color = AtlasErrorBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = activeState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasErrorRed,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            } else if (activeState.statusMessage != null) {
                Surface(
                    color = AtlasPanelAlt,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = activeState.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasLightBlue,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Main Content Area (keep WebView attached so PDF rendering always has a valid layout surface!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AtlasHtmlWebView(
                    html = activeState.fullHtml,
                    htmlVersion = activeState.htmlVersion,
                    isDarkDoc = isDarkDoc,
                    lastLoadedVersion = lastLoadedVersion,
                    onLoadedVersionUpdated = { lastLoadedVersion = it },
                    onWebViewReady = { wv -> webViewRef = wv },
                    onPageFinishedForVersion = { wv ->
                        if (activeState.needsAutoPdfRender && !activeState.isRenderingPdf) {
                            onRenderPdf(wv)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (selectedTab == WorkspaceTab.PDF_QA_PAGES) {
                    PdfVisualQaOverlay(
                        activeState = activeState,
                        onTriggerRender = { webViewRef?.let(onRenderPdf) },
                        onTapPage = { idx -> zoomedPageIndex = idx },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AtlasObsidian)
                    )
                }
            }

            // Bottom Export, Print, Share & Refine Dock
            Surface(
                color = AtlasPanel,
                border = BorderStroke(1.dp, AtlasBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { savePdfLauncher.launch("$safeSlug.pdf") },
                            enabled = pdfReady && !activeState.isRenderingPdf,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AtlasBlue,
                                contentColor = AtlasTextWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_save_pdf),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = {
                                val path = activeState.document.pdfFilePath ?: return@Button
                                AtlasPdfEngine.shareFile(
                                    context = context,
                                    file = File(path),
                                    mimeType = "application/pdf",
                                    title = "Share ${activeState.document.title} (PDF)"
                                )
                            },
                            enabled = pdfReady && !activeState.isRenderingPdf,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AtlasTeal,
                                contentColor = AtlasObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_share_pdf),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showRefineSheet = true },
                            enabled = !activeState.isRefining,
                            border = BorderStroke(1.dp, AtlasGoldBorder),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("refine_add_diagram_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddCircleOutline,
                                contentDescription = null,
                                tint = AtlasGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_refine_visuals),
                                style = MaterialTheme.typography.labelMedium,
                                color = AtlasGold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                webViewRef?.let { wv ->
                                    AtlasPdfEngine.launchSystemPrintPdf(
                                        context = context,
                                        webView = wv,
                                        jobName = activeState.document.title
                                    )
                                }
                            },
                            enabled = webViewRef != null,
                            border = BorderStroke(1.dp, AtlasBorder),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("system_print_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Print,
                                contentDescription = null,
                                tint = AtlasLightBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_print_pdf),
                                style = MaterialTheme.typography.labelMedium,
                                color = AtlasTextPrimary
                            )
                        }

                        OutlinedButton(
                            onClick = { saveHtmlLauncher.launch("$safeSlug.html") },
                            border = BorderStroke(1.dp, AtlasBorder),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("export_html_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Code,
                                contentDescription = null,
                                tint = AtlasTeal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_export_html),
                                style = MaterialTheme.typography.labelMedium,
                                color = AtlasTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Pinch-to-Zoom PDF Page Inspector Modal
        val activeZoomIdx = zoomedPageIndex
        if (activeZoomIdx != null && activeZoomIdx in activeState.pdfQaPages.indices) {
            ZoomablePdfPageViewer(
                bitmap = activeState.pdfQaPages[activeZoomIdx],
                pageNumber = activeZoomIdx + 1,
                totalPages = activeState.pdfQaPages.size,
                onDismiss = { zoomedPageIndex = null }
            )
        }

        // Refine / Add Diagram Bottom Sheet
        if (showRefineSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            var refinePrompt by remember { mutableStateOf("") }
            var selectedVisualId by remember { mutableStateOf<String?>(null) }

            ModalBottomSheet(
                onDismissRequest = { showRefineSheet = false },
                sheetState = sheetState,
                containerColor = AtlasPanel,
                contentColor = AtlasTextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ADD-ON DIAGRAM STUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = AtlasGold
                    )
                    Text(
                        text = "Append a Bespoke SVG Diagram & Update PDF",
                        style = MaterialTheme.typography.titleLarge,
                        color = AtlasTextWhite
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VisualAtlasCatalog.visuals.forEach { spec ->
                            val isSelected = selectedVisualId == spec.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedVisualId = if (isSelected) null else spec.id },
                                label = { Text(spec.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = AtlasObsidian,
                                    labelColor = AtlasTextPrimary,
                                    selectedContainerColor = AtlasHeaderNavy,
                                    selectedLabelColor = AtlasTextWhite
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = refinePrompt,
                        onValueChange = { refinePrompt = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("refine_diagram_input"),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = {
                            Text(
                                text = "e.g. Add a 2-circle Venn comparing DNA vs RNA, or draw a detailed Daniell cell apparatus with E°cell calculation",
                                color = AtlasTextSecondary
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtlasGold,
                            unfocusedBorderColor = AtlasBorder,
                            focusedContainerColor = AtlasObsidian,
                            unfocusedContainerColor = AtlasObsidian,
                            focusedTextColor = AtlasTextWhite,
                            unfocusedTextColor = AtlasTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (refinePrompt.isNotBlank()) {
                                onAppendDiagram(refinePrompt.trim(), selectedVisualId)
                                showRefineSheet = false
                            }
                        },
                        enabled = refinePrompt.isNotBlank() && !activeState.isRefining,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AtlasGold,
                            contentColor = AtlasObsidian
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_refine_diagram_button")
                    ) {
                        Text(
                            text = "Generate Diagram & Re-Render PDF",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun WorkspaceModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) AtlasHeaderNavy else AtlasObsidian,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) AtlasBlue else AtlasBorder),
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AtlasTextWhite else AtlasTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun AtlasHtmlWebView(
    html: String,
    htmlVersion: Int,
    isDarkDoc: Boolean,
    lastLoadedVersion: Int,
    onLoadedVersionUpdated: (Int) -> Unit,
    onWebViewReady: (WebView) -> Unit,
    onPageFinishedForVersion: (WebView) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestOnPageFinished by rememberUpdatedState(onPageFinishedForVersion)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(
                    if (isDarkDoc) android.graphics.Color.parseColor("#0B0D12")
                    else android.graphics.Color.WHITE
                )
                settings.apply {
                    javaScriptEnabled = true
                    builtInZoomControls = true
                    displayZoomControls = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    domStorageEnabled = true
                }
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (view != null) {
                            latestOnPageFinished(view)
                        }
                    }
                }
                onWebViewReady(this)
            }
        },
        update = { webView ->
            webView.setBackgroundColor(
                if (isDarkDoc) android.graphics.Color.parseColor("#0B0D12")
                else android.graphics.Color.WHITE
            )
            if (lastLoadedVersion != htmlVersion) {
                onLoadedVersionUpdated(htmlVersion)
                webView.loadDataWithBaseURL(
                    "https://atlas-local.internal/",
                    html,
                    "text/html",
                    "utf-8",
                    null
                )
            }
        }
    )
}

@Composable
private fun PdfVisualQaOverlay(
    activeState: ActiveDocumentState,
    onTriggerRender: () -> Unit,
    onTapPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Automated Atlas V2 Quality Checklist Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                border = BorderStroke(1.dp, AtlasBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "STEP 7 · VISUAL QA CHECKLIST",
                        style = MaterialTheme.typography.labelSmall,
                        color = AtlasTeal
                    )
                    activeState.qualityChecks.forEach { check ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (check.passed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (check.passed) AtlasTeal else AtlasGold,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Column {
                                Text(
                                    text = check.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AtlasTextWhite
                                )
                                Text(
                                    text = check.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AtlasTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeState.isRenderingPdf) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = AtlasTeal)
                        Text(
                            text = "Compiling A4 PDF & rasterizing pages for Visual QA...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AtlasLightBlue
                        )
                    }
                }
            }
        } else if (activeState.pdfQaPages.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                    border = BorderStroke(1.dp, AtlasBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = AtlasBlueBright,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Render your A4 PDF to inspect every page here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AtlasTextPrimary
                        )
                        Button(onClick = onTriggerRender) {
                            Text(stringResource(R.string.action_render_pdf))
                        }
                    }
                }
            }
        } else {
            itemsIndexed(activeState.pdfQaPages) { index, bitmap ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "A4 PAGE ${index + 1} OF ${activeState.pdfQaPages.size}" +
                                if (index == 0) " · COVER" else if (index == 1) " · TOC & LEGEND" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = AtlasLightBlue
                        )
                        Text(
                            text = "Tap to zoom",
                            style = MaterialTheme.typography.bodySmall,
                            color = AtlasTeal
                        )
                    }
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Rendered PDF Page ${index + 1}",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(595f / 842f)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, AtlasBorder, RoundedCornerShape(10.dp))
                            .clickable { onTapPage(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomablePdfPageViewer(
    bitmap: Bitmap,
    pageNumber: Int,
    totalPages: Int,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.94f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 4f)
                        scale = nextScale
                        offset = if (nextScale > 1f) offset + pan else Offset.Zero
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Zoomed PDF Page $pageNumber",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = AtlasPanel,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AtlasBorder)
            ) {
                Text(
                    text = "Page $pageNumber / $totalPages · Pinch to zoom",
                    style = MaterialTheme.typography.labelMedium,
                    color = AtlasTextWhite,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Surface(
                color = AtlasPanel,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AtlasBorder)
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close zoomed page",
                        tint = AtlasTextWhite
                    )
                }
            }
        }
    }
}
