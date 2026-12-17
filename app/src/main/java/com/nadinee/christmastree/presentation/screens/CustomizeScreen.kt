package com.nadinee.christmastree.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.nadinee.christmastree.domain.model.BranchDensity
import com.nadinee.christmastree.domain.model.BranchLength
import com.nadinee.christmastree.domain.model.LightPalette
import com.nadinee.christmastree.domain.model.OrnamentDistribution
import com.nadinee.christmastree.domain.model.OrnamentType
import com.nadinee.christmastree.domain.model.SnowIntensity
import com.nadinee.christmastree.domain.model.TreeConfig
import com.nadinee.christmastree.domain.model.TreeHeight
import com.nadinee.christmastree.domain.model.TreePalette
import com.nadinee.christmastree.domain.model.TreeStyle
import com.nadinee.christmastree.domain.model.TreeSymmetry
import com.nadinee.christmastree.domain.model.TreeWidth
import com.nadinee.christmastree.graphics.ProceduralTreeCanvas
import com.nadinee.christmastree.presentation.components.CreamSegmentedControl
import com.nadinee.christmastree.presentation.components.CreamSliderControl
import com.nadinee.christmastree.presentation.components.CreamToggleRow
import com.nadinee.christmastree.presentation.components.formatOneDecimal
import com.nadinee.christmastree.presentation.theme.ChampagneGold
import com.nadinee.christmastree.presentation.theme.DarkForest
import com.nadinee.christmastree.presentation.theme.DeepEvergreen
import com.nadinee.christmastree.presentation.theme.OnCreamMuted
import com.nadinee.christmastree.presentation.theme.OnSurfaceMuted
import com.nadinee.christmastree.presentation.theme.OutlineEvergreen
import com.nadinee.christmastree.presentation.theme.WarmCream
import com.nadinee.christmastree.presentation.viewmodel.StudioUiState
import kotlin.math.roundToInt

