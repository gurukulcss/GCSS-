package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.Batch
import com.example.data.Course
import com.example.data.FeePayment
import com.example.data.FormatUtils
import com.example.data.GalleryItem
import com.example.data.GalleryType
import com.example.data.Student
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RedAlert
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.KeypadLayout
import com.example.viewmodel.KeypadState
import com.example.viewmodel.MediaViewerContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun LogoModal(
    currentLogoPath: String?,
    galleryImages: List<GalleryItem>,
    onUploadLogo: (Uri) -> Unit,
    onSelectGalleryImage: (GalleryItem) -> Unit,
    onResetLogo: () -> Unit,
    onDismiss: () -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadLogo(uri)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Institute Header Logo", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Slate500)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoBox(
                        logoPath = currentLogoPath,
                        size = 58.dp,
                        cornerRadius = 14.dp,
                        backgroundColor = NavyDeep,
                        borderColor = NavyDeep
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentLogoPath != null) "Custom Logo Active" else "Default 'G' Logo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                        Text(
                            text = "Kept separate from Gallery photos and synced to keypad watermark.",
                            fontSize = 11.5.sp,
                            color = Slate500
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logo_upload_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Upload Custom Logo", fontWeight = FontWeight.Bold)
                }

                if (galleryImages.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Or pick from Gallery images:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate700
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(galleryImages, key = { it.id }) { img ->
                            AsyncImage(
                                model = File(img.filePath),
                                contentDescription = img.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                                    .clickable { onSelectGalleryImage(img) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onResetLogo,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logo_reset_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp), tint = Slate700)
                    Spacer(Modifier.width(6.dp))
                    Text("Reset to Default 'G'", color = Slate700, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ResetConfirmModal(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(RedSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = RedAlert, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Delete Forever?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "This permanently clears all students, fees, courses, batches, certificates, gallery files, live classes, quizzes, and messages from this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text("Cancel", color = Slate700, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_reset_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RedAlert)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset All", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SendStudentModal(
    student: Student,
    sessionId: Long,
    course: Course?,
    batch: Batch?,
    keypadState: KeypadState,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncValue: (String, String) -> Unit,
    onSendInApp: (String, String) -> Unit,
    onCopyToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val inviteLink = remember(student, course, batch) {
        FormatUtils.encodeStudentInviteLink(student, course, batch)
    }
    var subject by remember(student.id, sessionId) {
        mutableStateOf("Welcome to Gurukul Computer Shiksha Sansthan")
    }
    var message by remember(student.id, sessionId) {
        val batchText = batch?.let { "${it.name} (${FormatUtils.formatTime12(it.startTime24)})" } ?: "Assigned Batch"
        val courseText = course?.name ?: "Course"
        mutableStateOf(
            "Dear ${student.name},\nYour admission is confirmed at GCSS!\nID: ${student.id}\nCourse: $courseText | Batch: $batchText\nMonthly Fee: ${FormatUtils.formatCurrency(student.feeAmount)}\nStudent App Link: $inviteLink"
        )
    }

    // Bottom-sheet overlay anchored cleanly above bottom
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clickable(enabled = false) {}
                .padding(bottom = if (keypadState.isOpen) 250.dp else 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Send Student App & Welcome", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${student.name} · ${student.mobile}",
                            fontSize = 12.sp,
                            color = Slate500,
                            style = TabularStyle
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Slate500)
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Invite Link Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate100,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = inviteLink,
                            fontSize = 11.sp,
                            color = Slate700,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AdminBlue,
                            modifier = Modifier.clickable {
                                copyToClipboard(context, "GCSS Invite Link", inviteLink)
                                onCopyToast("Student link copied")
                            }
                        ) {
                            Text(
                                "Copy Link",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                GcssInputField(
                    fieldId = "send_modal_subject",
                    value = subject,
                    label = "Subject",
                    placeholder = "Enter subject",
                    keypadState = keypadState,
                    onOpenKeypad = onOpenKeypad,
                    onSyncValue = onSyncValue,
                    onValueChange = { subject = it }
                )
                Spacer(Modifier.height(10.dp))
                GcssInputField(
                    fieldId = "send_modal_message",
                    value = message,
                    label = "Welcome Message",
                    placeholder = "Write message...",
                    keypadState = keypadState,
                    onOpenKeypad = onOpenKeypad,
                    onSyncValue = onSyncValue,
                    onValueChange = { message = it },
                    multiline = true,
                    maxLength = 1200
                )
                Spacer(Modifier.height(14.dp))

                // Action Buttons Row 1: WhatsApp & SMS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val digits = FormatUtils.normalizeDigits(student.mobile)
                            val phone = if (digits.length == 10) "91$digits" else digits
                            val encoded = Uri.encode(message)
                            safeStartViewIntent(context, "https://wa.me/$phone?text=$encoded") {
                                onCopyToast("WhatsApp not available")
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("send_whatsapp_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val digits = FormatUtils.normalizeDigits(student.mobile)
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$digits")).apply {
                                putExtra("sms_body", message)
                            }
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                onCopyToast("SMS app not available")
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("send_sms_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Send SMS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                // Action Buttons Row 2: Copy Message & Send In-App
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            copyToClipboard(context, "GCSS Welcome Message", message)
                            onCopyToast("Message copied")
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = Slate700)
                        Spacer(Modifier.width(5.dp))
                        Text("Copy Msg", fontSize = 12.sp, color = Slate700, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onSendInApp(subject, message)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("send_in_app_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Send In-App", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Minimal top-anchored Quick Message dialog for Contact screen so it stays cleanly above the BrandedKeypad.
 * Contains ONLY textarea + Send button as requested.
 */
@Composable
fun QuickMessageDialog(
    student: Student,
    keypadState: KeypadState,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncValue: (String, String) -> Unit,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var body by remember(student.id) { mutableStateOf("") }
    LaunchedEffect(student.id) {
        onOpenKeypad(
            "quick_msg_body",
            "Message ${student.name}",
            "",
            KeypadLayout.ABC,
            true,
            false,
            600,
            { body = it },
            null
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            shadowElevation = 8.dp,
            modifier = Modifier
                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                GcssInputField(
                    fieldId = "quick_msg_body",
                    value = body,
                    label = "",
                    placeholder = "Write message for ${student.name}...",
                    keypadState = keypadState,
                    onOpenKeypad = onOpenKeypad,
                    onSyncValue = onSyncValue,
                    onValueChange = { body = it },
                    multiline = true,
                    maxLength = 600
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (body.isNotBlank()) {
                            onSend(body)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quick_msg_send_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Send", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FeeHistoryBottomSheet(
    student: Student,
    courseName: String,
    payments: List<FeePayment>,
    isAdmin: Boolean,
    onPayNextMonth: () -> Unit,
    onMarkUnpaid: (FeePayment) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = CardWhite,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(student.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${student.id} · $courseName · ${student.mobile}",
                            fontSize = 12.sp,
                            color = Slate500,
                            style = TabularStyle
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Slate500)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Next Due Month", fontSize = 11.sp, color = EmeraldDark, fontWeight = FontWeight.SemiBold)
                            Text(
                                FormatUtils.formatMonthYear(student.nextDueMonthIndex, student.nextDueYear),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate900,
                                style = TabularStyle
                            )
                        }
                        if (isAdmin) {
                            Button(
                                onClick = onPayNextMonth,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    "PAY ${FormatUtils.formatCurrency(student.feeAmount)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    style = TabularStyle
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    "Paid History (${payments.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Spacer(Modifier.height(8.dp))
                if (payments.isEmpty()) {
                    Text(
                        "No payments recorded yet.",
                        fontSize = 12.5.sp,
                        color = Slate500,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 260.dp)
                    ) {
                        items(payments, key = { it.id }) { p ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Slate100,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            FormatUtils.formatMonthYear(p.monthIndex, p.year),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Slate900,
                                            style = TabularStyle
                                        )
                                        Text(
                                            FormatUtils.formatTimestamp(p.paidAt),
                                            fontSize = 11.sp,
                                            color = Slate500,
                                            style = TabularStyle
                                        )
                                    }
                                    Text(
                                        FormatUtils.formatCurrency(p.amount, decimals = true),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldDark,
                                        fontSize = 13.sp,
                                        style = TabularStyle
                                    )
                                    if (isAdmin) {
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = RedSoft,
                                            modifier = Modifier.clickable { onMarkUnpaid(p) }
                                        ) {
                                            Text(
                                                "Unpaid",
                                                color = RedAlert,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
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
}

@Composable
fun PdfAndMediaViewerModal(
    content: MediaViewerContent,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyDeep)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val title = when (content) {
                        is MediaViewerContent.Pdf -> content.title
                        is MediaViewerContent.Image -> content.title
                        is MediaViewerContent.Video -> content.title
                    }
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close viewer", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when (content) {
                        is MediaViewerContent.Image -> {
                            AsyncImage(
                                model = File(content.filePath),
                                contentDescription = content.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(12.dp)
                            )
                        }
                        is MediaViewerContent.Video -> {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val mc = MediaController(ctx)
                                        mc.setAnchorView(this)
                                        setMediaController(mc)
                                        setVideoPath(content.filePath)
                                        start()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                        }
                        is MediaViewerContent.Pdf -> {
                            NativePdfViewer(filePath = content.filePath)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativePdfViewer(filePath: String) {
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val rendererHolder = remember(filePath) {
        try {
            val file = File(filePath)
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            pageCount = renderer.pageCount
            pfd to renderer
        } catch (e: Exception) {
            errorMsg = e.message ?: "Cannot open PDF file"
            null
        }
    }

    DisposableEffect(rendererHolder) {
        onDispose {
            try {
                renderedBitmap?.recycle()
                rendererHolder?.second?.close()
                rendererHolder?.first?.close()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(rendererHolder, pageIndex) {
        val pair = rendererHolder ?: return@LaunchedEffect
        val bmp = withContext(Dispatchers.IO) {
            try {
                val page = pair.second.openPage(pageIndex.coerceIn(0, (pair.second.pageCount - 1).coerceAtLeast(0)))
                val scale = 2
                val bitmap = Bitmap.createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                bitmap
            } catch (_: Exception) {
                null
            }
        }
        renderedBitmap = bmp
    }

    if (errorMsg != null) {
        Text(text = errorMsg ?: "Error loading PDF", color = Color.White, modifier = Modifier.padding(16.dp))
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                val bmp = renderedBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "PDF Page ${pageIndex + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                    )
                } else {
                    Text("Rendering PDF...", color = Color.White.copy(alpha = 0.7f))
                }
            }
            if (pageCount > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyDeep)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (pageIndex > 0) pageIndex-- },
                        enabled = pageIndex > 0
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous page", tint = Color.White)
                    }
                    Text(
                        text = "Page ${pageIndex + 1} / $pageCount",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = TabularStyle
                    )
                    IconButton(
                        onClick = { if (pageIndex < pageCount - 1) pageIndex++ },
                        enabled = pageIndex < pageCount - 1
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next page", tint = Color.White)
                    }
                }
            }
        }
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun safeStartViewIntent(context: Context, url: String, onError: () -> Unit = {}) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
        onError()
    }
}

fun safeDialIntent(context: Context, phone: String, onError: () -> Unit = {}) {
    try {
        val digits = FormatUtils.normalizeDigits(phone)
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
        context.startActivity(intent)
    } catch (_: Exception) {
        onError()
    }
}
