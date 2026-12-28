package com.salz.aiodl.ui

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.salz.aiodl.MainViewModel
import com.salz.aiodl.data.TikWmData
import com.salz.aiodl.ui.theme.NeonCyan
import com.salz.aiodl.ui.theme.NeonPink
import com.salz.aiodl.ui.theme.NeonViolet
import com.salz.aiodl.ui.theme.TextMuted
import java.util.Locale

@Composable
fun AiodlScreen(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsState()
    val message by viewModel.message.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.consumeMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NeonBackground()
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp)
                    .padding(top = 10.dp, bottom = 28.dp)
            ) {
                Header()
                Spacer(Modifier.height(18.dp))
                LinkCard(
                    url = state.url,
                    loading = state.loading,
                    autoMode = state.autoMode,
                    onUrlChange = viewModel::updateUrl,
                    onAnalyze = viewModel::analyze,
                    onPaste = {
                        val text = readClipboard(context)
                        if (text.isNullOrBlank()) {
                            Toast.makeText(context, "Clipboard kosong.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.updateUrl(extractTikTokUrl(text))
                        }
                    }
                )

                val error = state.error
                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    ErrorCard(error)
                }

                val result = state.result
                if (result != null) {
                    Spacer(Modifier.height(16.dp))
                    ResultCard(
                        data = result,
                        downloading = state.downloading,
                        downloadProgress = state.downloadProgress,
                        downloadLabel = state.downloadLabel,
                        savedMessage = state.savedMessage,
                        onPreview = viewModel::showPreview,
                        onDownloadHd = { viewModel.downloadVideo(true) },
                        onDownloadSd = { viewModel.downloadVideo(false) },
                        onDownloadMusic = viewModel::downloadMusic,
                        onOpenTikTok = { openLink(context, state.url) }
                    )
                } else if (!state.loading) {
                    Spacer(Modifier.height(16.dp))
                    FeatureList()
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    "Data dari TikWM API publik · Unduh hanya konten yang boleh kamu simpan.",
                    color = TextMuted.copy(alpha = 0.75f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    val previewUrl = state.previewUrl
    if (previewUrl != null) {
        VideoPreviewDialog(url = previewUrl, onDismiss = viewModel::closePreview)
    }
}

@Composable
private fun NeonBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF07070F), Color(0xFF0D0A1F), Color(0xFF07070F))
                )
            )
    ) {
        Box(
            Modifier
                .offset(x = 210.dp, y = (-70).dp)
                .size(280.dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x5522D3EE), Color.Transparent)),
                    CircleShape
                )
        )
        Box(
            Modifier
                .offset(x = (-100).dp, y = 300.dp)
                .size(280.dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x44FF2D95), Color.Transparent)),
                    CircleShape
                )
        )
        Box(
            Modifier
                .offset(x = 190.dp, y = 600.dp)
                .size(260.dp)
                .background(
                    Brush.radialGradient(listOf(Color(0x44A855F7), Color.Transparent)),
                    CircleShape
                )
        )
    }
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(NeonCyan, NeonViolet, NeonPink))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Download,
                contentDescription = null,
                tint = Color(0xFF07070F),
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "AIODL",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .padding(bottom = 6.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NeonPink)
                )
            }
            Text(
                "TikTok Downloader · No Watermark",
                color = NeonCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun LinkCard(
    url: String,
    loading: Boolean,
    autoMode: Boolean,
    onUrlChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onPaste: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x14FFFFFF))
            .border(1.dp, Color(0x26FFFFFF), shape)
            .padding(16.dp)
    ) {
        Text(
            if (autoMode) "Link dari Share TikTok" else "Tempel link TikTok",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = url,
            onValueChange = onUrlChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("https://vt.tiktok.com/...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = NeonCyan) },
            trailingIcon = {
                IconButton(onClick = onPaste) {
                    Icon(
                        Icons.Rounded.ContentPaste,
                        contentDescription = "Tempel dari clipboard",
                        tint = TextMuted
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { onAnalyze() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedContainerColor = Color(0x33000000),
                unfocusedContainerColor = Color(0x33000000),
                cursorColor = NeonCyan,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLeadingIconColor = NeonCyan,
                unfocusedLeadingIconColor = TextMuted,
                focusedTrailingIconColor = Color.White,
                unfocusedTrailingIconColor = TextMuted,
                focusedPlaceholderColor = TextMuted,
                unfocusedPlaceholderColor = TextMuted
            )
        )
        Spacer(Modifier.height(12.dp))
        GradientButton(
            text = when {
                loading -> "Mengambil data..."
                autoMode -> "Unduh Otomatis"
                else -> "Ambil Video"
            },
            loading = loading,
            enabled = !loading,
            onClick = onAnalyze
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (autoMode) {
                "Mode share aktif: video HD otomatis diunduh dan disimpan ke Galeri."
            } else {
                "Bisa juga share link TikTok langsung ke aplikasi ini untuk unduh otomatis."
            },
            color = if (autoMode) NeonCyan else TextMuted,
            fontSize = 11.5.sp
        )
    }
}

@Composable
private fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val shape = RoundedCornerShape(16.dp)
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(NeonCyan, NeonViolet, NeonPink))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF2A2A40), Color(0xFF2A2A40)))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color(0xFF07070F),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    Icons.Rounded.Download,
                    contentDescription = null,
                    tint = if (enabled) Color(0xFF07070F) else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text,
                color = if (enabled) Color(0xFF07070F) else TextMuted,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SecondaryButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(Color(0xFF1B1B32))
            .border(1.dp, Color(0x33FFFFFF), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun ErrorCard(message: String) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x22FF4D6D))
            .border(1.dp, Color(0x55FF4D6D), shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = Color(0xFFFF8FA3),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(message, color = Color(0xFFFFC2CC), fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun ResultCard(
    data: TikWmData,
    downloading: Boolean,
    downloadProgress: Float?,
    downloadLabel: String?,
    savedMessage: String?,
    onPreview: () -> Unit,
    onDownloadHd: () -> Unit,
    onDownloadSd: () -> Unit,
    onDownloadMusic: () -> Unit,
    onOpenTikTok: () -> Unit
) {
    val cover = normalizeUrl(data.originCover ?: data.cover ?: data.aiDynamicCover)
    val shape = RoundedCornerShape(22.dp)
    val hasMusic = !data.music.isNullOrBlank() || !data.musicInfo?.play.isNullOrBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x14FFFFFF))
            .border(1.dp, Color(0x26FFFFFF), shape)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF171728))
                .clickable(onClick = onPreview)
        ) {
            if (cover != null) {
                AsyncImage(
                    model = cover,
                    contentDescription = "Cover video",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0x66000000))
                    .border(1.dp, Color(0x66FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = "Preview",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            val duration = formatDuration(data.duration)
            if (duration.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xAA000000))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        duration,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        val title = data.title?.takeIf { it.isNotBlank() } ?: "Video TikTok"
        Text(
            title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            val avatar = normalizeUrl(data.author?.avatar)
            if (avatar != null) {
                AsyncImage(
                    model = avatar,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF26263F))
                )
            } else {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(NeonCyan, NeonPink)))
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                val nick = data.author?.nickname?.takeIf { it.isNotBlank() } ?: "TikTok Creator"
                Text(
                    nick,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val uid = data.author?.uniqueId?.takeIf { it.isNotBlank() }
                if (uid != null) {
                    Text(
                        "@$uid",
                        color = TextMuted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        StatsRow(data)
        Spacer(Modifier.height(14.dp))

        if (downloading) {
            val progressShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(progressShape)
                    .background(Color(0x1F22D3EE))
                    .border(1.dp, Color(0x4422D3EE), progressShape)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = NeonCyan,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Mengunduh ${downloadLabel ?: "video"}...",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    if (downloadProgress != null) {
                        Text(
                            "${(downloadProgress * 100).toInt()}%",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (downloadProgress != null) {
                    LinearProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                        color = NeonCyan,
                        trackColor = Color(0x33FFFFFF)
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                        color = NeonCyan,
                        trackColor = Color(0x33FFFFFF)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        } else {
            val saved = savedMessage
            if (saved != null) {
                val savedShape = RoundedCornerShape(14.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(savedShape)
                        .background(Color(0x2216A34A))
                        .border(1.dp, Color(0x5516A34A), savedShape)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(saved, color = Color(0xFFB7F7C8), fontSize = 12.5.sp, lineHeight = 17.sp)
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        val hdLabel = data.hdSize?.let { "Video HD · ${formatSize(it)}" } ?: "Video HD"
        GradientButton(text = hdLabel, onClick = onDownloadHd, enabled = !downloading)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(
                text = "Video",
                icon = Icons.Rounded.Download,
                onClick = onDownloadSd,
                modifier = Modifier.weight(1f),
                enabled = !downloading
            )
            SecondaryButton(
                text = "MP3",
                icon = Icons.Rounded.MusicNote,
                onClick = onDownloadMusic,
                modifier = Modifier.weight(1f),
                enabled = !downloading && hasMusic
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenTikTok)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.OpenInNew,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Buka di TikTok",
                color = NeonCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            "Video → Galeri (DCIM/AIODL) · MP3 → Music/AIODL",
            color = TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatsRow(data: TikWmData) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatItem("Views", formatCount(data.playCount), Modifier.weight(1f))
        StatItem("Likes", formatCount(data.diggCount), Modifier.weight(1f))
        StatItem("Komentar", formatCount(data.commentCount), Modifier.weight(1f))
        StatItem("Share", formatCount(data.shareCount), Modifier.weight(1f))
    }
}

@Composable
private fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x1F000000))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(label, color = TextMuted, fontSize = 10.5.sp)
    }
}

@Composable
private fun FeatureList() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Yang bisa kamu lakukan", style = MaterialTheme.typography.titleMedium, color = Color.White)
        FeatureRow(
            "01",
            "Share dari TikTok",
            "Pencet panah Share → pilih AIODL, video HD langsung diunduh ke Galeri."
        )
        FeatureRow(
            "02",
            "Tempel link manual",
            "Bisa juga tempel link TikTok langsung di halaman ini."
        )
        FeatureRow(
            "03",
            "Preview & MP3",
            "Ketuk cover untuk memutar video sebelum mengunduh, atau simpan audionya."
        )
    }
}

