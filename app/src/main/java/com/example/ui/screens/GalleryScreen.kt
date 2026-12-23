package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.GalleryItem
import com.example.data.GalleryType
import com.example.data.RoleMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Purple
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StudentOrangeSoft
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import com.example.viewmodel.MediaViewerContent
import java.io.File

@Composable
fun GalleryScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onAddImage: (String, Uri, () -> Unit) -> Unit,
    onAddVideo: (String, Uri, () -> Unit) -> Unit,
    onAddPdf: (String, Uri, () -> Unit) -> Unit,
    onDeleteItem: (GalleryItem) -> Unit,
    onSetAsLogo: (GalleryItem) -> Unit,
    onResetLogo: () -> Unit,
    onOpenMedia: (MediaViewerContent) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var title by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onAddImage(title, uri) { title = "" }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onAddVideo(title, uri) { title = "" }
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onAddPdf(title, uri) { title = "" }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Gallery",
            subtitle = "${uiState.data.gallery.size} media files",
            onBack = onBack,
            trailing = if (isAdmin && uiState.data.logoPath != null) {
                {
                    OutlinedButton(
                        onClick = onResetLogo,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Slate700, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset Logo", color = Slate700, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else null
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isAdmin) {
                GcssCard(padding = 14.dp) {
                    Text("Upload Media (Max 2.5 MB for Video/PDF)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Slate900)
                    Spacer(Modifier.height(8.dp))
                    GcssInputField(
                        fieldId = "gallery_title",
                        value = title,
                        label = "Caption / Title (Optional)",
                        placeholder = "e.g., Computer Lab Batch",
                        keypadState = uiState.keypad,
                        onOpenKeypad = onOpenKeypad,
                        onSyncValue = onSyncKeypadValue,
                        onValueChange = { title = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("gallery_upload_photo"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Purple)
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Photo", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("gallery_upload_video"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Video", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("gallery_upload_pdf"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (uiState.data.gallery.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Collections,
                    title = "Gallery is empty",
                    subtitle = if (isAdmin) "Upload campus photos, short videos, or PDFs above." else "Photos and documents from GCSS will appear here."
                )
            } else {
                // 2-column grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.data.gallery.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                GalleryItemCard(
                                    item = item,
                                    isAdmin = isAdmin,
                                    onOpen = {
                                        val viewer = when (item.type) {
                                            GalleryType.IMAGE -> MediaViewerContent.Image(item.title, item.filePath)
                                            GalleryType.VIDEO -> MediaViewerContent.Video(item.title, item.filePath)
                                            GalleryType.PDF -> MediaViewerContent.Pdf(item.title, item.filePath)
                                        }
                                        onOpenMedia(viewer)
                                    },
                                    onSetLogo = { onSetAsLogo(item) },
                                    onDelete = { onDeleteItem(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryItemCard(
    item: GalleryItem,
    isAdmin: Boolean,
    onOpen: () -> Unit,
    onSetLogo: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    GcssCard(modifier = modifier, padding = 8.dp, onClick = onOpen) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.1f)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    when (item.type) {
                        GalleryType.IMAGE -> Slate100
                        GalleryType.VIDEO -> PurpleSoft
                        GalleryType.PDF -> StudentOrangeSoft
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when (item.type) {
                GalleryType.IMAGE -> {
                    AsyncImage(
                        model = File(item.filePath),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                GalleryType.VIDEO -> {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = "Video", tint = Purple, modifier = Modifier.size(44.dp))
                }
                GalleryType.PDF -> {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = "PDF", tint = RedAlert, modifier = Modifier.size(44.dp))
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Text(
                    text = item.type.name,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Slate900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isAdmin) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.type == GalleryType.IMAGE) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = EmeraldSoft,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .clickable(onClick = onSetLogo)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                "Set Logo",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark
                            )
                        }
                    }
                } else {
                    Text(
                        item.fileSizeBytes.takeIf { it > 0 }?.let { com.example.data.FormatUtils.formatFileSize(it) } ?: "",
                        fontSize = 10.sp,
                        color = Slate500
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete media", tint = RedAlert, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
