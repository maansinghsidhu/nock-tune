package com.northfield.nocktune.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.nocktune.domain.ColdWeatherPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.nockTuneDataStore by preferencesDataStore(name = "nocktune_prefs")

data class AppPreferences(
    val activeBowId: String = "bow-compound-70",
    val activeArrowId: String = "arrow-hunting-340",
    val outdoorHighContrast: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val unitIsMeters: Boolean = false,
    val coldPreset: ColdWeatherPreset = ColdWeatherPreset.STANDARD_70F,
    val coldDropEnabled: Boolean = false,
    val mark20YdMm: Double = 12.0,
    val mark60YdMm: Double = 56.0,
    val proPreviewEnabled: Boolean = false,
    val lastSyncedUid: String? = null,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val activeBowId = stringPreferencesKey("active_bow_id")
        val activeArrowId = stringPreferencesKey("active_arrow_id")
        val outdoorHighContrast = booleanPreferencesKey("outdoor_high_contrast")
        val dynamicColorEnabled = booleanPreferencesKey("dynamic_color_enabled")
        val unitIsMeters = booleanPreferencesKey("unit_is_meters")
        val coldPreset = stringPreferencesKey("cold_preset")
        val coldDropEnabled = booleanPreferencesKey("cold_drop_enabled")
        val mark20YdMm = doublePreferencesKey("mark_20yd_mm")
        val mark60YdMm = doublePreferencesKey("mark_60yd_mm")
        val proPreviewEnabled = booleanPreferencesKey("pro_preview_enabled")
        val lastSyncedUid = stringPreferencesKey("last_synced_uid")
    }

    val preferencesFlow: Flow<AppPreferences> = context.nockTuneDataStore.data
        .map { prefs ->
            val coldPresetName = prefs[Keys.coldPreset] ?: ColdWeatherPreset.STANDARD_70F.name
            AppPreferences(
                activeBowId = prefs[Keys.activeBowId] ?: "bow-compound-70",
                activeArrowId = prefs[Keys.activeArrowId] ?: "arrow-hunting-340",
                outdoorHighContrast = prefs[Keys.outdoorHighContrast] ?: false,
                dynamicColorEnabled = prefs[Keys.dynamicColorEnabled] ?: false,
                unitIsMeters = prefs[Keys.unitIsMeters] ?: false,
                coldPreset = runCatching { ColdWeatherPreset.valueOf(coldPresetName) }
                    .getOrDefault(ColdWeatherPreset.STANDARD_70F),
                coldDropEnabled = prefs[Keys.coldDropEnabled] ?: false,
                mark20YdMm = prefs[Keys.mark20YdMm] ?: 12.0,
                mark60YdMm = prefs[Keys.mark60YdMm] ?: 56.0,
                proPreviewEnabled = prefs[Keys.proPreviewEnabled] ?: false,
                lastSyncedUid = prefs[Keys.lastSyncedUid],
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): AppPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveRig(bowId: String, arrowId: String) = withContext(Dispatchers.IO) {
        context.nockTuneDataStore.edit {
            it[Keys.activeBowId] = bowId
            it[Keys.activeArrowId] = arrowId
        }
    }

    suspend fun setOutdoorHighContrast(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.nockTuneDataStore.edit {
            it[Keys.outdoorHighContrast] = enabled
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.nockTuneDataStore.edit {
            it[Keys.dynamicColorEnabled] = enabled
        }
    }

    suspend fun setSightCalibration(
        mark20YdMm: Double,
        mark60YdMm: Double,
        unitIsMeters: Boolean,
        coldPreset: ColdWeatherPreset,
        coldDropEnabled: Boolean,
    ) = withContext(Dispatchers.IO) {
        context.nockTuneDataStore.edit {
            it[Keys.mark20YdMm] = mark20YdMm
            it[Keys.mark60YdMm] = mark60YdMm
            it[Keys.unitIsMeters] = unitIsMeters
            it[Keys.coldPreset] = coldPreset.name
            it[Keys.coldDropEnabled] = coldDropEnabled
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.nockTuneDataStore.edit {
            it[Keys.proPreviewEnabled] = enabled
        }
    }

    suspend fun setLastSyncedUid(uid: String?) = withContext(Dispatchers.IO) {
        context.nockTuneDataStore.edit {
            if (uid == null) {
                it.remove(Keys.lastSyncedUid)
            } else {
                it[Keys.lastSyncedUid] = uid
            }
        }
    }
}
