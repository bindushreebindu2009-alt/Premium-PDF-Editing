package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.atlas.VisualAtlasCatalog
import com.example.model.AttachmentKind
import com.example.model.ReferenceAttachment
import com.example.model.StudyPlan
import com.example.model.SubjectPreset
import com.example.model.ThemeVariant
import com.example.pdf.ReferenceDocumentHelper
import com.example.ui.theme.AtlasBlue
import com.example.ui.theme.AtlasBlueBright
import com.example.ui.theme.AtlasBlueDeep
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
import com.example.ui.theme.AtlasPink
import com.example.ui.theme.AtlasTeal
import com.example.ui.theme.AtlasTealBg
import com.example.ui.theme.AtlasTealBorder
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasTextWhite
import com.example.viewmodel.GenerationUiState
import com.example.viewmodel.PlanUiState
import com.example.viewmodel.StudioUiState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StudioScreen(
    uiState: StudioUiState,
    onSelectSubject: (SubjectPreset) -> Unit,
    onExamLevelChange: (String) -> Unit,
    onTopicPromptChange: (String) -> Unit,
    onLoadSampleTopic: () -> Unit,
    onSelectThemeVariant: (ThemeVariant) -> Unit,
    onAttachUri: (android.net.Uri) -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onOpenAtlasTab: () -> Unit,
    onGeneratePlan: () -> Unit,
    onDismissPlan: () -> Unit,
    onGeneratePdf: (useApprovedPlan: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // Zero-permission Android SAF picker for PDFs and text/markdown syllabus files
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAttachUri(uri)
        }
    }

    // Zero-permission Android Photo Picker for handwritten notes / syllabus photos
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachUri(uri)
        }
    }

    val isBusy = uiState.generationState is GenerationUiState.Streaming ||
        uiState.planState is PlanUiState.Loading

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AtlasObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Studio Header Card
            StudioHeroHeader()

            // Subject Preset Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SUBJECT VISUAL ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = AtlasTeal
                    )
                    Text(
                        text = "Atlas V2 rules auto-applied",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextSecondary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectPreset.entries.forEach { preset ->
                        val selected = preset == uiState.selectedSubject
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSubject(preset) },
                            modifier = Modifier.testTag("subject_chip_${preset.name.lowercase()}"),
                            label = {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasPanel,
                                labelColor = AtlasTextPrimary,
                                selectedContainerColor = AtlasHeaderNavy,
                                selectedLabelColor = AtlasTextWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = AtlasBorder,
                                selectedBorderColor = AtlasBlue
                            )
                        )
                    }
                }
            }

            // Topic & Syllabus Prompt Card
            Card(
                colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                border = BorderStroke(1.dp, AtlasBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOPIC / SYLLABUS PROMPT",
                            style = MaterialTheme.typography.labelSmall,
                            color = AtlasBlueBright
                        )
                        TextButton(
                            onClick = onLoadSampleTopic,
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("load_sample_topic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = AtlasGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Use ${uiState.selectedSubject.shortTag} Example",
                                style = MaterialTheme.typography.labelMedium,
                                color = AtlasGold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.topicPrompt,
                        onValueChange = onTopicPromptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("topic_prompt_input"),
                        minLines = 3,
                        maxLines = 6,
                        enabled = !isBusy,
                        placeholder = {
                            Text(
                                text = "Paste syllabus lines, chapter name, or exact topics (e.g. ${uiState.selectedSubject.samplePrompt.take(78)}...)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AtlasTextSecondary
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtlasBlue,
                            unfocusedBorderColor = AtlasBorder,
                            focusedContainerColor = AtlasObsidian,
                            unfocusedContainerColor = AtlasObsidian,
                            focusedTextColor = AtlasTextWhite,
                            unfocusedTextColor = AtlasTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = uiState.examLevel,
                        onValueChange = onExamLevelChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_level_input"),
                        singleLine = true,
                        enabled = !isBusy,
                        label = { Text("Exam Level & Marks Pattern", color = AtlasLightBlue) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtlasBlue,
                            unfocusedBorderColor = AtlasBorder,
                            focusedContainerColor = AtlasObsidian,
                            unfocusedContainerColor = AtlasObsidian,
                            focusedTextColor = AtlasTextWhite,
                            unfocusedTextColor = AtlasTextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Reference Documents Input Card
            ReferenceDocumentsCard(
                attachments = uiState.attachments,
                isImporting = uiState.isImportingAttachment,
                enabled = !isBusy,
                onPickDocument = {
                    documentPickerLauncher.launch(
                        arrayOf("application/pdf", "text/plain", "text/markdown", "text/html")
                    )
                },
                onPickPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRemoveAttachment = onRemoveAttachment
            )

            // Pinned Diagrams & PDF Theme Card
            Card(
                colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                border = BorderStroke(1.dp, AtlasBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PINNED VISUALS & A4 THEME",
                            style = MaterialTheme.typography.labelSmall,
                            color = AtlasBlueBright
                        )
                        TextButton(
                            onClick = onOpenAtlasTab,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("browse_atlas_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = AtlasTeal,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Pick from Atlas (${uiState.pinnedVisualIds.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = AtlasTeal
                            )
                        }
                    }

                    // Show currently pinned visuals
                    val pinnedSpecs = VisualAtlasCatalog.visuals.filter { it.id in uiState.pinnedVisualIds }
                    if (pinnedSpecs.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pinnedSpecs.forEach { spec ->
                                Surface(
                                    color = AtlasBoxFill,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, AtlasBlueDeep)
                                ) {
                                    Text(
                                        text = spec.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AtlasLightBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Theme variant selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeVariant.entries.forEach { variant ->
                            val selected = uiState.themeVariant == variant
                            val borderColor = if (selected) AtlasTeal else AtlasBorder
                            val bg = if (selected) AtlasTealBg else AtlasPanelAlt
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isBusy) { onSelectThemeVariant(variant) }
                                    .testTag("theme_variant_${variant.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (variant == ThemeVariant.DARK_BLUE_PRO) {
                                            Icons.Outlined.Nightlight
                                        } else {
                                            Icons.Outlined.LightMode
                                        },
                                        contentDescription = null,
                                        tint = if (selected) AtlasTeal else AtlasTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = variant.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) AtlasTextWhite else AtlasTextPrimary
                                        )
                                        Text(
                                            text = if (variant == ThemeVariant.DARK_BLUE_PRO) "#0B0D12 A4" else "White A4",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AtlasTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Step 1 Plan-Before-Writing Preview Card (if active)
            when (val planState = uiState.planState) {
                is PlanUiState.Loading -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                        border = BorderStroke(1.dp, AtlasGoldBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = AtlasGold,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "Step 1 · Planning chapters & diagrams...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AtlasGold
                                )
                                Text(
                                    text = "Mapping every topic line to marks weightage and Atlas V2 visual types.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AtlasTextSecondary
                                )
                            }
                        }
                    }
                }
                is PlanUiState.Ready -> {
                    StudyPlanBlueprintCard(
                        plan = planState.plan,
                        enabled = !isBusy,
                        onDismiss = onDismissPlan,
                        onBuildFromPlan = { onGeneratePdf(true) }
                    )
                }
                is PlanUiState.Error -> {
                    ErrorBannerCard(message = planState.message)
                }
                PlanUiState.Idle -> Unit
            }

            // Step 2 Streaming Progress or Error Card
            when (val genState = uiState.generationState) {
                is GenerationUiState.Streaming -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                        border = BorderStroke(1.dp, AtlasBlue),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BUILDING VISUAL NOTES & A4 PDF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AtlasTeal
                                )
                                Text(
                                    text = "${genState.svgCount} SVGs · ${genState.charsReceived / 1000.0f}k chars".let {
                                        "${genState.svgCount} SVGs · ${String.format("%.1fk", genState.charsReceived / 1000f)}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AtlasGold
                                )
                            }
                            Text(
                                text = genState.stageLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = AtlasTextWhite
                            )
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = AtlasTeal,
                                trackColor = AtlasBoxFill
                            )
                            Text(
                                text = "Once HTML & inline SVGs finish streaming, your directly rendered Dark-Blue A4 PDF will compile automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AtlasTextSecondary
                            )
                        }
                    }
                }
                is GenerationUiState.Error -> {
                    ErrorBannerCard(message = genState.message)
                }
                GenerationUiState.Idle -> Unit
            }

            // Primary Action Row: Plan First + Generate Visual PDF
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onGeneratePlan,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, AtlasGoldBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(54.dp)
                        .testTag("plan_first_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schema,
                        contentDescription = null,
                        tint = AtlasGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_plan_first),
                        style = MaterialTheme.typography.labelLarge,
                        color = AtlasGold
                    )
                }

                Button(
                    onClick = { onGeneratePdf(uiState.planState is PlanUiState.Ready) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AtlasBlue,
                        contentColor = AtlasTextWhite,
                        disabledContainerColor = AtlasHeaderNavy
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.58f)
                        .height(54.dp)
                        .testTag("generate_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_generate_pdf),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StudioHeroHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AtlasHeaderNavy, AtlasPanel, AtlasObsidian)
                )
            )
            .border(1.dp, AtlasBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Custom Atlas V2 Radial Constellation Badge
            Canvas(modifier = Modifier.size(56.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension * 0.44f
                val innerR = size.minDimension * 0.24f
                val nodeColors = listOf(AtlasGold, AtlasPink, AtlasTeal, AtlasBlueBright, AtlasGold, AtlasPink, AtlasTeal, AtlasBlueBright)
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * Math.PI / 180.0
                    val end = Offset(
                        center.x + (outerR * cos(angle)).toFloat(),
                        center.y + (outerR * sin(angle)).toFloat()
                    )
                    drawLine(
                        color = AtlasBorder,
                        start = center,
                        end = end,
                        strokeWidth = 2f
                    )
                    drawCircle(
                        color = nodeColors[i],
                        radius = if (i % 2 == 0) 4.2f else 3.2f,
                        center = end
                    )
                }
                drawCircle(color = AtlasBoxFill, radius = innerR, center = center)
                drawCircle(
                    color = AtlasTeal,
                    radius = innerR,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VISUAL NOTES ATLAS V2",
                    style = MaterialTheme.typography.labelSmall,
                    color = AtlasTeal
                )
                Text(
                    text = stringResource(R.string.studio_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AtlasTextWhite
                )
                Text(
                    text = stringResource(R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasLightBlue
                )
            }
        }
    }
}

