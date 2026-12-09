package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtlasDocumentEntity
import com.example.model.SubjectPreset
import com.example.pdf.AtlasPdfEngine
import com.example.ui.theme.AtlasBlue
import com.example.ui.theme.AtlasBlueBright
import com.example.ui.theme.AtlasBorder
import com.example.ui.theme.AtlasBoxFill
import com.example.ui.theme.AtlasErrorRed
import com.example.ui.theme.AtlasGold
import com.example.ui.theme.AtlasGoldBg
import com.example.ui.theme.AtlasGoldBorder
import com.example.ui.theme.AtlasHeaderNavy
import com.example.ui.theme.AtlasLightBlue
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasPanel
import com.example.ui.theme.AtlasTeal
import com.example.ui.theme.AtlasTealBg
import com.example.ui.theme.AtlasTealBorder
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasTextWhite
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    documents: List<AtlasDocumentEntity>,
    onOpenDocument: (AtlasDocumentEntity) -> Unit,
    onDeleteDocument: (AtlasDocumentEntity) -> Unit,
    onStartNewInStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AtlasObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        if (documents.isEmpty()) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AtlasPanel),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        tint = AtlasBlueBright,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Rendered PDFs Yet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AtlasTextWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Enter a topic and attach optional reference PDFs or photos in Studio to compile your first Dark Blue Pro Visual Notes PDF.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtlasTextSecondary
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onStartNewInStudio,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AtlasBlue,
                        contentColor = AtlasTextWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("empty_library_create_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create First Visual PDF",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "GENERATED PDF ARCHIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = AtlasTeal
                        )
                        Text(
                            text = "Saved Visual Notes (${documents.size})",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AtlasTextWhite
                        )
                    }
                }

                items(documents, key = { it.id }) { doc ->
                    val subject = runCatching { SubjectPreset.valueOf(doc.subjectKey) }
                        .getOrDefault(SubjectPreset.GENERAL_ACADEMIC)
                    val pdfExists = doc.pdfFilePath?.let { File(it).exists() } == true
                    val dateLabel = dateFormatter.format(Date(doc.updatedAt))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                        border = BorderStroke(1.dp, AtlasBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDocument(doc) }
                            .testTag("library_doc_card_${doc.id}")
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
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = AtlasHeaderNavy,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = subject.shortTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AtlasTextWhite,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = if (pdfExists) AtlasTealBg else AtlasGoldBg,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, if (pdfExists) AtlasTealBorder else AtlasGoldBorder)
                                    ) {
                                        Text(
                                            text = if (pdfExists) "A4 PDF · ${doc.pageCount}p" else "HTML Ready",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (pdfExists) AtlasTeal else AtlasGold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AtlasTextSecondary
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = doc.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AtlasTextWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = doc.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AtlasLightBlue,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${doc.svgCount} SVG diagrams · ${doc.tableCount} tables · ${doc.boxCount} boxes",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AtlasTextSecondary
                                )
                                Row {
                                    if (pdfExists) {
                                        IconButton(
                                            onClick = {
                                                val path = doc.pdfFilePath ?: return@IconButton
                                                AtlasPdfEngine.shareFile(
                                                    context = context,
                                                    file = File(path),
                                                    mimeType = "application/pdf",
                                                    title = "Share ${doc.title} (PDF)"
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = stringResource(R.string.action_share_pdf),
                                                tint = AtlasTeal
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteDocument(doc) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_document),
                                            tint = AtlasErrorRed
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
}