@Composable
private fun FeatureRow(num: String, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x12FFFFFF))
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(NeonCyan, NeonViolet))),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = Color(0xFF07070F), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(desc, color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun VideoPreviewDialog(url: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val exoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = exoPlayer
                        useController = true
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
                    .background(Color(0x66000000), CircleShape)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White)
            }
        }
    }
}

private fun readClipboard(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}

private fun extractTikTokUrl(text: String): String {
    val trimmed = text.trim()
    val match = Regex("https?://\\S+").find(trimmed)
    return (match?.value ?: trimmed).trimEnd('.', ',', ')')
}

private fun openLink(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

private fun normalizeUrl(url: String?): String? {
    val u = url?.trim().orEmpty()
    if (u.isEmpty()) return null
    return when {
        u.startsWith("//") -> "https:$u"
        u.startsWith("http://") || u.startsWith("https://") -> u
        else -> "https://$u"
    }
}

private fun formatDuration(seconds: Int?): String {
    val s = seconds ?: return ""
    if (s <= 0) return ""
    val m = s / 60
    val r = s % 60
    return String.format(Locale.US, "%d:%02d", m, r)
}

private fun formatSize(bytes: Long?): String {
    val b = bytes ?: return "-"
    return when {
        b >= 1_073_741_824L -> String.format(Locale.US, "%.2f GB", b / 1_073_741_824.0)
        b >= 1_048_576L -> String.format(Locale.US, "%.1f MB", b / 1_048_576.0)
        b >= 1024L -> String.format(Locale.US, "%d KB", b / 1024)
        else -> "$b B"
    }
}

private fun formatCount(value: Long?): String {
    val v = value ?: return "-"
    return when {
        v >= 1_000_000 -> String.format(Locale.US, "%.1fM", v / 1_000_000.0)
        v >= 1_000 -> String.format(Locale.US, "%.1fK", v / 1_000.0)
        else -> v.toString()
    }
}
