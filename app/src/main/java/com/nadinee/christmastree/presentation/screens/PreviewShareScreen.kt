package com.nadinee.christmastree.presentation.screens

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nadinee.christmastree.domain.model.TreeConfig
import com.nadinee.christmastree.graphics.ProceduralTreeCanvas
import com.nadinee.christmastree.presentation.theme.ChampagneGold
import com.nadinee.christmastree.presentation.theme.DarkForest
import com.nadinee.christmastree.presentation.theme.DeepEvergreen
import com.nadinee.christmastree.presentation.theme.OnSurfaceMuted
import com.nadinee.christmastree.presentation.theme.OutlineEvergreen
import com.nadinee.christmastree.presentation.theme.OutlineGold
import com.nadinee.christmastree.presentation.theme.WarmCream
import com.nadinee.christmastree.presentation.viewmodel.StudioUiState

@Composable
fun PreviewShareScreen(
    uiState: StudioUiState,
    onBack: () -> Unit,
    onReturnToCustomize: () -> Unit,
    onShareImage: (TreeConfig) -> Unit,
    onSaveToGallery: (TreeConfig) -> Unit
) {
    var snowOn by remember(uiState.activeTree.snowfallEnabled) {
        mutableStateOf(uiState.activeTree.snowfallEnabled)
    }
    val previewConfig = remember(uiState.activeTree, snowOn) {
        uiState.activeTree.copy(snowfallEnabled = snowOn)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkForest)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimal Preview Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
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
                text = "STUDIO PREVIEW",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )

            IconButton(
                onClick = { snowOn = !snowOn },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(DeepEvergreen)
                    .border(
                        1.dp,
                        if (snowOn) OutlineGold else OutlineEvergreen,
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Filled.AcUnit,
                    contentDescription = "Toggle snowfall",
                    tint = if (snowOn) ChampagneGold else OnSurfaceMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Full-Screen Clean Tree Showcase
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepEvergreen)
                .border(1.dp, OutlineEvergreen.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
        ) {
            ProceduralTreeCanvas(
                config = previewConfig,
                settings = uiState.settings
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(DarkForest.copy(alpha = 0.85f))
                    .border(1.dp, OutlineEvergreen, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = previewConfig.style.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmCream
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
                Text(
                    text = "#${previewConfig.seed}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = ChampagneGold
                )
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = uiState.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = WarmCream,
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = uiState.toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkForest,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Export & Return Actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onShareImage(previewConfig) },
                    enabled = !uiState.isExporting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = DarkForest
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.IosShare,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Share Image",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { onSaveToGallery(previewConfig) },
                    enabled = !uiState.isExporting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, OutlineGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DeepEvergreen,
                        contentColor = WarmCream
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Save Gallery",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TextButton(
                onClick = onReturnToCustomize,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Return to Customization",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceMuted
                )
            }
        }
    }
}
