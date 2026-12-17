package com.nadinee.christmastree.data.repository

import com.nadinee.christmastree.domain.model.SavedTree
import com.nadinee.christmastree.domain.model.StudioSettings
import com.nadinee.christmastree.domain.model.TreeConfig
import kotlinx.coroutines.flow.Flow

interface TreeRepository {
    val activeTree: Flow<TreeConfig>
    val savedTrees: Flow<List<SavedTree>>
    val settings: Flow<StudioSettings>

    suspend fun saveActiveTree(config: TreeConfig)
    suspend fun saveFavoriteTree(config: TreeConfig, currentSaved: List<SavedTree>)
    suspend fun deleteSavedTree(id: String, currentSaved: List<SavedTree>)
    suspend fun clearAllSavedTrees()
    suspend fun updateSettings(settings: StudioSettings)
}
