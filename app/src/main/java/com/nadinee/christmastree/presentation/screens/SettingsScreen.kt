package com.nadinee.christmastree.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.nadinee.christmastree.R
import com.nadinee.christmastree.domain.model.StudioSettings
import com.nadinee.christmastree.presentation.components.CreamToggleRow
import com.nadinee.christmastree.presentation.theme.ChampagneGold
import com.nadinee.christmastree.presentation.theme.DarkForest
import com.nadinee.christmastree.presentation.theme.DeepEvergreen
import com.nadinee.christmastree.presentation.theme.MutedBurgundy
import com.nadinee.christmastree.presentation.theme.OnSurfaceMuted
import com.nadinee.christmastree.presentation.theme.OutlineEvergreen
import com.nadinee.christmastree.presentation.theme.OutlineGold
import com.nadinee.christmastree.presentation.theme.SnowWhite
import com.nadinee.christmastree.presentation.theme.WarmCream
import com.nadinee.christmastree.presentation.viewmodel.StudioUiState

@Composable
fun SettingsScreen(
    uiState: StudioUiState,
    onUpdateSettings: ((StudioSettings) -> StudioSettings) -> Unit,
    onClearSavedTrees: () -> Unit,
    modifier: Modifier = Modifier
) {
    var clearedFeedback by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkForest)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column(
            modifier = Modifier.padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "PREFERENCES",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )
            Text(
                text = "Studio Settings",
                style = MaterialTheme.typography.displaySmall,
                color = WarmCream
            )
            Text(
                text = "Calm motion, offline storage, and studio defaults.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceMuted
            )
        }

        // Animations & Motion Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = WarmCream
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Animations & Motion",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DarkForest
                )

                CreamToggleRow(
                    title = "Twinkling Fairy Lights",
                    subtitle = "Subtle independent brightness phases",
                    checked = uiState.settings.twinklingLights,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(twinklingLights = checked) }
                    }
                )

                CreamToggleRow(
                    title = "Background Snowfall",
                    subtitle = "Gentle looping winter particles",
                    checked = uiState.settings.backgroundSnowfall,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(backgroundSnowfall = checked) }
                    }
                )

                CreamToggleRow(
                    title = "Reduce All Motion",
                    subtitle = "Static tree & lights without animation",
                    checked = uiState.settings.reduceMotion,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(reduceMotion = checked) }
                    }
                )
            }
        }

        // Offline Storage Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DeepEvergreen,
            border = BorderStroke(1.dp, OutlineEvergreen)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline Storage",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCream
                        )
                        Text(
                            text = "100% offline · ${uiState.savedTrees.size} saved locally via DataStore",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.OfflinePin,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                }

                Button(
                    onClick = {
                        onClearSavedTrees()
                        clearedFeedback = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MutedBurgundy,
                        contentColor = SnowWhite
                    )
                ) {
                    Text(
                        text = if (clearedFeedback) "Saved Trees Cleared" else "Clear All Saved Trees",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // App Info Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DeepEvergreen,
            border = BorderStroke(1.dp, OutlineEvergreen.copy(alpha = 0.6f)),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.studio_avatar),
                        contentDescription = "Christmas Studio icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(1.dp, OutlineGold, CircleShape)
                    )
                    Column {
                        Text(
                            text = "Christmas Tree Generator",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmCream
                        )
                        Text(
                            text = "Christmas Coding Challenge — Day 17",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceMuted
                        )
                    }
                }
                Text(
                    text = "v1.0",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = ChampagneGold
                )
            }
        }
    }
}
