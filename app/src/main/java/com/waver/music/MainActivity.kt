package com.waver.music

import android.Manifest
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.waver.music.data.LocalAudioRepository
import com.waver.music.data.PlaylistRepository
import com.waver.music.data.Track
import com.waver.music.data.UserPlaylist
import com.waver.music.playback.WaverPlaybackService
import com.waver.music.ui.screens.WaverAppShell
import com.waver.music.ui.theme.WaverTheme
import com.waver.music.ui.theme.extractSeedColor
import kotlinx.coroutines.delay
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val audioRepo = LocalAudioRepository(applicationContext)
        val playlistRepo = PlaylistRepository(applicationContext)

        setContent {
            var tracks by remember { mutableStateOf<List<Track>>(emptyList()) }
            var activeQueue by remember { mutableStateOf<List<Track>>(emptyList()) }
            var playlists by remember { mutableStateOf(playlistRepo.loadPlaylists()) }
            var controller by remember { mutableStateOf<MediaController?>(null) }
            var currentIndex by remember { mutableIntStateOf(-1) }
            var isPlaying by remember { mutableStateOf(false) }
            var isShuffleOn by remember { mutableStateOf(false) }
            var progress by remember { mutableFloatStateOf(0f) }
            var seedColor by remember { mutableStateOf<Color?>(null) }

            val currentTrack = activeQueue.getOrNull(currentIndex)

            LaunchedEffect(currentTrack?.artworkUri) {
                seedColor = extractSeedColor(applicationContext, currentTrack?.artworkUri)
            }

            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

            var hasPermission by remember { mutableStateOf(false) }
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                hasPermission = it
            }

            LaunchedEffect(Unit) {
                launcher.launch(permission)
                val token = SessionToken(this@MainActivity, ComponentName(this@MainActivity, WaverPlaybackService::class.java))
                val future = MediaController.Builder(this@MainActivity, token).buildAsync()
                future.addListener({
                    val mc = future.get()
                    controller = mc
                    mc.addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            currentIndex = mc.currentMediaItemIndex
                        }
                        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                            isShuffleOn = shuffleModeEnabled
                        }
                    })
                }, ContextCompat.getMainExecutor(this@MainActivity))
            }

            LaunchedEffect(hasPermission) {
                if (hasPermission) {
                    tracks = audioRepo.loadLocalTracks()
                    if (activeQueue.isEmpty()) activeQueue = tracks
                }
            }

            LaunchedEffect(isPlaying, controller) {
                while (isPlaying) {
                    controller?.let { mc ->
                        val dur = mc.duration.coerceAtLeast(1L)
                        progress = (mc.currentPosition.toFloat() / dur).coerceIn(0f, 1f)
                    }
                    delay(200)
                }
            }

            // Helper to play any queue (used by both onPlayQueue and onShufflePlay)
            fun startQueue(queue: List<Track>, index: Int, enableShuffle: Boolean? = null) {
                val mc = controller ?: return
                activeQueue = queue
                val items = queue.map { t ->
                    MediaItem.Builder()
                        .setUri(t.contentUri)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(t.title)
                                .setArtist(t.artist)
                                .setAlbumTitle(t.album)
                                .setArtworkUri(t.artworkUri)
                                .build()
                        )
                        .build()
                }
                mc.setMediaItems(items, index, 0L)
                enableShuffle?.let { mc.shuffleModeEnabled = it }
                mc.prepare()
                mc.play()
                currentIndex = index
            }


            WaverTheme(artworkSeedColor = seedColor) {
                WaverAppShell(
                    tracks = tracks,
                    playlists = playlists,
                    currentTrack = currentTrack,
                    isPlaying = isPlaying,
                    isShuffleOn = isShuffleOn,
                    progress = progress,
                    onPlayQueue = { queue, index -> startQueue(queue, index) },
                    onShufflePlay = { listToShuffle ->
                        if (listToShuffle.isNotEmpty()) {
                            startQueue(listToShuffle.shuffled(), 0, enableShuffle = true)
                        }
                    },
                    onToggleShuffle = {
                        controller?.let { mc -> mc.shuffleModeEnabled = !mc.shuffleModeEnabled }
                    },
                    onTogglePlay = { controller?.let { if (it.isPlaying) it.pause() else it.play() } },
                    onNext = { controller?.seekToNextMediaItem() },
                    onPrev = { controller?.seekToPreviousMediaItem() },
                    onSeek = { ratio ->
                        controller?.let { mc ->
                            mc.seekTo((mc.duration * ratio).toLong())
                            progress = ratio
                        }
                    },
                    onSeekDeltaMs = { delta ->
                        controller?.let { mc ->
                            val target = (mc.currentPosition + delta).coerceIn(0L, mc.duration.coerceAtLeast(1L))
                            mc.seekTo(target)
                        }
                    },
                    onCreatePlaylist = { name ->
                        val updated = playlists + UserPlaylist(id = UUID.randomUUID().toString(), name = name, trackIds = emptyList())
                        playlists = updated
                        playlistRepo.savePlaylists(updated)
                    },
                    onAddTrackToPlaylist = { playlistId, trackId ->
                        val updated = playlists.map { pl ->
                            if (pl.id == playlistId && trackId !in pl.trackIds) pl.copy(trackIds = pl.trackIds + trackId)
                            else pl
                        }
                        playlists = updated
                        playlistRepo.savePlaylists(updated)
                    }
                )
            }
        }
    }
}