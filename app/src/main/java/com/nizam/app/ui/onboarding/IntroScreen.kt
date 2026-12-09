package com.nizam.app.ui.onboarding

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp

@Composable
fun IntroScreen(onStarted: () -> Unit) {
    val context = LocalContext.current
    val videoId = remember(context) {
        context.resources.getIdentifier("intro_balance", "raw", context.packageName)
    }
    val videoError = remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("دائرة التوازن النفسي", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "رحلة تأمل في ثمانية جوانب من حياتك، بخطوات صغيرة وأدوات تساعدك على النمو دون لوم أو مقارنة.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                if (videoId != 0 && !videoError.value) {
                    val videoView = remember(videoId) {
                        VideoView(context).apply {
                            setVideoURI(Uri.parse("android.resource://${context.packageName}/$videoId"))
                            setOnPreparedListener { it.isLooping = true; start() }
                            setOnErrorListener { _, _, _ ->
                                videoError.value = true
                                true
                            }
                        }
                    }
                    DisposableEffect(videoView) {
                        onDispose { videoView.stopPlayback() }
                    }
                    AndroidView(
                        factory = { videoView },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "سيظهر هنا فيديو التعريف عند إضافة intro_balance.mp4",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Button(
                onClick = onStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text("ابدأ تقييمك الآن")
            }
        }
    }
}
