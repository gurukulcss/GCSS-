package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Certificate
import com.example.data.FormatUtils
import com.example.data.RoleMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.CardBorder
import com.example.ui.theme.Cyan
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.RedAlert
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StudentOrange
import com.example.ui.theme.StudentOrangeDark
import com.example.ui.theme.StudentOrangeSoft
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import com.example.viewmodel.MediaViewerContent

@Composable
fun ResultScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onUploadCertificate: (String, String, Uri, () -> Unit) -> Unit,
    onDeleteCertificate: (Certificate) -> Unit,
    onDeleteAllCertificates: () -> Unit,
    onOpenMedia: (MediaViewerContent) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var studentName by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadCertificate(studentName, rollNo, uri) {
                studentName = ""
                rollNo = ""
            }
        }
    }

    val filtered = remember(uiState.data.certificates, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) uiState.data.certificates
        else uiState.data.certificates.filter {
            it.studentName.lowercase().contains(q) || it.rollNo.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Results & Certificates",
            subtitle = if (isAdmin) "Upload PDF certificates (max 2.5 MB)" else "Search & check your certificate",
            onBack = onBack,
            trailing = if (isAdmin && uiState.data.certificates.isNotEmpty()) {
                {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RedSoft,
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onDeleteAllCertificates() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Delete All", tint = RedAlert, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("All", color = RedAlert, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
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
                    Text("Upload Certificate PDF", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GcssInputField(
                            fieldId = "cert_name",
                            value = studentName,
                            label = "Student Name",
                            placeholder = "Full name",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { studentName = it },
                            modifier = Modifier.weight(1.2f)
                        )
                        GcssInputField(
                            fieldId = "cert_roll",
                            value = rollNo,
                            label = "Roll No",
                            placeholder = "e.g., 1042",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { rollNo = it },
                            layout = KeypadLayout.NUM,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upload_cert_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudentOrange)
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick PDF & Upload (Max 2.5 MB)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            GcssInputField(
                fieldId = "cert_search",
                value = search,
                label = "",
                placeholder = "Search by student name or roll no...",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate500, modifier = Modifier.size(18.dp)) }
            )

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Description,
                    title = "No certificates found",
                    subtitle = if (isAdmin) "Upload a student PDF certificate above." else "Ask your teacher if your result is published."
                )
            } else {
                filtered.forEach { cert ->
                    GcssCard(padding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StudentOrangeSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = StudentOrangeDark, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cert.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "Roll: ${cert.rollNo} · ${FormatUtils.formatFileSize(cert.fileSizeBytes)}",
                                    fontSize = 11.5.sp,
                                    color = Slate500,
                                    style = TabularStyle
                                )
                            }
                            Button(
                                onClick = {
                                    onOpenMedia(MediaViewerContent.Pdf("${cert.studentName} (${cert.rollNo})", cert.filePath))
                                },
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AdminBlue),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Check", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onDeleteCertificate(cert) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete certificate", tint = RedAlert, modifier = Modifier.size(20.dp))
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
fun NoticeScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onPublishNotice: (String, String) -> Boolean,
    onDeleteNotice: (String) -> Unit,
    onSendStudentMessage: (String, String, String, String) -> Boolean,
    onOpenMessagesPage: () -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var noticeTitle by remember { mutableStateOf("") }
    var noticeBody by remember { mutableStateOf("") }

    var msgName by remember(uiState.activeStudent) { mutableStateOf(uiState.activeStudent?.name ?: "") }
    var msgMobile by remember(uiState.activeStudent) { mutableStateOf(uiState.activeStudent?.mobile ?: "") }
    var msgBody by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Notice Board & Inbox",
            subtitle = if (isAdmin) "Publish alerts & view student messages" else "Latest announcements & chat",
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
                    Text("Publish New Notice", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(10.dp))
                    GcssInputField(
                        fieldId = "notice_title",
                        value = noticeTitle,
                        label = "Notice Title",
                        placeholder = "e.g., Holiday Tomorrow",
                        keypadState = uiState.keypad,
                        onOpenKeypad = onOpenKeypad,
                        onSyncValue = onSyncKeypadValue,
                        onValueChange = { noticeTitle = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    GcssInputField(
                        fieldId = "notice_body",
                        value = noticeBody,
                        label = "Message",
                        placeholder = "Write announcement details...",
                        keypadState = uiState.keypad,
                        onOpenKeypad = onOpenKeypad,
                        onSyncValue = onSyncKeypadValue,
                        onValueChange = { noticeBody = it },
                        multiline = true
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (onPublishNotice(noticeTitle, noticeBody)) {
                                noticeTitle = ""
                                noticeBody = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("publish_notice_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RedAlert)
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Publish Notice", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Notices (${uiState.data.notices.size})", style = MaterialTheme.typography.titleMedium)
            if (uiState.data.notices.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Campaign,
                    title = "No notices yet",
                    subtitle = if (isAdmin) "Publish an announcement to notify students." else "All institute updates will appear here."
                )
            } else {
                uiState.data.notices.forEach { notice ->
                    GcssCard(padding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(RedSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = RedAlert, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(notice.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Slate900)
                                    Text(
                                        FormatUtils.formatTimestamp(notice.createdAt),
                                        fontSize = 10.5.sp,
                                        color = Slate500,
                                        style = TabularStyle
                                    )
                                }
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onDeleteNotice(notice.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete notice", tint = RedAlert, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(notice.body, fontSize = 13.sp, color = Slate700)
                    }
                }
            }

            HorizontalDivider(color = DividerLight)

            if (isAdmin) {
                GcssCard(padding = 14.dp, onClick = onOpenMessagesPage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(CyanSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, tint = Cyan, modifier = Modifier.size(21.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Student Inbox", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Text(
                                "${uiState.data.messages.size} total · ${uiState.unreadMessageCount} unread",
                                fontSize = 11.5.sp,
                                color = Slate500,
                                style = TabularStyle
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenMessagesPage,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Open", color = AdminBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                GcssCard(padding = 14.dp) {
                    Text("Message Admin", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GcssInputField(
                            fieldId = "notice_msg_name",
                            value = msgName,
                            label = "Your Name",
                            placeholder = "Name",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { msgName = it },
                            modifier = Modifier.weight(1f)
                        )
                        GcssInputField(
                            fieldId = "notice_msg_mobile",
                            value = msgMobile,
                            label = "Mobile",
                            placeholder = "10 digits",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { msgMobile = FormatUtils.normalizeDigits(it).take(10) },
                            layout = KeypadLayout.NUM,
                            maxLength = 10,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    GcssInputField(
                        fieldId = "notice_msg_body",
                        value = msgBody,
                        label = "Message",
                        placeholder = "Ask about batch, fees, or certificate...",
                        keypadState = uiState.keypad,
                        onOpenKeypad = onOpenKeypad,
                        onSyncValue = onSyncKeypadValue,
                        onValueChange = { msgBody = it },
                        multiline = true
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (onSendStudentMessage(msgName, msgMobile, "Notice Inquiry", msgBody)) {
                                msgBody = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Send Message", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
