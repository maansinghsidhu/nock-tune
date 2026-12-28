package com.northfield.nocktune.tile

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.northfield.nocktune.R
import com.northfield.nocktune.data.local.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class OutdoorContrastTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        serviceScope.launch {
            val prefs = PreferencesRepository(applicationContext).getSnapshot()
            updateTileState(prefs.outdoorHighContrast)
        }
    }

    override fun onClick() {
        super.onClick()
        serviceScope.launch {
            val repo = PreferencesRepository(applicationContext)
            val current = repo.getSnapshot().outdoorHighContrast
            val next = !current
            repo.setOutdoorHighContrast(next)
            updateTileState(next)
        }
    }

    private fun updateTileState(enabled: Boolean) {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_outdoor_contrast)
        tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
