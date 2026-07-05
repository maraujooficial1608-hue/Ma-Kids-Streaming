package com.example.ui.screens

import android.app.Activity
import android.os.Build
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import android.widget.Toast
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayerScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val videoId = viewModel.selectedVideoId
    val video = viewModel.currentVideoDetail

    // Load details if not loaded
    LaunchedEffect(videoId) {
        videoId?.let { viewModel.loadVideoDetails(it) }
    }

    if (video == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = BlueLight)
        }
        return
    }

    // Core Player States
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var subtitleLanguage by remember { mutableStateOf("Português") } // Off, Português, Inglês
    var videoQuality by remember { mutableStateOf("Auto") }
    var isChromecastConnected by remember { mutableStateOf(false) }
    
    // UI HUD Visibility (auto-hides after 4 seconds)
    var isHudVisible by remember { mutableStateOf(true) }
    
    // Speed Dialog
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }

    // Download offline simulation states
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0) }
    var isDownloaded by remember { mutableStateOf(false) }

    // Keep reference to MediaPlayer instance to modify speed and track state
    var mediaPlayerInstance by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoViewInstance by remember { mutableStateOf<VideoView?>(null) }

    val coroutineScope = rememberCoroutineScope()

    // Auto-hide HUD logic
    LaunchedEffect(isHudVisible) {
        if (isHudVisible) {
            delay(4000)
            isHudVisible = false
        }
    }

    // Track position update loop
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            videoViewInstance?.let { vv ->
                currentPosition = vv.currentPosition.toLong()
                duration = vv.duration.toLong()
                
                // Save watch progress to database periodically
                if (duration > 0) {
                    viewModel.saveProgress(video.id, currentPosition, duration)
                }
            }
        }
    }

    // Dynamic subtitles content based on current position (seconds)
    val currentSubtitleText = remember(currentPosition, subtitleLanguage) {
        if (subtitleLanguage == "Off") return@remember ""
        val seconds = currentPosition / 1000
        
        when (subtitleLanguage) {
            "Português" -> {
                when {
                    seconds in 0..5 -> "[Música de abertura tocando...]"
                    seconds in 6..12 -> "Apresentando: ${video.title}"
                    seconds in 13..19 -> "Uma jornada épica e maravilhosa em alta definição."
                    seconds in 20..30 -> "Disponível exclusivamente para Android no MA Streaming."
                    seconds in 31..45 -> "Tudo é gratuito! Ative o controle de velocidade no menu."
                    seconds in 46..60 -> "Assista de onde parou a qualquer momento."
                    else -> "Legendas em Português sintonizadas automaticamente."
                }
            }
            "Inglês" -> {
                when {
                    seconds in 0..5 -> "[Opening background music playing...]"
                    seconds in 6..12 -> "Presenting: ${video.title}"
                    seconds in 13..19 -> "A wonderful epic journey captured in high definition."
                    seconds in 20..30 -> "Exclusively available on Android at MA Streaming."
                    seconds in 31..45 -> "Everything is free! Adjust play speed via bottom HUD."
                    seconds in 46..60 -> "Resume watching whenever you return."
                    else -> "English captions synced perfectly."
                }
            }
            else -> ""
        }
    }

    // Enter Picture-in-Picture mode
    fun triggerPictureInPicture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val activity = context as? Activity
            activity?.enterPictureInPictureMode()
            Toast.makeText(context, "Modo Picture-in-Picture ativado!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Seu aparelho não suporta Picture-in-Picture.", Toast.LENGTH_SHORT).show()
        }
    }

    // Trigger Video Download simulation
    fun startDownloadSimulation() {
        if (isDownloaded) {
            Toast.makeText(context, "Esse vídeo já está disponível offline!", Toast.LENGTH_SHORT).show()
            return
        }
        isDownloading = true
        downloadProgress = 0
        coroutineScope.launch {
            while (downloadProgress < 100) {
                delay(120)
                downloadProgress += (5..15).random()
                if (downloadProgress > 100) downloadProgress = 100
            }
            isDownloading = false
            isDownloaded = true
            Toast.makeText(context, "Download concluído! Pronto para assistir offline.", Toast.LENGTH_LONG).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { isHudVisible = !isHudVisible }
    ) {
        // ==========================================
        // ACTUAL NATIVE VIDEO CANVAS LAYER
        // ==========================================
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    
                    val vv = VideoView(ctx).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        
                        // Load actual URL
                        setVideoURI(Uri.parse(video.videoUrl))
                        
                        setOnPreparedListener { mp ->
                            mediaPlayerInstance = mp
                            mp.isLooping = false
                            
                            // Load saved position if any
                            val savedProgress = viewModel.watchProgressMap[video.id]
                            if (savedProgress != null && savedProgress.first > 0) {
                                seekTo(savedProgress.first.toInt())
                                currentPosition = savedProgress.first
                            }
                            
                            // Adjust speed if previously set
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                try {
                                    mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            
                            duration = duration.toLong()
                            start()
                            isPlaying = true
                        }
                        
                        setOnCompletionListener {
                            isPlaying = false
                            viewModel.saveProgress(video.id, 0, duration) // finished watching
                        }
                        
                        setOnErrorListener { _, what, extra ->
                            Toast.makeText(ctx, "Não foi possível carregar este vídeo. Verifique sua conexão.", Toast.LENGTH_LONG).show()
                            isPlaying = false
                            false
                        }
                    }
                    videoViewInstance = vv
                    addView(vv)
                }
            },
            update = { _ ->
                // Safe state checks
                try {
                    mediaPlayerInstance?.let { mp ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (mp.playbackParams.speed != playbackSpeed) {
                                mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed)
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        )

        // ==========================================
        // SUBTITLES FLOATING LAYER
        // ==========================================
        if (currentSubtitleText.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isHudVisible) 110.dp else 40.dp)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = currentSubtitleText,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ==========================================
        // CHROMECAST SCREEN CASTING TRANSMISSION SIMULATION
        // ==========================================
        if (isChromecastConnected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CastConnected,
                        contentDescription = null,
                        tint = BlueLight,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Transmitindo para Chromecast...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Assistindo a \"${video.title}\" na Smart TV",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { isChromecastConnected = false },
                        colors = ButtonDefaults.buttonColors(containerColor = RedError),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Parar Transmissão", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ==========================================
        // DOWNLOADING PROGRESS OVERLAY
        // ==========================================
        if (isDownloading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = BlueLight,
                        modifier = Modifier.size(60.dp),
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Baixando \"${video.title}\" para assistir offline...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "$downloadProgress%",
                        color = BlueLight,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // ==========================================
        // PLAYER CONTROLS (HUD OVERLAY)
        // ==========================================
        AnimatedVisibility(
            visible = isHudVisible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -50 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -50 }),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            ) {
                // 1. Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                // Save watch state and return
                                videoViewInstance?.let { vv ->
                                    viewModel.saveProgress(video.id, vv.currentPosition.toLong(), vv.duration.toLong())
                                }
                                viewModel.navigateTo(Screen.VideoDetails, videoId = video.id)
                            }
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = video.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "MA Streaming Premium",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Top Action Icons
                    Row {
                        // Download button
                        IconButton(onClick = { startDownloadSimulation() }) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                                contentDescription = "Download",
                                tint = if (isDownloaded) Color(0xFF10B981) else Color.White
                            )
                        }
                        // Chromecast toggler
                        IconButton(onClick = { isChromecastConnected = !isChromecastConnected }) {
                            Icon(
                                imageVector = if (isChromecastConnected) Icons.Default.CastConnected else Icons.Default.Cast,
                                contentDescription = "Chromecast",
                                tint = if (isChromecastConnected) BlueLight else Color.White
                            )
                        }
                        // Picture in Picture toggler
                        IconButton(onClick = { triggerPictureInPicture() }) {
                            Icon(Icons.Default.PictureInPicture, contentDescription = "PIP", tint = Color.White)
                        }
                    }
                }

                // 2. Central Playback Actions (Play, Rewind, Fast Forward)
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    // Rewind 10s
                    IconButton(
                        onClick = {
                            videoViewInstance?.let { vv ->
                                var newPos = vv.currentPosition - 10000
                                if (newPos < 0) newPos = 0
                                vv.seekTo(newPos)
                                currentPosition = newPos.toLong()
                            }
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape).size(48.dp)
                    ) {
                        Icon(Icons.Default.Replay10, contentDescription = "Recuar 10s", tint = Color.White, modifier = Modifier.size(24.dp))
                    }

                    // Main Big Play/Pause
                    IconButton(
                        onClick = {
                            videoViewInstance?.let { vv ->
                                if (isPlaying) {
                                    vv.pause()
                                    isPlaying = false
                                } else {
                                    vv.start()
                                    isPlaying = true
                                }
                            }
                        },
                        modifier = Modifier.background(BluePrimary, CircleShape).size(64.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Forward 10s
                    IconButton(
                        onClick = {
                            videoViewInstance?.let { vv ->
                                var newPos = vv.currentPosition + 10000
                                if (newPos > vv.duration) newPos = vv.duration
                                vv.seekTo(newPos)
                                currentPosition = newPos.toLong()
                            }
                        },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape).size(48.dp)
                    ) {
                        Icon(Icons.Default.Forward10, contentDescription = "Avançar 10s", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                // 3. Bottom Controls Bar (Slider, Quality, Subtitle, Speed)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Time Slider Seekbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatPlayerTime(currentPosition), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Slider(
                            value = if (duration > 0) currentPosition.toFloat() else 0f,
                            onValueChange = { newValue ->
                                currentPosition = newValue.toLong()
                                videoViewInstance?.seekTo(newValue.toInt())
                            },
                            valueRange = 0f..(if (duration > 0) duration.toFloat() else 100f),
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = BlueLight,
                                activeTrackColor = BluePrimary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            )
                        )
                        Text(formatPlayerTime(duration), color = TextSecondary, fontSize = 11.sp)
                    }

                    // Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick speed selection indicator
                        Button(
                            onClick = { showSpeedDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = BlueLight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Velocidade: ${playbackSpeed}x", color = Color.White, fontSize = 11.sp)
                        }

                        // Subtitle indicator
                        Button(
                            onClick = { showSubtitleDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Subtitles, contentDescription = null, tint = BlueLight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Legendas: $subtitleLanguage", color = Color.White, fontSize = 11.sp)
                        }

                        // Quality indicator
                        Button(
                            onClick = { showQualityDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.HighQuality, contentDescription = null, tint = BlueLight, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Qualidade: $videoQuality", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    // SPEED CONTROLLER MODAL DIALOG
    if (showSpeedDialog) {
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            title = { Text("Velocidade de Reprodução", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playbackSpeed = speed
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${speed}x", color = Color.White, fontSize = 15.sp)
                            if (playbackSpeed == speed) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = BlueLight)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = NavySurface
        )
    }

    // SUBTITLES SELECTION DIALOG
    if (showSubtitleDialog) {
        AlertDialog(
            onDismissRequest = { showSubtitleDialog = false },
            title = { Text("Selecionar Legendas", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Off", "Português", "Inglês").forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    subtitleLanguage = lang
                                    showSubtitleDialog = false
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lang, color = Color.White, fontSize = 15.sp)
                            if (subtitleLanguage == lang) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = BlueLight)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSubtitleDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = NavySurface
        )
    }

    // QUALITY SELECTION DIALOG
    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Qualidade de Reprodução", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Auto (Recomendada)", "480p", "720p HD", "1080p Full HD", "4K Ultra HD").forEach { q ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    videoQuality = q.replace(" (Recomendada)", "").replace(" HD", "").replace(" Full HD", "").replace(" Ultra HD", "")
                                    showQualityDialog = false
                                    Toast.makeText(context, "Qualidade ajustada para $q", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(q, color = Color.White, fontSize = 15.sp)
                            if (videoQuality == q.replace(" (Recomendada)", "").replace(" HD", "").replace(" Full HD", "").replace(" Ultra HD", "")) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = BlueLight)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = NavySurface
        )
    }
}

// Player specific time formatting
fun formatPlayerTime(ms: Long): String {
    if (ms <= 0) return "00:00"
    val seconds = ms / 1000
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    
    return if (h > 0) {
        String.format("%02d:%02d:%02d", h, m, s)
    } else {
        String.format("%02d:%02d", m, s)
    }
}
