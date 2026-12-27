package com.example.vynil.core.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.EntryPointAccessors

class VynilWidgetActionsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == VynilWidgetActions.ACTION_UPDATE) {
            VynilWidgetUpdater.updateAllWidgets(context)
            return
        }

        val controller = EntryPointAccessors.fromApplication(
            context.applicationContext,
            PlaybackEntryPoint::class.java
        ).playbackController()

        when (intent.action) {
            VynilWidgetActions.ACTION_PLAY_PAUSE -> controller.togglePlayPause()
            VynilWidgetActions.ACTION_NEXT -> controller.skipNext()
            VynilWidgetActions.ACTION_PREVIOUS -> controller.skipPrevious()
        }
    }
}
