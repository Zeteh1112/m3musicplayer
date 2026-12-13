package com.waver.music.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import coil3.compose.AsyncImage
import com.waver.music.data.Track
import com.waver.music.data.UserPlaylist
import com.waver.music.ui.components.AudioFormatTablet
import com.waver.music.ui.components.ExpressiveGridScrollbar
import com.waver.music.ui.components.ExpressiveListScrollbar
import com.waver.music.ui.components.InteractiveWavyScrubber
import com.waver.music.ui.components.MorphPolygonShape

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WaverAppShell(
    tracks: List<Track>,
    playlists: List<UserPlaylist>,
    currentTrack: Track?,
    isPlaying: Boolean,
    isShuffleOn: Boolean,
    progress: Float,
    onPlayQueue: (List<Track>, Int) -> Unit,
    onShufflePlay: (List<Track>) -> Unit,
    onToggleShuffle: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekDeltaMs: (Long) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onAddTrackToPlaylist: (String, Long) -> Unit
) {
    val tabs = listOf("Your Mix", "Songs", "Albums", "Playlists")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPlayerSheet by remember { mutableStateOf(false) }
    var trackToAdd by remember { mutableStateOf<Track?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    // Surface ensures LocalContentColor adapts automatically across every child Text/Icon
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // M3 Expressive Pill Tab Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val selected = selectedTab == index
                        Surface(
                            onClick = { selectedTab = index },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = title.uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> YourMixExpressiveView(
                        tracks = tracks,
                        currentTrack = currentTrack,
                        isPlaying = isPlaying,
                        onPlayHero = {
                            if (currentTrack == null && tracks.isNotEmpty()) onPlayQueue(tracks, 0)
                            else onTogglePlay()
                        },
                        onOpenPlayer = { if (currentTrack != null) showPlayerSheet = true },
                        onTrackSelect = { idx -> onPlayQueue(tracks, idx) },
                        onAddToPlaylist = { trackToAdd = it }
                    )
                    1 -> SongsTabView(
                        tracks = tracks,
                        currentTrack = currentTrack,
                        onTrackSelect = { idx -> onPlayQueue(tracks, idx) },
                        onShuffleSongs = { listToShuffle -> onShufflePlay(listToShuffle) },
                        onAddToPlaylist = { trackToAdd = it }
                    )
                    2 -> AlbumsTabView(
                        tracks = tracks,
                        currentTrack = currentTrack,
                        onPlayAlbumTrack = { albumTracks, idx -> onPlayQueue(albumTracks, idx) },
                        onAddToPlaylist = { trackToAdd = it }
                    )
                    3 -> PlaylistsTabView(
                        playlists = playlists,
                        allTracks = tracks,
                        currentTrack = currentTrack,
                        onCreateClick = { showCreatePlaylistDialog = true },
                        onPlayPlaylistTrack = { plTracks, idx -> onPlayQueue(plTracks, idx) },
                        onAddToPlaylist = { trackToAdd = it }
                    )
                }
            }

            // Floating Mini-Player Pill
            AnimatedVisibility(
                visible = currentTrack != null,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                currentTrack?.let { track ->
                    MiniPlayerPill(
                        track = track,
                        isPlaying = isPlaying,
                        onOpen = { showPlayerSheet = true },
                        onTogglePlay = onTogglePlay,
                        onNext = onNext
                    )
                }
            }
        }
    }

    // Full Expressive Player Sheet
    if (showPlayerSheet && currentTrack != null) {
        ModalBottomSheet(
            onDismissRequest = { showPlayerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            NowPlayingExpressiveSheet(
                track = currentTrack,
                isPlaying = isPlaying,
                isShuffleOn = isShuffleOn,
                progress = progress,
                onToggleShuffle = onToggleShuffle,
                onTogglePlay = onTogglePlay,
                onNext = onNext,
                onPrev = onPrev,
                onSeek = onSeek,
                onSeekDeltaMs = onSeekDeltaMs,
                onAddToPlaylist = { trackToAdd = currentTrack }
            )
        }
    }

    // Add-to-Playlist Picker Sheet
    trackToAdd?.let { song ->
        ModalBottomSheet(
            onDismissRequest = { trackToAdd = null },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp).navigationBarsPadding()) {
                Text(
                    "Add to Playlist",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(song.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                playlists.forEach { pl ->
                    Surface(
                        onClick = {
                            onAddTrackToPlaylist(pl.id, song.id)
                            trackToAdd = null
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pl.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("${pl.trackIds.size} songs", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = { showCreatePlaylistDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("New Playlist")
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("Create Playlist") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Late Night FLACs...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreatePlaylist(name.trim())
                            showCreatePlaylistDialog = false
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SongsTabView(
    tracks: List<Track>,
    currentTrack: Track?,
    onTrackSelect: (Int) -> Unit,
    onShuffleSongs: (List<Track>) -> Unit,
    onAddToPlaylist: (Track) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val filtered = remember(query, tracks) {
        if (query.isBlank()) tracks
        else tracks.filter {
            it.title.contains(query, true) ||
                    it.artist.contains(query, true) ||
                    it.format.contains(query, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Filter by song, artist, or FLAC / M4A...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            singleLine = true
        )

        // Only Songs Count (left) + Shuffle Button (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionCountChip(
                count = filtered.size,
                label = if (filtered.size == 1) "Song" else "Songs",
                accent = Color(0xFF00F5D4)
            )

            Spacer(Modifier.weight(1f))

            Surface(
                onClick = { if (filtered.isNotEmpty()) onShuffleSongs(filtered) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Shuffle",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle Songs",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 20.dp, end = 24.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(filtered, key = { _, t -> t.id }) { _, track ->
                    val originalIndex = tracks.indexOf(track)
                    TrackExpressiveRow(
                        track = track,
                        isActive = track.id == currentTrack?.id,
                        onClick = { if (originalIndex >= 0) onTrackSelect(originalIndex) },
                        onAddToPlaylist = { onAddToPlaylist(track) }
                    )
                }
            }

            ExpressiveListScrollbar(
                listState = listState,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun AlbumsTabView(
    tracks: List<Track>,
    currentTrack: Track?,
    onPlayAlbumTrack: (List<Track>, Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit
) {
    val albums = remember(tracks) { tracks.groupBy { it.album }.entries.toList() }
    var openedAlbum by remember { mutableStateOf<String?>(null) }

    if (openedAlbum != null) {
        val albumTracks = remember(openedAlbum, tracks) { tracks.filter { it.album == openedAlbum } }
        val detailListState = rememberLazyListState()

        Column(modifier = Modifier.fillMaxSize()) {
            // Adaptive Header (fixes black text/arrow on dark background)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { openedAlbum = null },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = openedAlbum.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${albumTracks.size} ${if (albumTracks.size == 1) "song" else "songs"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = detailListState,
                    contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 6.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(albumTracks, key = { _, t -> t.id }) { idx, track ->
                        TrackExpressiveRow(
                            track = track,
                            isActive = track.id == currentTrack?.id,
                            onClick = { onPlayAlbumTrack(albumTracks, idx) },
                            onAddToPlaylist = { onAddToPlaylist(track) }
                        )
                    }
                }

                ExpressiveListScrollbar(
                    listState = detailListState,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    } else {
        val gridState = rememberLazyGridState()

        Column(modifier = Modifier.fillMaxSize()) {
            // Album count pill inside Albums section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionCountChip(
                    count = albums.size,
                    label = if (albums.size == 1) "Album" else "Albums",
                    accent = Color(0xFFFFD54F)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 8.dp, bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(albums, key = { it.key }) { (albumName, albumTracks) ->
                        Surface(
                            onClick = { openedAlbum = albumName },
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                AsyncImage(
                                    model = albumTracks.firstOrNull()?.artworkUri,
                                    contentDescription = albumName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    albumName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${albumTracks.size} tracks • ${albumTracks.firstOrNull()?.format.orEmpty()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                ExpressiveGridScrollbar(
                    gridState = gridState,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}

@Composable
private fun PlaylistsTabView(
    playlists: List<UserPlaylist>,
    allTracks: List<Track>,
    currentTrack: Track?,
    onCreateClick: () -> Unit,
    onPlayPlaylistTrack: (List<Track>, Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit
) {
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    val selectedPlaylist = playlists.find { it.id == selectedPlaylistId }

    if (selectedPlaylist != null) {
        val plTracks = remember(selectedPlaylist, allTracks) {
            selectedPlaylist.trackIds.mapNotNull { id -> allTracks.find { it.id == id } }
        }
        val plDetailState = rememberLazyListState()

        Column(modifier = Modifier.fillMaxSize()) {
            // Adaptive Header (fixes black "Favorites" title & back arrow)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { selectedPlaylistId = null },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedPlaylist.name,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${plTracks.size} ${if (plTracks.size == 1) "song" else "songs"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (plTracks.isEmpty()) {
                Text(
                    "Tap + on any song in the Songs tab to add it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = plDetailState,
                        contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 6.dp, bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(plTracks, key = { _, t -> t.id }) { idx, track ->
                            TrackExpressiveRow(
                                track = track,
                                isActive = track.id == currentTrack?.id,
                                onClick = { onPlayPlaylistTrack(plTracks, idx) },
                                onAddToPlaylist = { onAddToPlaylist(track) }
                            )
                        }
                    }

                    ExpressiveListScrollbar(
                        listState = plDetailState,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }
        }
    } else {
        val listState = rememberLazyListState()

        Column(modifier = Modifier.fillMaxSize()) {
            // Playlist count pill inside Playlists section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionCountChip(
                    count = playlists.size,
                    label = if (playlists.size == 1) "Playlist" else "Playlists",
                    accent = Color(0xFFFF4D9D)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 6.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        FilledTonalButton(
                            onClick = onCreateClick,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) {
                            Icon(Icons.Rounded.PlaylistAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create New Playlist", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    itemsIndexed(playlists, key = { _, pl -> pl.id }) { _, pl ->
                        Surface(
                            onClick = { selectedPlaylistId = pl.id },
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Box(
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Column {
                                        Text(pl.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${pl.trackIds.size} songs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                ExpressiveListScrollbar(
                    listState = listState,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun YourMixExpressiveView(
    tracks: List<Track>,
    currentTrack: Track?,
    isPlaying: Boolean,
    onPlayHero: () -> Unit,
    onOpenPlayer: () -> Unit,
    onTrackSelect: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit
) {
    val heroTrack = currentTrack ?: tracks.firstOrNull()
    val listState = rememberLazyListState()
    val neonMixBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFCCFF00),
                Color(0xFF00F5D4),
                Color(0xFF7B61FF)
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your\nMix",
                            style = MaterialTheme.typography.displayLarge.copy(
                                brush = neonMixBrush,
                                shadow = Shadow(
                                    color = Color(0xFF00F5D4).copy(alpha = 0.45f),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 22f
                                )
                            )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = heroTrack?.let { "${it.title} • ${it.artist}" } ?: "Local Hi-Res Audio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val heroCorner by animateDpAsState(
                        targetValue = if (isPlaying) 28.dp else 42.dp,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "HeroPlayCorner"
                    )

                    FilledIconButton(
                        onClick = onPlayHero,
                        modifier = Modifier.size(84.dp),
                        shape = RoundedCornerShape(heroCorner),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play Mix",
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(320.dp).clickable { onOpenPlayer() }
                ) {
                    AsyncImage(
                        model = heroTrack?.artworkUri,
                        contentDescription = "Hero Artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = 220.dp, height = 290.dp)
                            .rotate(18f)
                            .clip(RoundedCornerShape(120.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                    tracks.getOrNull(1)?.let { second ->
                        AsyncImage(
                            model = second.artworkUri,
                            contentDescription = second.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 12.dp, start = 4.dp)
                                .size(84.dp)
                                .clip(CircleShape)
                                .clickable { onTrackSelect(1) }
                        )
                    }
                    tracks.getOrNull(2)?.let { third ->
                        AsyncImage(
                            model = third.artworkUri,
                            contentDescription = third.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 8.dp, end = 4.dp)
                                .size(94.dp)
                                .clip(CircleShape)
                                .clickable { onTrackSelect(2) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Up Next",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            itemsIndexed(tracks.take(15)) { index, track ->
                TrackExpressiveRow(
                    track = track,
                    isActive = track.id == currentTrack?.id,
                    onClick = { onTrackSelect(index) },
                    onAddToPlaylist = { onAddToPlaylist(track) }
                )
            }
        }

        ExpressiveListScrollbar(
            listState = listState,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NowPlayingExpressiveSheet(
    track: Track,
    isPlaying: Boolean,
    isShuffleOn: Boolean,
    progress: Float,
    onToggleShuffle: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekDeltaMs: (Long) -> Unit,
    onAddToPlaylist: () -> Unit
) {
    val morph = remember { Morph(MaterialShapes.Square, MaterialShapes.Cookie9Sided) }
    val morphProgress by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
        label = "ArtShapeMorph"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "Spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "ArtRotation"
    )

    val shuffleBg by animateColorAsState(
        targetValue = if (isShuffleOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "ShuffleBg"
    )
    val shuffleFg by animateColorAsState(
        targetValue = if (isShuffleOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "ShuffleFg"
    )
    val shuffleCorner by animateDpAsState(
        targetValue = if (isShuffleOn) 14.dp else 24.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "ShuffleCorner"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header row: Format Badge + Shuffle toggle on left, Add to Playlist on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                AudioFormatTablet(format = track.format)
                // Expressive Shuffle toggle button directly beneath format badge
                FilledIconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(shuffleCorner),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = shuffleBg,
                        contentColor = shuffleFg
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = if (isShuffleOn) "Shuffle On" else "Shuffle Off",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            FilledTonalIconButton(onClick = onAddToPlaylist, shape = CircleShape) {
                Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add to Playlist")
            }
        }

        AsyncImage(
            model = track.artworkUri,
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(250.dp)
                .clip(MorphPolygonShape(morph, morphProgress, if (isPlaying) spinAngle else 0f))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        )

        Spacer(Modifier.height(22.dp))

        Text(
            track.title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            track.artist,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )

        Spacer(Modifier.height(20.dp))

        // Tonal Expressive Control Card
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                InteractiveWavyScrubber(
                    progress = progress,
                    durationMs = track.durationMs,
                    isPlaying = isPlaying,
                    onSeek = onSeek
                )

                Spacer(Modifier.height(18.dp))

                val playCorner by animateDpAsState(
                    targetValue = if (isPlaying) 24.dp else 44.dp,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "PlayCorner"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrev) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(28.dp))
                    }
                    FilledTonalIconButton(
                        onClick = { onSeekDeltaMs(-10_000L) },
                        modifier = Modifier.size(54.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.Replay10, contentDescription = "Back 10s")
                    }
                    FilledIconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.size(82.dp),
                        shape = RoundedCornerShape(playCorner)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or Pause",
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { onSeekDeltaMs(10_000L) },
                        modifier = Modifier.size(54.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.Forward10, contentDescription = "Forward 10s")
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCountChip(
    count: Int,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = accent.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun TrackExpressiveRow(
    track: Track,
    isActive: Boolean,
    onClick: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = track.artworkUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AudioFormatTablet(format = track.format)
                    Text(
                        track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isActive) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = "Playing", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onAddToPlaylist) {
                Icon(
                    Icons.Rounded.PlaylistAdd,
                    contentDescription = "Add to Playlist",
                    tint = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerPill(
    track: Track,
    isPlaying: Boolean,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        onClick = onOpen,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AsyncImage(
                model = track.artworkUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AudioFormatTablet(format = track.format)
                    Text(
                        track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onTogglePlay) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play or Pause",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            IconButton(onClick = onNext) {
                Icon(
                    Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}