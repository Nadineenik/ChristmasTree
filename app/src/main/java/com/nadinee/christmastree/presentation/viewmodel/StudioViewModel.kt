package com.nadinee.christmastree.presentation.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nadinee.christmastree.data.export.TreeImageExporter
import com.nadinee.christmastree.data.local.StudioDataStore
import com.nadinee.christmastree.data.repository.TreeRepository
import com.nadinee.christmastree.data.repository.TreeRepositoryImpl
import com.nadinee.christmastree.domain.model.SavedTree
import com.nadinee.christmastree.domain.model.StudioSettings
import com.nadinee.christmastree.domain.model.TreeConfig
import com.nadinee.christmastree.domain.usecase.GenerateRandomTreeUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudioUiState(
    val activeTree: TreeConfig = TreeConfig(),
    val savedTrees: List<SavedTree> = emptyList(),
    val settings: StudioSettings = StudioSettings(),
    val toastMessage: String? = null,
    val isExporting: Boolean = false
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TreeRepository = TreeRepositoryImpl(StudioDataStore(application))
    private val generateRandomTree = GenerateRandomTreeUseCase()
    private val exporter = TreeImageExporter(application)

    private val toastFlow = MutableStateFlow<String?>(null)
    private val exportingFlow = MutableStateFlow(false)
    private val activeOverrideFlow = MutableStateFlow<TreeConfig?>(null)

    val uiState: StateFlow<StudioUiState> = combine(
        repository.activeTree,
        activeOverrideFlow,
        repository.savedTrees,
        repository.settings,
        toastFlow,
        exportingFlow
    ) { values ->
        val storedActive = values[0] as TreeConfig
        val overrideActive = values[1] as TreeConfig?
        @Suppress("UNCHECKED_CAST")
        val saved = values[2] as List<SavedTree>
        val settings = values[3] as StudioSettings
        val toast = values[4] as String?
        val exporting = values[5] as Boolean

        StudioUiState(
            activeTree = overrideActive ?: storedActive,
            savedTrees = saved,
            settings = settings,
            toastMessage = toast,
            isExporting = exporting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = StudioUiState()
    )

    private fun applyActiveTree(next: TreeConfig) {
        val clean = next.sanitized()
        activeOverrideFlow.value = clean
        viewModelScope.launch {
            repository.saveActiveTree(clean)
        }
    }

    fun generateNewTree(keepStyleAndPalette: Boolean) {
        val next = generateRandomTree(uiState.value.activeTree, keepStyleAndPalette)
        applyActiveTree(next)
    }

    fun randomizeSeed() {
        val next = uiState.value.activeTree.copy(
            seed = (1000..9999).random()
        )
        applyActiveTree(next)
    }

    fun updateTree(transform: (TreeConfig) -> TreeConfig) {
        val updated = transform(uiState.value.activeTree).sanitized()
        applyActiveTree(updated)
    }

    fun saveCurrentTreeToFavorites() {
        viewModelScope.launch {
            repository.saveFavoriteTree(uiState.value.activeTree, uiState.value.savedTrees)
            showToast("Saved to My Trees")
        }
    }

    fun openSavedTree(tree: SavedTree) {
        applyActiveTree(tree.config)
    }

    fun deleteSavedTree(id: String) {
        viewModelScope.launch {
            repository.deleteSavedTree(id, uiState.value.savedTrees)
        }
    }

    fun clearAllSavedTrees() {
        viewModelScope.launch {
            repository.clearAllSavedTrees()
            showToast("Saved Trees Cleared")
        }
    }

    fun updateSettings(transform: (StudioSettings) -> StudioSettings) {
        val updated = transform(uiState.value.settings)
        viewModelScope.launch {
            repository.updateSettings(updated)
        }
    }

    fun shareTree(config: TreeConfig, onLaunchIntent: (Intent) -> Unit) {
        if (exportingFlow.value) return
        viewModelScope.launch {
            exportingFlow.value = true
            val uri = exporter.createShareUri(config)
            exportingFlow.value = false
            if (uri != null) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "My Christmas Tree (${config.style.displayName} #${config.seed})"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                onLaunchIntent(Intent.createChooser(shareIntent, "Share Christmas Tree"))
                showToast("Prepared clean PNG for sharing")
            } else {
                showToast("Unable to prepare image")
            }
        }
    }

    fun saveTreeImageToGallery(config: TreeConfig) {
        if (exportingFlow.value) return
        viewModelScope.launch {
            exportingFlow.value = true
            repository.saveFavoriteTree(config, uiState.value.savedTrees)
            val ok = exporter.saveToGallery(config)
            exportingFlow.value = false
            showToast(if (ok) "Saved high-res image to Gallery" else "Could not save image")
        }
    }

    private fun showToast(message: String) {
        viewModelScope.launch {
            toastFlow.value = message
            delay(2200)
            if (toastFlow.value == message) {
                toastFlow.value = null
            }
        }
    }
}
