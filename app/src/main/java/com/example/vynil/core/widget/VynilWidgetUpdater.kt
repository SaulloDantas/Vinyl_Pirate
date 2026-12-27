package com.example.vynil.core.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.vynil.MainActivity
import com.example.vynil.R
import com.example.vynil.domain.model.Song
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

object VynilWidgetUpdater {

    fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            PlaybackEntryPoint::class.java
        )
        val widgetEnabled = runBlocking {
            withContext(Dispatchers.IO) {
                entryPoint.settingsPreferences().widgetEnabled.first()
            }
        }

        val appWidgetManager = AppWidgetManager.getInstance(appContext)
        val widgetIds = appWidgetManager.getAppWidgetIds(
            ComponentName(appContext, VynilHomeWidgetProvider::class.java)
        )
        if (widgetIds.isEmpty()) return

        val views = if (widgetEnabled) {
            val state = entryPoint.playbackController().state.value
            buildRemoteViews(appContext, state.currentSong, state.isPlaying)
        } else {
            buildDisabledRemoteViews(appContext)
        }

        for (widgetId in widgetIds) {
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun buildDisabledRemoteViews(context: Context): RemoteViews {
        return RemoteViews(context.packageName, R.layout.widget_home).apply {
            setTextViewText(R.id.widget_title, "Widget desativado")
            setTextViewText(R.id.widget_artist, "Ative nas configurações do Vinyl Pirate")
            setImageViewResource(R.id.widget_play_pause, R.drawable.widget_ic_play)
            setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context))
            setOnClickPendingIntent(R.id.widget_play_pause, openAppPendingIntent(context))
            setOnClickPendingIntent(R.id.widget_previous, openAppPendingIntent(context))
            setOnClickPendingIntent(R.id.widget_next, openAppPendingIntent(context))
        }
    }

    private fun buildRemoteViews(
        context: Context,
        song: Song?,
        isPlaying: Boolean
    ): RemoteViews {
        return RemoteViews(context.packageName, R.layout.widget_home).apply {
            setTextViewText(
                R.id.widget_title,
                song?.title ?: context.getString(R.string.widget_title_default)
            )
            setTextViewText(
                R.id.widget_artist,
                song?.let { "${it.artist} · ${it.album}" }
                    ?: context.getString(R.string.widget_subtitle_default)
            )
            setImageViewResource(
                R.id.widget_play_pause,
                if (isPlaying) R.drawable.widget_ic_pause else R.drawable.widget_ic_play
            )

            setOnClickPendingIntent(
                R.id.widget_play_pause,
                actionPendingIntent(context, VynilWidgetActions.ACTION_PLAY_PAUSE, 1)
            )
            setOnClickPendingIntent(
                R.id.widget_previous,
                actionPendingIntent(context, VynilWidgetActions.ACTION_PREVIOUS, 2)
            )
            setOnClickPendingIntent(
                R.id.widget_next,
                actionPendingIntent(context, VynilWidgetActions.ACTION_NEXT, 3)
            )
            setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context))
        }
    }

    private fun actionPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, VynilWidgetActionsReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        return PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
