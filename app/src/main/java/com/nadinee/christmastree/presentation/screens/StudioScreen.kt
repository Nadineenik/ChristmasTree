package com.nadinee.christmastree.presentation.screens

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nadinee.christmastree.graphics.ProceduralTreeCanvas
import com.nadinee.christmastree.presentation.theme.ChampagneGold
import com.nadinee.christmastree.presentation.theme.DarkForest
import com.nadinee.christmastree.presentation.theme.DeepEvergreen
import com.nadinee.christmastree.presentation.theme.MutedBurgundy
import com.nadinee.christmastree.presentation.theme.OnSurfaceMuted
import com.nadinee.christmastree.presentation.theme.OutlineEvergreen
import com.nadinee.christmastree.presentation.theme.OutlineGold
import com.nadinee.christmastree.presentation.theme.WarmCream
import com.nadinee.christmastree.presentation.viewmodel.StudioUiState

@Composable
fun StudioScreen(
    uiState: StudioUiState,
    onGenerateNew: (keepStyleAndPalette: Boolean) -> Unit,
    onOpenCustomize: () -> Unit,
    onSaveTree: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var keepStyleAndPalette by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkForest)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "CHRISTMAS STUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
                Text(
                    text = "Your Christmas Tree",
                    style = MaterialTheme.typography.displaySmall,
                    color = WarmCream
                )
                Text(
                    text = "Create your own little Christmas magic.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceMuted
                )
            }

            IconButton(
                onClick = onOpenGallery,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(DeepEvergreen)
                    .border(1.dp, OutlineEvergreen, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bookmarks,
                    contentDescription = "Open saved trees",
                    tint = WarmCream,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Main Procedural Tree Canvas (55-65% viewport centerpiece)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DeepEvergreen)
                .border(1.dp, OutlineEvergreen.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
        ) {
            ProceduralTreeCanvas(
                config = uiState.activeTree,
                settings = uiState.settings,
                onTap = { onGenerateNew(keepStyleAndPalette) }
            )

            // Subtle Procedural Seed & Style Pill
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(DarkForest.copy(alpha = 0.85f))
                    .border(1.dp, OutlineEvergreen, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Procedural",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
                Text(
                    text = uiState.activeTree.style.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmCream
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
                Text(
                    text = "#${uiState.activeTree.seed}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = ChampagneGold
                )
            }

            // Full-Screen Preview Button
            IconButton(
                onClick = onOpenPreview,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(DarkForest.copy(alpha = 0.85f))
                    .border(1.dp, OutlineEvergreen, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Fullscreen,
                    contentDescription = "Full screen preview",
                    tint = WarmCream,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Save Toast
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
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MutedBurgundy,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = uiState.toastMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkForest
                        )
                    }
                }
            }
        }

        // Primary Actions Dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Canvas · Tap to regenerate",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )

                Row(
                    modifier = Modifier.clickable { keepStyleAndPalette = !keepStyleAndPalette },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = keepStyleAndPalette,
                        onCheckedChange = { keepStyleAndPalette = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ChampagneGold,
                            checkmarkColor = DarkForest,
                            uncheckedColor = OutlineEvergreen
                        ),
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "Keep Style & Palette",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmCream
                    )
                }
            }

            Button(
                onClick = { onGenerateNew(keepStyleAndPalette) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = DarkForest
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Generate New Tree",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenCustomize,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, OutlineGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DeepEvergreen,
                        contentColor = WarmCream
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Customize",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onSaveTree,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, OutlineEvergreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DeepEvergreen,
                        contentColor = WarmCream
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BookmarkAdd,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Save Tree",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
