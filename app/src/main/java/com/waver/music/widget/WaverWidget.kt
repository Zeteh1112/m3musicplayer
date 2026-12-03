package com.waver.music.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.layout.*
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.waver.music.playback.WaverPlaybackService

object WaverWidgetKeys {
    val TITLE = stringPreferencesKey("track_title")
    val ARTIST = stringPreferencesKey("track_artist")
    val IS_PLAYING = booleanPreferencesKey("is_playing")
}

class WaverWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                val prefs = currentState<Preferences>()
                val title = prefs[WaverWidgetKeys.TITLE] ?: "Waver"
                val artist = prefs[WaverWidgetKeys.ARTIST] ?: "Local Hi-Res Audio"
                val isPlaying = prefs[WaverWidgetKeys.IS_PLAYING] ?: false

                WaverWidgetContent(title = title, artist = artist, isPlaying = isPlaying)
            }
        }
    }
}

@Composable
private fun WaverWidgetContent(title: String, artist: String, isPlaying: Boolean) {
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = title,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = artist,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 13.sp
                )
            )
        }

        Spacer(GlanceModifier.width(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = GlanceModifier
                    .size(48.dp)
                    .cornerRadius(if (isPlaying) 14.dp else 24.dp)
                    .background(GlanceTheme.colors.primaryContainer)
                    .clickable(actionRunCallback<TogglePlayAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPlaying) "❚❚" else "▶",
                    style = TextStyle(color = GlanceTheme.colors.onPrimaryContainer, fontSize = 16.sp)
                )
            }
            Spacer(GlanceModifier.width(8.dp))
            Box(
                modifier = GlanceModifier
                    .size(40.dp)
                    .cornerRadius(20.dp)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .clickable(actionRunCallback<NextTrackAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⏭",
                    style = TextStyle(color = GlanceTheme.colors.onSecondaryContainer, fontSize = 14.sp)
                )
            }
        }
    }
}

class TogglePlayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        context.startService(Intent(context, WaverPlaybackService::class.java).apply {
            action = WaverPlaybackService.ACTION_TOGGLE_PLAY
        })
    }
}

class NextTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        context.startService(Intent(context, WaverPlaybackService::class.java).apply {
            action = WaverPlaybackService.ACTION_NEXT
        })
    }
}

class WaverWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaverWidget()
}

object WaverWidgetUpdater {
    suspend fun sync(context: Context, title: String, artist: String, isPlaying: Boolean) {
        val manager = GlanceAppWidgetManager(context)
        manager.getGlanceIds(WaverWidget::class.java).forEach { id ->
            updateAppWidgetState(context, id) { prefs ->
                prefs[WaverWidgetKeys.TITLE] = title
                prefs[WaverWidgetKeys.ARTIST] = artist
                prefs[WaverWidgetKeys.IS_PLAYING] = isPlaying
            }
            WaverWidget().update(context, id)
        }
    }
}