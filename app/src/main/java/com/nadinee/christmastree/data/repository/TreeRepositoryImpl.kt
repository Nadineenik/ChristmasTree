package com.nadinee.christmastree.data.repository

import com.nadinee.christmastree.data.local.StudioDataStore
import com.nadinee.christmastree.domain.model.SavedTree
import com.nadinee.christmastree.domain.model.StudioSettings
import com.nadinee.christmastree.domain.model.TreeConfig
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TreeRepositoryImpl(
    private val dataStore: StudioDataStore
) : TreeRepository {

    override val activeTree: Flow<TreeConfig> = dataStore.activeTreeFlow
    override val savedTrees: Flow<List<SavedTree>> = dataStore.savedTreesFlow
    override val settings: Flow<StudioSettings> = dataStore.settingsFlow

    override suspend fun saveActiveTree(config: TreeConfig) {
        dataStore.saveActiveTree(config)
    }

    override suspend fun saveFavoriteTree(config: TreeConfig, currentSaved: List<SavedTree>) {
        val sanitized = config.sanitized()
        val alreadyExists = currentSaved.any {
            it.config.seed == sanitized.seed &&
                    it.config.style == sanitized.style &&
                    it.config.palette == sanitized.palette
        }
        if (alreadyExists) return

        val dateLabel = SimpleDateFormat("MMM d", Locale.US).format(Date())
        val entry = SavedTree(
            id = "tree_${System.currentTimeMillis()}",
            name = "${sanitized.style.displayName} #${sanitized.seed}",
            savedAtLabel = dateLabel,
            config = sanitized
        )
        val updated = (listOf(entry) + currentSaved).take(24)
        dataStore.saveTreesList(updated)
    }

    override suspend fun deleteSavedTree(id: String, currentSaved: List<SavedTree>) {
        val updated = currentSaved.filterNot { it.id == id }
        dataStore.saveTreesList(updated)
    }

    override suspend fun clearAllSavedTrees() {
        dataStore.clearSavedTrees()
    }

    override suspend fun updateSettings(settings: StudioSettings) {
        dataStore.saveSettings(settings)
    }
}
