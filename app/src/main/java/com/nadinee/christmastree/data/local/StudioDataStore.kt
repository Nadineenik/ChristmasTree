package com.nadinee.christmastree.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nadinee.christmastree.domain.model.LightPalette
import com.nadinee.christmastree.domain.model.OrnamentType
import com.nadinee.christmastree.domain.model.SavedTree
import com.nadinee.christmastree.domain.model.SnowIntensity
import com.nadinee.christmastree.domain.model.StudioSettings
import com.nadinee.christmastree.domain.model.TreeConfig
import com.nadinee.christmastree.domain.model.TreePalette
import com.nadinee.christmastree.domain.model.TreeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.text.get

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "christmas_studio_prefs"
)

class StudioDataStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val ACTIVE_TREE = stringPreferencesKey("active_tree_json")
        val SAVED_TREES = stringPreferencesKey("saved_trees_json")
        val SAVED_INITIALIZED = booleanPreferencesKey("saved_trees_initialized")
        val SETTINGS = stringPreferencesKey("studio_settings_json")
    }

    val activeTreeFlow: Flow<TreeConfig> = context.studioDataStore.data.map { prefs ->
        val raw = prefs[Keys.ACTIVE_TREE]
        if (raw.isNullOrBlank()) {
            TreeConfig()
        } else {
            runCatching { json.decodeFromString<TreeConfig>(raw).sanitized() }
                .getOrDefault(TreeConfig())
        }
    }

    val savedTreesFlow: Flow<List<SavedTree>> = context.studioDataStore.data.map { prefs ->
        val initialized = prefs[Keys.SAVED_INITIALIZED] ?: false
        val raw = prefs[Keys.SAVED_TREES]
        when {
            !initialized && raw == null -> DEFAULT_SAMPLE_TREES
            raw.isNullOrBlank() -> emptyList()
            else -> runCatching { json.decodeFromString<List<SavedTree>>(raw) }
                .getOrDefault(emptyList())
        }
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val raw = prefs[Keys.SETTINGS]
        if (raw.isNullOrBlank()) {
            StudioSettings()
        } else {
            runCatching { json.decodeFromString<StudioSettings>(raw) }
                .getOrDefault(StudioSettings())
        }
    }

    suspend fun saveActiveTree(config: TreeConfig) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_TREE] = json.encodeToString(config.sanitized())
        }
    }

    suspend fun saveTreesList(trees: List<SavedTree>) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SAVED_INITIALIZED] = true
            prefs[Keys.SAVED_TREES] = json.encodeToString(trees)
        }
    }

    suspend fun clearSavedTrees() {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SAVED_INITIALIZED] = true
            prefs[Keys.SAVED_TREES] = json.encodeToString(emptyList<SavedTree>())
        }
    }

    suspend fun saveSettings(settings: StudioSettings) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SETTINGS] = json.encodeToString(settings)
        }
    }

    companion object {
        val DEFAULT_SAMPLE_TREES: List<SavedTree> = listOf(
            SavedTree(
                id = "sample_t1",
                name = "Classic Hearth Fir",
                savedAtLabel = "Dec 16",
                config = TreeConfig(
                    seed = 4829,
                    style = TreeStyle.CLASSIC_FIR,
                    palette = TreePalette.CLASSIC
                )
            ),
            SavedTree(
                id = "sample_t2",
                name = "Nordic Frost Pine",
                savedAtLabel = "Dec 15",
                config = TreeConfig(
                    seed = 7314,
                    style = TreeStyle.NORDIC_PINE,
                    palette = TreePalette.NORDIC,
                    lightPalette = LightPalette.FROST,
                    ornamentQty = 18,
                    ornamentTypes = setOf(
                        OrnamentType.STARS,
                        OrnamentType.SNOWFLAKES,
                        OrnamentType.BALLS
                    )
                )
            ),
            SavedTree(
                id = "sample_t3",
                name = "Champagne Gold",
                savedAtLabel = "Dec 14",
                config = TreeConfig(
                    seed = 1952,
                    style = TreeStyle.FANTASY_TREE,
                    palette = TreePalette.GOLDEN,
                    lightPalette = LightPalette.WARM,
                    ornamentQty = 32,
                    ornamentTypes = setOf(
                        OrnamentType.BALLS,
                        OrnamentType.STARS,
                        OrnamentType.BELLS
                    )
                )
            ),
            SavedTree(
                id = "sample_t4",
                name = "Snowy Alpine",
                savedAtLabel = "Dec 12",
                config = TreeConfig(
                    seed = 6048,
                    style = TreeStyle.SNOWY_TREE,
                    palette = TreePalette.FROZEN,
                    lightPalette = LightPalette.FROST,
                    snowIntensity = SnowIntensity.HIGH,
                    ornamentQty = 22,
                    ornamentTypes = setOf(
                        OrnamentType.SNOWFLAKES,
                        OrnamentType.BALLS,
                        OrnamentType.STARS
                    )
                )
            )
        )
    }
}