@Composable
private fun ReferenceDocumentsCard(
    attachments: List<ReferenceAttachment>,
    isImporting: Boolean,
    enabled: Boolean,
    onPickDocument: () -> Unit,
    onPickPhoto: () -> Unit,
    onRemoveAttachment: (String) -> Unit
) {
    val totalBytes = attachments.sumOf { it.sizeBytes }
    Card(
        colors = CardDefaults.cardColors(containerColor = AtlasPanel),
        border = BorderStroke(1.dp, AtlasBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REFERENCE DOCUMENTS INPUT",
                    style = MaterialTheme.typography.labelSmall,
                    color = AtlasBlueBright
                )
                if (attachments.isNotEmpty()) {
                    Text(
                        text = "${attachments.size} attached · ${ReferenceDocumentHelper.formatBytes(totalBytes)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AtlasTeal
                    )
                }
            }

            Text(
                text = "Attach syllabus PDFs, textbook pages, handwritten notes photos, or text files to ground every diagram and definition.",
                style = MaterialTheme.typography.bodySmall,
                color = AtlasTextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPickDocument,
                    enabled = enabled && !isImporting,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AtlasBlueDeep),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("attach_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = null,
                        tint = AtlasBlueBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_attach_pdf),
                        style = MaterialTheme.typography.labelLarge,
                        color = AtlasTextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onPickPhoto,
                    enabled = enabled && !isImporting,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AtlasTealBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("attach_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = null,
                        tint = AtlasTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_attach_photo),
                        style = MaterialTheme.typography.labelLarge,
                        color = AtlasTextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = isImporting) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = AtlasBlue,
                    trackColor = AtlasBoxFill
                )
            }

            if (attachments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    attachments.forEach { att ->
                        val icon = when (att.kind) {
                            AttachmentKind.PDF -> Icons.Filled.PictureAsPdf
                            AttachmentKind.IMAGE -> Icons.Filled.Image
                            AttachmentKind.TEXT -> Icons.AutoMirrored.Filled.Article
                        }
                        val accent = when (att.kind) {
                            AttachmentKind.PDF -> AtlasPink
                            AttachmentKind.IMAGE -> AtlasTeal
                            AttachmentKind.TEXT -> AtlasBlueBright
                        }
                        Surface(
                            color = AtlasPanelAlt,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AtlasBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AtlasBoxFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = att.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AtlasTextWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val meta = buildString {
                                        append(att.kind.name)
                                        if (att.pageCount != null) append(" · ${att.pageCount} pages")
                                        append(" · ${ReferenceDocumentHelper.formatBytes(att.sizeBytes)}")
                                    }
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AtlasTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveAttachment(att.id) },
                                    enabled = enabled
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.cd_remove_attachment),
                                        tint = AtlasTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyPlanBlueprintCard(
    plan: StudyPlan,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onBuildFromPlan: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AtlasGoldBg),
        border = BorderStroke(1.dp, AtlasGoldBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP 1 PLAN · READY TO RENDER",
                    style = MaterialTheme.typography.labelSmall,
                    color = AtlasGold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss study plan",
                        tint = AtlasTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = plan.documentTitle,
                style = MaterialTheme.typography.titleLarge,
                color = AtlasTextWhite
            )
            Text(
                text = plan.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AtlasLightBlue
            )

            plan.chapters.forEachIndexed { cIdx, chapter ->
                Surface(
                    color = AtlasPanel,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AtlasBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Chapter ${cIdx + 1}: ${chapter.chapterTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            color = AtlasBlueBright
                        )
                        chapter.subtopics.forEach { st ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = st.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AtlasTextWhite,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${st.visualType} · ${st.figureCaption}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AtlasTeal
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = AtlasGoldBg,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, AtlasGoldBorder)
                                ) {
                                    Text(
                                        text = st.marksTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AtlasGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onBuildFromPlan,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AtlasTeal,
                    contentColor = AtlasObsidian
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("build_from_plan_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Build Full Visual PDF from This Plan",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AtlasErrorBg),
        border = BorderStroke(1.dp, AtlasErrorRed),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "GENERATION ERROR",
                style = MaterialTheme.typography.labelSmall,
                color = AtlasErrorRed
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = AtlasTextPrimary
            )
        }
    }
}
