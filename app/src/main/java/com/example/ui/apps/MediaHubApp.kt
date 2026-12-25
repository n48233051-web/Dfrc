package com.example.ui.apps

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.model.BuiltInAppType
import com.example.ui.components.NvocAppLogo
import java.util.Locale

private enum class LocalMediaKind(val label: String) {
    VIDEO("Video"),
    IMAGE("Photo"),
    AUDIO("Audio")
}

private data class PickedMediaItem(
    val uri: Uri,
    val name: String,
    val kind: LocalMediaKind,
    val sizeBytes: Long
)

private data class StreamHubItem(
    val title: String,
    val subtitle: String,
    val appType: BuiltInAppType?,
    val url: String?,
    val accent: Color
)

@Composable
fun MediaHubApp(
    onOpenBuiltIn: (BuiltInAppType) -> Unit,
    onOpenWebUrl: (title: String, url: String) -> Unit
) {
    val context = LocalContext.current
    val mediaQueue = remember { mutableStateListOf<PickedMediaItem>() }
    var selectedItem by remember { mutableStateOf<PickedMediaItem?>(null) }
    var audioPlaying by remember { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    fun releaseAudio() {
        runCatching {
            mediaPlayerRef?.stop()
            mediaPlayerRef?.release()
        }
        mediaPlayerRef = null
        audioPlaying = false
    }

    DisposableEffect(Unit) {
        onDispose { releaseAudio() }
    }

    fun inspectPickedUri(uri: Uri, kind: LocalMediaKind): PickedMediaItem {
        var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "${kind.label} file"
        var size = 0L
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) cursor.getString(nameIdx)?.let { displayName = it }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        }
        return PickedMediaItem(uri, displayName, kind, size)
    }

    // Zero-permission Android Photo Picker for Videos & Photos (Google Play compliant)
    val videoPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val kind = if (mime.startsWith("video/")) LocalMediaKind.VIDEO else LocalMediaKind.IMAGE
            val entry = inspectPickedUri(uri, kind)
            mediaQueue.removeAll { it.uri == uri }
            mediaQueue.add(0, entry)
            releaseAudio()
            selectedItem = entry
        }
    }

    // SAF OpenDocument picker for audio tracks (no READ_MEDIA_AUDIO permission needed)
    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val entry = inspectPickedUri(uri, LocalMediaKind.AUDIO)
            mediaQueue.removeAll { it.uri == uri }
            mediaQueue.add(0, entry)
            releaseAudio()
            selectedItem = entry
        }
    }

    val streamingHub = remember {
        listOf(
            StreamHubItem("MX Player", "Free movies & web series", BuiltInAppType.MX_PLAYER, null, Color(0xFF2563EB)),
            StreamHubItem("Prime Video", "Amazon originals & HD", BuiltInAppType.PRIME_VIDEO, null, Color(0xFF00A8E1)),
            StreamHubItem("Netflix", "Movies & series", BuiltInAppType.NETFLIX, null, Color(0xFFE50914)),
            StreamHubItem("YouTube", "4K videos & music", BuiltInAppType.YOUTUBE, null, Color(0xFFFF0000)),
            StreamHubItem("Spotify Web", "Music & podcasts", null, "https://open.spotify.com", Color(0xFF1DB954)),
            StreamHubItem("Twitch", "Live gaming streams", null, "https://www.twitch.tv", Color(0xFF9146FF))
        )
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A12))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Stage: Local Media Player / Preview + Pickers
        Column(
            modifier = Modifier
                .weight(1.35f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar with zero-permission pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PermMedia, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("NV & Xtro Media Hub", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Text("Zero-permission local video, photo & audio player + streaming deck", color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
                Button(
                    onClick = {
                        videoPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp).testTag("media_pick_visual")
                ) {
                    Icon(Icons.Rounded.VideoLibrary, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Photo / Video", fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp).testTag("media_pick_audio")
                ) {
                    Icon(Icons.Rounded.AudioFile, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Audio", fontSize = 11.sp)
                }
            }

            // Stage Canvas
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0E1322),
                border = BorderStroke(1.dp, Color(0xFF263352)),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                val active = selectedItem
                if (active == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFF7C3AED).copy(alpha = 0.25f), Color(0xFF0B1020))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            NvocAppLogo(BuiltInAppType.MEDIA_HUB, size = 56.dp)
                            Text("Select a Video, Photo, or Audio File", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Or launch MX Player, Prime Video, Netflix, or YouTube on the right", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black), contentAlignment = Alignment.Center) {
                            when (active.kind) {
                                LocalMediaKind.IMAGE -> {
                                    AsyncImage(
                                        model = active.uri,
                                        contentDescription = active.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                LocalMediaKind.VIDEO -> {
                                    AndroidView(
                                        factory = { ctx ->
                                            VideoView(ctx).apply {
                                                val mc = MediaController(ctx)
                                                mc.setAnchorView(this)
                                                setMediaController(mc)
                                                setVideoURI(active.uri)
                                                setOnPreparedListener { mp ->
                                                    mp.isLooping = false
                                                    start()
                                                }
                                            }
                                        },
                                        update = { vv ->
                                            vv.tag = active.uri.toString()
                                            runCatching {
                                                vv.setVideoURI(active.uri)
                                                vv.start()
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                LocalMediaKind.AUDIO -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(20.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(24.dp),
                                            color = Color(0xFF7C3AED).copy(alpha = 0.22f),
                                            border = BorderStroke(1.5.dp, Color(0xFFEC4899).copy(alpha = 0.6f)),
                                            modifier = Modifier.size(84.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.AudioFile, null, tint = Color(0xFFEC4899), modifier = Modifier.size(42.dp))
                                            }
                                        }
                                        Text(active.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(
                                                onClick = {
                                                    if (audioPlaying) {
                                                        runCatching { mediaPlayerRef?.pause() }
                                                        audioPlaying = false
                                                    } else {
                                                        if (mediaPlayerRef == null) {
                                                            runCatching {
                                                                val mp = MediaPlayer().apply {
                                                                    setDataSource(context, active.uri)
                                                                    setOnCompletionListener { audioPlaying = false }
                                                                    prepare()
                                                                    start()
                                                                }
                                                                mediaPlayerRef = mp
                                                                audioPlaying = true
                                                            }
                                                        } else {
                                                            runCatching { mediaPlayerRef?.start() }
                                                            audioPlaying = true
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(if (audioPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                                                Spacer(Modifier.width(6.dp))
                                                Text(if (audioPlaying) "Pause" else "Play Audio")
                                            }
                                            OutlinedButton(
                                                onClick = { releaseAudio() },
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.Stop, null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Stop")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        // Media Metadata Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF121A2D))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(active.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${active.kind.label} • ${formatMediaSize(active.sizeBytes)}", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                            IconButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            data = active.uri
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Open with player"))
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.OpenInNew, "Open external player", tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Streaming Launcher + Session Queue
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Streaming Deck", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(210.dp)
            ) {
                items(streamingHub) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = item.accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (item.appType != null) onOpenBuiltIn(item.appType)
                                else if (item.url != null) onOpenWebUrl(item.title, item.url)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (item.appType != null) {
                                NvocAppLogo(item.appType, size = 28.dp)
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = item.accent,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(item.title.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.subtitle, color = Color(0xFFCBD5E1), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Queue (${mediaQueue.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (mediaQueue.isNotEmpty()) {
                    Text(
                        "Clear",
                        color = Color(0xFFFB7185),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                releaseAudio()
                                selectedItem = null
                                mediaQueue.clear()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0E1322),
                border = BorderStroke(1.dp, Color(0xFF263352)),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                if (mediaQueue.isEmpty()) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        Text("Picked local files appear here for instant replay.", color = Color(0xFF64748B), fontSize = 11.sp)
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(mediaQueue, key = { it.uri.toString() }) { entry ->
                            val isSelected = selectedItem?.uri == entry.uri
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        releaseAudio()
                                        selectedItem = entry
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        when (entry.kind) {
                                            LocalMediaKind.VIDEO -> Icons.Rounded.VideoLibrary
                                            LocalMediaKind.IMAGE -> Icons.Rounded.Image
                                            LocalMediaKind.AUDIO -> Icons.Rounded.AudioFile
                                        },
                                        contentDescription = entry.kind.label,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.name, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${entry.kind.label} • ${formatMediaSize(entry.sizeBytes)}", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isSelected) {
                                                releaseAudio()
                                                selectedItem = null
                                            }
                                            mediaQueue.remove(entry)
                                        }
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, "Remove", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMediaSize(bytes: Long): String {
    if (bytes <= 0L) return "Local media"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) String.format(Locale.US, "%.2f MB", mb)
    else String.format(Locale.US, "%.1f KB", bytes / 1024.0)
}