private enum class CustomizeTab(val label: String, val icon: ImageVector) {
    SHAPE("Shape", Icons.Filled.Park),
    STYLE("Style", Icons.Filled.AutoAwesome),
    ORNAMENTS("Ornaments", Icons.Filled.Redeem),
    PALETTE("Palette", Icons.Filled.Palette),
    LIGHTS("Lights", Icons.Filled.Lightbulb),
    SNOW("Snow", Icons.Filled.AcUnit)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    uiState: StudioUiState,
    onUpdateTree: ((TreeConfig) -> TreeConfig) -> Unit,
    onRandomizeSeed: () -> Unit,
    onBack: () -> Unit,
    onOpenPreview: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(CustomizeTab.SHAPE) }
    val config = uiState.activeTree
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var previewSize by remember { mutableStateOf(IntSize.Zero) }

    fun updateZoom(targetZoom: Float, panDelta: Offset = Offset.Zero) {
        val nextZoom = targetZoom.coerceIn(1f, 3f)
        if (nextZoom <= 1.01f) {
            zoom = 1f
            pan = Offset.Zero
        } else {
            val maxPanX = (previewSize.width * (nextZoom - 1f)) / 2f
            val maxPanY = (previewSize.height * (nextZoom - 1f)) / 2f
            zoom = nextZoom
            pan = Offset(
                x = (pan.x + panDelta.x).coerceIn(-maxPanX, maxPanX),
                y = (pan.y + panDelta.y).coerceIn(-maxPanY, maxPanY)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkForest)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        // Contextual Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(DeepEvergreen)
                    .border(1.dp, OutlineEvergreen, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Studio",
                    tint = WarmCream,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = "Customize Your Tree",
                style = MaterialTheme.typography.headlineSmall,
                color = WarmCream
            )

            Button(
                onClick = onOpenPreview,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = DarkForest
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = "Preview",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Live Canvas Preview with Pinch/Double-Tap Zoom & Controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepEvergreen)
                .border(1.dp, OutlineEvergreen.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .onSizeChanged { previewSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, panChange, zoomChange, _ ->
                        updateZoom(zoom * zoomChange, panChange)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (zoom > 1.2f) {
                                updateZoom(1f)
                            } else {
                                updateZoom(2.1f)
                            }
                        }
                    )
                }
        ) {
            ProceduralTreeCanvas(
                config = config,
                settings = uiState.settings,
                modifier = Modifier.graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = pan.x
                    translationY = pan.y
                }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(DarkForest.copy(alpha = 0.85f))
                    .border(1.dp, OutlineEvergreen, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "${config.style.displayName} · ${config.palette.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmCream
                )
            }

            // Zoom Controls Pill (bottom-right)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(DarkForest.copy(alpha = 0.88f))
                    .border(1.dp, OutlineEvergreen, CircleShape)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(enabled = zoom > 1.05f) { updateZoom(zoom - 0.5f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Zoom out",
                        tint = if (zoom > 1.05f) WarmCream else OnSurfaceMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = "${zoom.formatOneDecimal()}x",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = if (zoom > 1.05f) ChampagneGold else OnSurfaceMuted,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { updateZoom(1f) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(enabled = zoom < 2.95f) { updateZoom(zoom + 0.5f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Zoom in",
                        tint = if (zoom < 2.95f) ChampagneGold else OnSurfaceMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(DarkForest.copy(alpha = 0.85f))
                    .border(1.dp, OutlineEvergreen, CircleShape)
                    .clickable(onClick = onRandomizeSeed)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shuffle,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Randomize",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CustomizeTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                Surface(
                    onClick = { selectedTab = tab },
                    shape = CircleShape,
                    color = if (isSelected) ChampagneGold else DeepEvergreen,
                    border = if (isSelected) null else BorderStroke(1.dp, OutlineEvergreen)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (isSelected) DarkForest else OnSurfaceMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) DarkForest else OnSurfaceMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Active Tab Panel
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                CustomizeTab.SHAPE -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmCream
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CreamSegmentedControl(
                                label = "Tree Height",
                                options = TreeHeight.entries.map { it to it.displayName },
                                selected = config.height,
                                onSelect = { h -> onUpdateTree { it.copy(height = h) } }
                            )
                            CreamSegmentedControl(
                                label = "Tree Width",
                                options = TreeWidth.entries.map { it to it.displayName },
                                selected = config.width,
                                onSelect = { w -> onUpdateTree { it.copy(width = w) } }
                            )
                            CreamSegmentedControl(
                                label = "Branch Density",
                                options = BranchDensity.entries.map { it to it.displayName },
                                selected = config.density,
                                onSelect = { d -> onUpdateTree { it.copy(density = d) } }
                            )
                            CreamSegmentedControl(
                                label = "Branch Length",
                                options = BranchLength.entries.map { it to it.displayName },
                                selected = config.branchLength,
                                onSelect = { l -> onUpdateTree { it.copy(branchLength = l) } }
                            )
                            CreamSegmentedControl(
                                label = "Tree Symmetry",
                                options = TreeSymmetry.entries.map { it to it.displayName },
                                selected = config.symmetry,
                                onSelect = { s -> onUpdateTree { it.copy(symmetry = s) } }
                            )
                        }
                    }
                }

                CustomizeTab.STYLE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TreeStyle.entries.chunked(2).forEach { rowStyles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowStyles.forEach { style ->
                                    val selected = config.style == style
                                    Surface(
                                        onClick = { onUpdateTree { it.copy(style = style) } },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (selected) WarmCream else DeepEvergreen,
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) ChampagneGold else OutlineEvergreen
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = when (style) {
                                                    TreeStyle.SNOWY_TREE -> Icons.Filled.AcUnit
                                                    TreeStyle.FANTASY_TREE -> Icons.Filled.AutoAwesome
                                                    else -> Icons.Filled.Park
                                                },
                                                contentDescription = null,
                                                tint = if (selected) DeepEvergreen else ChampagneGold
                                            )
                                            Text(
                                                text = style.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) DarkForest else WarmCream
                                            )
                                            Text(
                                                text = style.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (selected) OnCreamMuted else OnSurfaceMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomizeTab.ORNAMENTS -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmCream
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CreamSliderControl(
                                label = "Ornament Quantity",
                                valueText = config.ornamentQty.toString(),
                                value = config.ornamentQty.toFloat(),
                                valueRange = 0f..48f,
                                onValueChange = { qty ->
                                    onUpdateTree { it.copy(ornamentQty = qty.roundToInt()) }
                                }
                            )

                            CreamSliderControl(
                                label = "Ornament Size",
                                valueText = "${config.ornamentSize.formatOneDecimal()}x",
                                value = config.ornamentSize,
                                valueRange = 0.6f..1.5f,
                                onValueChange = { sz ->
                                    onUpdateTree { it.copy(ornamentSize = sz) }
                                }
                            )

                            CreamSegmentedControl(
                                label = "Ornament Distribution",
                                options = OrnamentDistribution.entries.map { it to it.displayName },
                                selected = config.ornamentDistribution,
                                onSelect = { dist ->
                                    onUpdateTree { it.copy(ornamentDistribution = dist) }
                                }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Ornament Styles",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DarkForest
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OrnamentType.entries.forEach { orn ->
                                        val active = orn in config.ornamentTypes
                                        Surface(
                                            onClick = {
                                                onUpdateTree { prev ->
                                                    val next = if (active && prev.ornamentTypes.size > 1) {
                                                        prev.ornamentTypes - orn
                                                    } else {
                                                        prev.ornamentTypes + orn
                                                    }
                                                    prev.copy(ornamentTypes = next)
                                                }
                                            },
                                            shape = CircleShape,
                                            color = if (active) ChampagneGold else DeepEvergreen
                                        ) {
                                            Text(
                                                text = orn.displayName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (active) DarkForest else WarmCream,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomizeTab.PALETTE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TreePalette.entries.forEach { pal ->
                            val selected = config.palette == pal
                            Surface(
                                onClick = { onUpdateTree { it.copy(palette = pal) } },
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) WarmCream else DeepEvergreen,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) ChampagneGold else OutlineEvergreen
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pal.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) DarkForest else WarmCream
                                        )
                                        Text(
                                            text = pal.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) OnCreamMuted else OnSurfaceMuted
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        pal.swatchArgbs.forEach { argb ->
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(argb))
                                                    .border(1.dp, OutlineEvergreen, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CustomizeTab.LIGHTS -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmCream
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CreamToggleRow(
                                title = "Fairy Lights Enabled",
                                checked = config.lightsEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateTree { it.copy(lightsEnabled = enabled) }
                                }
                            )

                            CreamSliderControl(
                                label = "Light Density",
                                valueText = config.lightDensity.toString(),
                                value = config.lightDensity.toFloat(),
                                valueRange = 8f..60f,
                                onValueChange = { d ->
                                    onUpdateTree { it.copy(lightDensity = d.roundToInt()) }
                                }
                            )

                            CreamSliderControl(
                                label = "Light Brightness",
                                valueText = "${(config.lightBrightness * 100).roundToInt()}%",
                                value = config.lightBrightness * 100f,
                                valueRange = 30f..100f,
                                onValueChange = { b ->
                                    onUpdateTree { it.copy(lightBrightness = b / 100f) }
                                }
                            )

                            CreamSegmentedControl(
                                label = "Light Palette",
                                options = LightPalette.entries.map { it to it.displayName },
                                selected = config.lightPalette,
                                onSelect = { lp -> onUpdateTree { it.copy(lightPalette = lp) } }
                            )

                            CreamToggleRow(
                                title = "Twinkling Animation",
                                checked = config.lightsTwinkle,
                                onCheckedChange = { twinkle ->
                                    onUpdateTree { it.copy(lightsTwinkle = twinkle) }
                                }
                            )
                        }
                    }
                }

                CustomizeTab.SNOW -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmCream
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CreamToggleRow(
                                title = "Snow on Branches",
                                checked = config.snowOnBranches,
                                onCheckedChange = { snow ->
                                    onUpdateTree { it.copy(snowOnBranches = snow) }
                                }
                            )

                            CreamToggleRow(
                                title = "Background Snowfall",
                                checked = config.snowfallEnabled,
                                onCheckedChange = { fall ->
                                    onUpdateTree { it.copy(snowfallEnabled = fall) }
                                }
                            )

                            CreamSegmentedControl(
                                label = "Snow Intensity",
                                options = SnowIntensity.entries.map { it to it.displayName },
                                selected = config.snowIntensity,
                                onSelect = { intensity ->
                                    onUpdateTree { it.copy(snowIntensity = intensity) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
