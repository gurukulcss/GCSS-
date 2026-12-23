package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.RoleMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.components.safeStartViewIntent
import com.example.ui.theme.CardBorder
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Rose
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout

@Composable
fun OnlinePracticeScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onAddLiveClass: (String, String) -> Boolean,
    onDeleteLiveClass: (String) -> Unit,
    onToast: (String) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val context = LocalContext.current
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var title by remember { mutableStateOf("") }
    var youtubeUrl by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Online Practice",
            subtitle = "YouTube Live & recorded classes",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isAdmin) {
                GcssCard(padding = 14.dp) {
                    Text("Add YouTube Live / Class Link", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(8.dp))
                    GcssInputField(
                        fieldId = "live_title",
                        value = title,
                        label = "Class Title",
                        placeholder = "e.g., MS Excel Formula Practice",
                        keypadState = uiState.keypad,
                        onOpenKeypad = onOpenKeypad,
                        onSyncValue = onSyncKeypadValue,
                        onValueChange = { title = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    GcssInputField(
                        fieldId = "live_url",
                        value = youtubeUrl,
                        label = "YouTube URL or 11-char ID",
                        placeholder = "https://youtu.be/... or /live/...",
                        keypadState = uiState.keypad,
                        onOpenKeypad = onOpenKeypad,
                        onSyncValue = onSyncKeypadValue,
                        onValueChange = { youtubeUrl = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (onAddLiveClass(title, youtubeUrl)) {
                                title = ""
                                youtubeUrl = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_live_class_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Rose)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Live Class", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (uiState.data.liveClasses.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.LiveTv,
                    title = "No live classes added",
                    subtitle = if (isAdmin) "Paste any YouTube watch, youtu.be, /live/, /embed/, /shorts/, or 11-char ID." else "Live practice videos will appear here."
                )
            } else {
                uiState.data.liveClasses.forEach { live ->
                    GcssCard(padding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(live.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Slate900)
                                Text("Video ID: ${live.videoId}", fontSize = 11.sp, color = Slate500)
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onDeleteLiveClass(live.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete class", tint = RedAlert, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        YouTubeEmbedPlayer(
                            videoId = live.videoId,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                safeStartViewIntent(context, "https://www.youtube.com/watch?v=${live.videoId}") {
                                    onToast("Could not open YouTube")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Slate700, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open on YouTube", color = Slate700, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeEmbedPlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val html = remember(videoId) {
        """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          html, body { margin:0; padding:0; background:#000; width:100%; height:100%; overflow:hidden; }
          iframe { width:100%; height:100%; border:0; }
        </style>
        </head>
        <body>
          <iframe src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
            allowfullscreen></iframe>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
            }
        },
        update = { webView ->
            webView.tag = videoId
        },
        modifier = modifier
    )
}
