package app.veil.core

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Tuile des réglages rapides : un tap = tout activer / tout désactiver. */
class VeilTileService : TileService() {

    override fun onStartListening() {
        refresh()
    }

    override fun onClick() {
        VeilEngine.setEnabled(this, !Prefs.isEnabled(this))
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        val on = Prefs.isEnabled(this)
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = "Veil"
        tile.subtitle = if (on) "Actif" else "En pause"
        tile.updateTile()
    }
}
