package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.atlas.VisualAtlasCatalog
import com.example.model.VisualFamily
import com.example.model.VisualTypeSpec
import com.example.ui.theme.AtlasBlue
import com.example.ui.theme.AtlasBlueBright
import com.example.ui.theme.AtlasBorder
import com.example.ui.theme.AtlasBoxFill
import com.example.ui.theme.AtlasGold
import com.example.ui.theme.AtlasGoldBg
import com.example.ui.theme.AtlasGoldBorder
import com.example.ui.theme.AtlasHeaderNavy
import com.example.ui.theme.AtlasLightBlue
import com.example.ui.theme.AtlasMagenta
import com.example.ui.theme.AtlasObsidian
import com.example.ui.theme.AtlasOrange
import com.example.ui.theme.AtlasPanel
import com.example.ui.theme.AtlasPanelAlt
import com.example.ui.theme.AtlasPink
import com.example.ui.theme.AtlasTeal
import com.example.ui.theme.AtlasTealBg
import com.example.ui.theme.AtlasTealBorder
import com.example.ui.theme.AtlasTextPrimary
import com.example.ui.theme.AtlasTextSecondary
import com.example.ui.theme.AtlasTextWhite
import com.example.ui.theme.AtlasViolet
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VisualAtlasScreen(
    pinnedVisualIds: Set<String>,
    onTogglePin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFamily by remember { mutableStateOf<VisualFamily?>(null) }

    val filteredVisuals = remember(selectedFamily) {
        if (selectedFamily == null) {
            VisualAtlasCatalog.visuals
        } else {
            VisualAtlasCatalog.visuals.filter { it.family == selectedFamily }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AtlasObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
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
                        text = "VISUAL NOTES ATLAS V2 · BLUEPRINTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = AtlasTeal
                    )
                    Text(
                        text = "Diagram Menu & Colour Key",
                        style = MaterialTheme.typography.headlineSmall,
                        color = AtlasTextWhite
                    )
                    Text(
                        text = "Pin any visual type to guarantee Gemini draws it as an inline SVG inside your generated A4 PDF.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtlasTextSecondary
                    )
                }
            }

            // 8-Color Diagram Legend Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AtlasPanel),
                    border = BorderStroke(1.dp, AtlasBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "UNIVERSAL DIAGRAM COLOUR CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = AtlasBlueBright
                        )
                        VisualAtlasCatalog.colourLegend.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { item ->
                                    val swatchColor = Color(android.graphics.Color.parseColor(item.hex))
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 4.dp)
                                                .size(10.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(swatchColor)
                                        )
                                        Column {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AtlasTextWhite
                                            )
                                            Text(
                                                text = item.meaning,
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
            }

            // Family Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFamily == null,
                        onClick = { selectedFamily = null },
                        label = { Text("All (${VisualAtlasCatalog.visuals.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = AtlasPanel,
                            labelColor = AtlasTextPrimary,
                            selectedContainerColor = AtlasHeaderNavy,
                            selectedLabelColor = AtlasTextWhite
                        )
                    )
                    VisualFamily.entries.forEach { family ->
                        val isSelected = selectedFamily == family
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFamily = if (isSelected) null else family },
                            label = { Text(family.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AtlasPanel,
                                labelColor = AtlasTextPrimary,
                                selectedContainerColor = AtlasHeaderNavy,
                                selectedLabelColor = AtlasTextWhite
                            )
                        )
                    }
                }
            }

            items(filteredVisuals, key = { it.id }) { spec ->
                val isPinned = spec.id in pinnedVisualIds
                VisualBlueprintCard(
                    spec = spec,
                    isPinned = isPinned,
                    onTogglePin = { onTogglePin(spec.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun VisualBlueprintCard(
    spec: VisualTypeSpec,
    isPinned: Boolean,
    onTogglePin: () -> Unit
) {
    val isUpgrade = spec.badge == "NEW UPGRADE"
    Card(
        colors = CardDefaults.cardColors(containerColor = AtlasPanel),
        border = BorderStroke(1.dp, if (isPinned) AtlasTeal else AtlasBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTogglePin() }
            .testTag("atlas_visual_card_${spec.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.family.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AtlasTeal
                    )
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = AtlasTextWhite
                    )
                }
                Surface(
                    color = if (isUpgrade) AtlasGoldBg else AtlasBoxFill,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isUpgrade) AtlasGoldBorder else AtlasBlue)
                ) {
                    Text(
                        text = spec.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUpgrade) AtlasGold else AtlasLightBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Crisp Compose Canvas Vector Schematic Preview (60fps, zero WebView scroll lag)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AtlasObsidian)
                    .padding(8.dp)
            ) {
                VisualSchematicCanvas(visualId = spec.id, modifier = Modifier.fillMaxSize())
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Best for: ${spec.bestFor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasLightBlue
                )
                Text(
                    text = spec.whyItHelps,
                    style = MaterialTheme.typography.bodySmall,
                    color = AtlasTextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    color = if (isPinned) AtlasTealBg else AtlasPanelAlt,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isPinned) AtlasTealBorder else AtlasBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTogglePin() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.Check else Icons.Outlined.PushPin,
                            contentDescription = if (isPinned) "Pinned to studio" else "Pin to studio",
                            tint = if (isPinned) AtlasTeal else AtlasLightBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isPinned) "Pinned for PDF" else "Pin to Studio",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPinned) AtlasTeal else AtlasTextWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualSchematicCanvas(visualId: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val strokeThin = Stroke(width = 2.4f)
        val strokeBold = Stroke(width = 3.5f)
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

        when (visualId) {
            "mind_map", "reaction_hub" -> {
                val colors = listOf(AtlasBlueBright, AtlasPink, AtlasTeal, AtlasGold, AtlasViolet, AtlasOrange)
                for (i in 0 until 6) {
                    val ang = (i * 60.0 - 90.0) * Math.PI / 180.0
                    val nx = cx + (w * 0.34f * cos(ang)).toFloat()
                    val ny = cy + (h * 0.34f * sin(ang)).toFloat()
                    drawLine(colors[i], Offset(cx, cy), Offset(nx, ny), strokeWidth = 3f)
                    drawRoundRect(
                        color = AtlasBoxFill,
                        topLeft = Offset(nx - 26f, ny - 11f),
                        size = Size(52f, 22f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = colors[i],
                        topLeft = Offset(nx - 26f, ny - 11f),
                        size = Size(52f, 22f),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = strokeThin
                    )
                }
                drawCircle(AtlasHeaderNavy, radius = 22f, center = Offset(cx, cy))
                drawCircle(
                    if (visualId == "reaction_hub") AtlasGold else AtlasBlueBright,
                    radius = 22f,
                    center = Offset(cx, cy),
                    style = strokeBold
                )
            }
            "two_pathway" -> {
                val leftX = w * 0.14f
                val rightX = w * 0.58f
                val boxW = w * 0.28f
                val boxH = h * 0.22f
                listOf(0.08f, 0.38f).forEach { yFrac ->
                    drawRoundRect(AtlasBoxFill, Offset(leftX, h * yFrac), Size(boxW, boxH), CornerRadius(8f, 8f))
                    drawRoundRect(AtlasBlueBright, Offset(leftX, h * yFrac), Size(boxW, boxH), CornerRadius(8f, 8f), style = strokeThin)
                    drawRoundRect(AtlasBoxFill, Offset(rightX, h * yFrac), Size(boxW, boxH), CornerRadius(8f, 8f))
                    drawRoundRect(AtlasPink, Offset(rightX, h * yFrac), Size(boxW, boxH), CornerRadius(8f, 8f), style = strokeThin)
                }
                drawLine(AtlasLightBlue, Offset(leftX + boxW, h * 0.49f), Offset(rightX, h * 0.49f), 2.5f, pathEffect = dashEffect)
                drawLine(AtlasLightBlue, Offset(leftX + boxW / 2f, h * 0.60f), Offset(cx - 24f, h * 0.72f), 2.5f)
                drawLine(AtlasLightBlue, Offset(rightX + boxW / 2f, h * 0.60f), Offset(cx + 24f, h * 0.72f), 2.5f)
                drawRoundRect(AtlasGoldBg, Offset(cx - w * 0.2f, h * 0.72f), Size(w * 0.4f, h * 0.22f), CornerRadius(8f, 8f))
                drawRoundRect(AtlasGold, Offset(cx - w * 0.2f, h * 0.72f), Size(w * 0.4f, h * 0.22f), CornerRadius(8f, 8f), style = strokeBold)
            }
            "scientific_graph" -> {
                drawLine(AtlasLightBlue, Offset(w * 0.12f, h * 0.86f), Offset(w * 0.9f, h * 0.86f), 2.6f)
                drawLine(AtlasLightBlue, Offset(w * 0.12f, h * 0.86f), Offset(w * 0.12f, h * 0.12f), 2.6f)
                val curve1 = Path().apply {
                    moveTo(w * 0.16f, h * 0.72f)
                    cubicTo(w * 0.34f, h * 0.72f, w * 0.40f, h * 0.16f, w * 0.52f, h * 0.16f)
                    cubicTo(w * 0.64f, h * 0.16f, w * 0.70f, h * 0.80f, w * 0.86f, h * 0.80f)
                }
                val curve2 = Path().apply {
                    moveTo(w * 0.16f, h * 0.72f)
                    cubicTo(w * 0.34f, h * 0.72f, w * 0.40f, h * 0.42f, w * 0.52f, h * 0.42f)
                    cubicTo(w * 0.64f, h * 0.42f, w * 0.70f, h * 0.80f, w * 0.86f, h * 0.80f)
                }
                drawPath(curve1, AtlasBlueBright, style = strokeBold)
                drawPath(curve2, AtlasTeal, style = Stroke(width = 3f, pathEffect = dashEffect))
                drawLine(AtlasGold, Offset(w * 0.52f, h * 0.16f), Offset(w * 0.52f, h * 0.72f), 2.4f)
                drawCircle(AtlasGold, 5f, Offset(w * 0.52f, h * 0.16f))
            }
            "reaction_mechanism" -> {
                val bondPath = Path().apply {
                    moveTo(w * 0.18f, h * 0.66f)
                    lineTo(w * 0.28f, h * 0.42f)
                    lineTo(w * 0.40f, h * 0.42f)
                }
                drawPath(bondPath, AtlasTextWhite, style = strokeBold)
                val curved = Path().apply {
                    moveTo(w * 0.12f, h * 0.44f)
                    quadraticTo(w * 0.22f, h * 0.14f, w * 0.28f, h * 0.38f)
                }
                drawPath(curved, AtlasMagenta, style = strokeBold)
                drawLine(AtlasBlueBright, Offset(w * 0.46f, h * 0.52f), Offset(w * 0.64f, h * 0.52f), 3.2f)
                val prodPath = Path().apply {
                    moveTo(w * 0.70f, h * 0.62f)
                    lineTo(w * 0.78f, h * 0.40f)
                    lineTo(w * 0.88f, h * 0.56f)
                }
                drawPath(prodPath, AtlasTeal, style = strokeBold)
            }
            "labelled_structure" -> {
                drawOval(AtlasBoxFill, Offset(w * 0.10f, h * 0.16f), Size(w * 0.46f, h * 0.68f))
                drawOval(AtlasBlueBright, Offset(w * 0.10f, h * 0.16f), Size(w * 0.46f, h * 0.68f), style = strokeBold)
                drawOval(AtlasPink, Offset(w * 0.16f, h * 0.26f), Size(w * 0.34f, h * 0.48f), style = strokeThin)
                listOf(0.26f, 0.50f, 0.74f).forEachIndexed { idx, yf ->
                    drawLine(AtlasBorder, Offset(w * 0.48f, h * yf), Offset(w * 0.66f, h * yf), 2f)
                    val col = listOf(AtlasLightBlue, AtlasTeal, AtlasGold)[idx]
                    drawRoundRect(col, Offset(w * 0.68f, h * yf - 6f), Size(w * 0.22f, 12f), CornerRadius(4f, 4f))
                }
            }
            "cycle_wheel" -> {
                val r = h * 0.38f
                val tl = Offset(cx - r, cy - r)
                val sz = Size(r * 2, r * 2)
                drawArc(AtlasHeaderNavy, -90f, 120f, true, tl, sz)
                drawArc(AtlasTealBg, 30f, 100f, true, tl, sz)
                drawArc(AtlasGoldBg, 130f, 80f, true, tl, sz)
                drawArc(AtlasPink.copy(alpha = 0.45f), 210f, 60f, true, tl, sz)
                drawCircle(AtlasObsidian, radius = r * 0.4f, center = Offset(cx, cy))
                drawCircle(AtlasGold, radius = 6f, center = Offset(cx + r * 0.85f, cy + r * 0.5f))
                drawCircle(AtlasGold, radius = 6f, center = Offset(cx - r * 0.5f, cy - r * 0.85f))
            }
            "comparison_card" -> {
                val colW = w * 0.38f
                listOf(0.10f, 0.40f, 0.70f).forEachIndexed { i, yf ->
                    val bColL = if (i == 0) AtlasBlueBright else AtlasBorder
                    val bColR = if (i == 0) AtlasPink else AtlasBorder
                    drawRoundRect(AtlasBoxFill, Offset(w * 0.06f, h * yf), Size(colW, h * 0.22f), CornerRadius(7f, 7f))
                    drawRoundRect(bColL, Offset(w * 0.06f, h * yf), Size(colW, h * 0.22f), CornerRadius(7f, 7f), style = strokeThin)
                    drawRoundRect(AtlasBoxFill, Offset(w * 0.56f, h * yf), Size(colW, h * 0.22f), CornerRadius(7f, 7f))
                    drawRoundRect(bColR, Offset(w * 0.56f, h * yf), Size(colW, h * 0.22f), CornerRadius(7f, 7f), style = strokeThin)
                    if (i > 0) drawCircle(AtlasGold, 4f, Offset(cx, h * (yf + 0.11f)))
                }
            }
            "matrix_2x2" -> {
                val qw = w * 0.36f
                val qh = h * 0.38f
                val quads = listOf(
                    Triple(Offset(w * 0.12f, h * 0.08f), AtlasTealBg, AtlasTeal),
                    Triple(Offset(w * 0.52f, h * 0.08f), AtlasPanelAlt, AtlasPink),
                    Triple(Offset(w * 0.12f, h * 0.54f), AtlasBoxFill, AtlasBlueBright),
                    Triple(Offset(w * 0.52f, h * 0.54f), AtlasGoldBg, AtlasOrange)
                )
                quads.forEach { (pos, fill, border) ->
                    drawRoundRect(fill, pos, Size(qw, qh), CornerRadius(8f, 8f))
                    drawRoundRect(border, pos, Size(qw, qh), CornerRadius(8f, 8f), style = strokeThin)
                }
            }
            "venn_diagram" -> {
                val r = h * 0.40f
                drawCircle(AtlasBlueBright.copy(alpha = 0.22f), r, Offset(cx - r * 0.55f, cy))
                drawCircle(AtlasBlueBright, r, Offset(cx - r * 0.55f, cy), style = strokeBold)
                drawCircle(AtlasPink.copy(alpha = 0.22f), r, Offset(cx + r * 0.55f, cy))
                drawCircle(AtlasPink, r, Offset(cx + r * 0.55f, cy), style = strokeBold)
                drawCircle(AtlasGold, 5f, Offset(cx, cy))
            }
            "timeline_strip" -> {
                drawLine(AtlasBlueBright, Offset(w * 0.08f, cy), Offset(w * 0.92f, cy), 3.4f)
                listOf(0.16f, 0.38f, 0.62f, 0.84f).forEachIndexed { i, xf ->
                    val x = w * xf
                    drawCircle(AtlasGold, 6.5f, Offset(x, cy))
                    val boxY = if (i % 2 == 0) cy - 32f else cy + 14f
                    drawRoundRect(AtlasBoxFill, Offset(x - 24f, boxY), Size(48f, 16f), CornerRadius(5f, 5f))
                    drawRoundRect(AtlasBorder, Offset(x - 24f, boxY), Size(48f, 16f), CornerRadius(5f, 5f), style = strokeThin)
                }
            }
            "answer_skeleton" -> {
                val specs = listOf(
                    Pair(0.14f, AtlasBlueBright),
                    Pair(0.26f, AtlasGold),
                    Pair(0.26f, AtlasTeal),
                    Pair(0.16f, AtlasViolet),
                    Pair(0.10f, AtlasPink)
                )
                var curX = w * 0.04f
                specs.forEach { (frac, col) ->
                    val bw = w * frac - 6f
                    drawRoundRect(AtlasBoxFill, Offset(curX, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(8f, 8f))
                    drawRoundRect(col, Offset(curX, h * 0.22f), Size(bw, h * 0.56f), CornerRadius(8f, 8f), style = strokeThin)
                    curX += bw + 6f
                }
            }
            "nested_circles" -> {
                val baseX = w * 0.32f
                drawCircle(AtlasBlueBright.copy(alpha = 0.16f), h * 0.42f, Offset(baseX, cy))
                drawCircle(AtlasBlueBright, h * 0.42f, Offset(baseX, cy), style = strokeThin)
                drawCircle(AtlasTeal.copy(alpha = 0.2f), h * 0.28f, Offset(baseX, cy + h * 0.14f))
                drawCircle(AtlasTeal, h * 0.28f, Offset(baseX, cy + h * 0.14f), style = strokeThin)
                drawCircle(AtlasGold.copy(alpha = 0.26f), h * 0.15f, Offset(baseX, cy + h * 0.27f))
                drawCircle(AtlasGold, h * 0.15f, Offset(baseX, cy + h * 0.27f), style = strokeBold)
                listOf(0.26f, 0.52f, 0.78f).forEach { yf ->
                    drawLine(AtlasBorder, Offset(baseX + h * 0.35f, h * yf), Offset(w * 0.86f, h * yf), 2f)
                }
            }
            else -> {
                // Gantt roadmap bars
                val bars = listOf(
                    Triple(0.12f, 0.28f, AtlasBlueBright),
                    Triple(0.26f, 0.34f, AtlasTeal),
                    Triple(0.42f, 0.26f, AtlasGold),
                    Triple(0.58f, 0.30f, AtlasPink)
                )
                bars.forEachIndexed { idx, (startF, lenF, col) ->
                    val y = h * (0.14f + idx * 0.21f)
                    drawRoundRect(col, Offset(w * startF, y), Size(w * lenF, 14f), CornerRadius(7f, 7f))
                }
            }
        }
    }
}
