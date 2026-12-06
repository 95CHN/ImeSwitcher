package com.chn95.imeswitch

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

/**
 * Quick Settings tile: tap opens the native input-method picker, long-press opens the app.
 *
 * The long-press behaviour is provided by the QS_TILE_PREFERENCES intent filter declared on
 * [MainActivity], so no extra code is needed here for it.
 */
class ImeTileService : TileService() {

    override fun onTileAdded() {
        super.onTileAdded()
        refreshTile()
    }

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, ImePickerActivity::class.java).apply {
            action = ACTION_SHOW_IME_PICKER
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                startActivityAndCollapse(pendingIntent)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        } catch (t: Throwable) {
            Toast.makeText(this, "磁贴启动失败：${t.javaClass.simpleName}", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshTile() {
        @Suppress("DEPRECATION")
        val qsTile = this.qsTile ?: return

        val imeName = ImeUtils.currentImeLabel(this)
        qsTile.label = getString(R.string.tile_label)
        qsTile.state = Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            qsTile.subtitle = getString(R.string.card_subtitle, imeName)
            qsTile.contentDescription = getString(R.string.card_description, imeName)
        }
        qsTile.updateTile()
    }

    private companion object {
        const val ACTION_SHOW_IME_PICKER = "com.chn95.imeswitch.action.SHOW_IME_PICKER"
        const val REQUEST_CODE = 1001
    }
}
