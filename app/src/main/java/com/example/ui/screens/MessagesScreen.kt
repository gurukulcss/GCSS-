package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.RoleMode
import com.example.data.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.components.safeDialIntent
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBlueSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.Cyan
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StudentOrange
import com.example.ui.theme.StudentOrangeSoft
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout

@Composable
fun MessagesScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSendStudentMessage: (String, String, String, String) -> Boolean,
    onOpenSendStudentModal: (Student) -> Unit,
    onReplyMessage: (String, String) -> Unit,
    onMarkRead: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onClearAllMessages: () -> Unit,
    onToast: (String) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = if (uiState.roleMode == RoleMode.ADMIN) "Student Inbox" else "Messages",
            subtitle = if (uiState.roleMode == RoleMode.ADMIN) "${uiState.unreadMessageCount} unread messages" else "Send a message to Admin",
            onBack = onBack,
            trailing = if (uiState.roleMode == RoleMode.ADMIN && uiState.data.messages.isNotEmpty()) {
                {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RedSoft,
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onClearAllMessages() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear All", tint = RedAlert, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Clear", color = RedAlert, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else null
        )

        if (uiState.roleMode == RoleMode.ADMIN) {
            AdminInboxContent(
                uiState = uiState,
                onOpenSendStudentModal = onOpenSendStudentModal,
                onReplyMessage = onReplyMessage,
                onMarkRead = onMarkRead,
                onDeleteMessage = onDeleteMessage,
                onToast = onToast,
                onOpenKeypad = onOpenKeypad,
                onSyncKeypadValue = onSyncKeypadValue
            )
        } else {
            StudentMessagesContent(
                uiState = uiState,
                onSendStudentMessage = onSendStudentMessage,
                onOpenKeypad = onOpenKeypad,
                onSyncKeypadValue = onSyncKeypadValue
            )
        }
    }
}

@Composable
private fun AdminInboxContent(
    uiState: AppUiState,
    onOpenSendStudentModal: (Student) -> Unit,
    onReplyMessage: (String, String) -> Unit,
    onMarkRead: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onToast: (String) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val context = LocalContext.current
    var filterTab by remember { mutableIntStateOf(0) } // 0=All, 1=Unread
    var studentPickerExpanded by remember { mutableStateOf(false) }
    var replyingId by remember { mutableStateOf<String?>(null) }
    var replyDraft by remember { mutableStateOf("") }

    val filtered = remember(uiState.data.messages, filterTab) {
        if (filterTab == 1) uiState.data.messages.filter { !it.isFromAdmin && !it.isRead }
        else uiState.data.messages
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Student App Link / Message picker
        if (uiState.data.students.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { studentPickerExpanded = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("message_student_picker"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Message Student / Send Student App Link", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = studentPickerExpanded,
                    onDismissRequest = { studentPickerExpanded = false }
                ) {
                    uiState.data.students.forEach { s ->
                        DropdownMenuItem(
                            text = { Text("${s.name} (${s.mobile})", style = TabularStyle) },
                            onClick = {
                                studentPickerExpanded = false
                                onOpenSendStudentModal(s)
                            }
                        )
                    }
                }
            }
        }

        // All / Unread filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Slate100)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (filterTab == 0) AdminBlue else Color.Transparent)
                    .clickable { filterTab = 0 },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "All Messages (${uiState.data.messages.size})",
                    color = if (filterTab == 0) Color.White else Slate700,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    style = TabularStyle
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (filterTab == 1) StudentOrange else Color.Transparent)
                    .clickable { filterTab = 1 },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Unread (${uiState.unreadMessageCount})",
                    color = if (filterTab == 1) Color.White else Slate700,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    style = TabularStyle
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.Forum,
                title = "No messages",
                subtitle = if (filterTab == 1) "All messages are read!" else "Student messages and sent links will appear here."
            )
        } else {
            filtered.forEach { msg ->
                GcssCard(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(msg.studentName, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Slate900)
                                Spacer(Modifier.width(6.dp))
                                if (!msg.isRead && !msg.isFromAdmin) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = RedSoft) {
                                        Text(
                                            "NEW",
                                            color = RedAlert,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                } else if (msg.isFromAdmin) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = AdminBlueSoft) {
                                        Text(
                                            "SENT",
                                            color = AdminBlue,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                "${msg.mobile} · ${FormatUtils.formatTimestamp(msg.createdAt)}",
                                fontSize = 11.sp,
                                color = Slate500,
                                style = TabularStyle
                            )
                        }
                        Row {
                            IconButton(onClick = { safeDialIntent(context, msg.mobile) { onToast("Dialer unavailable") } }) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call", tint = EmeraldDark, modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { onDeleteMessage(msg.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = RedAlert, modifier = Modifier.size(19.dp))
                            }
                        }
                    }

                    if (msg.subject.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(msg.subject, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = AdminBlue)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(msg.body, fontSize = 13.sp, color = Slate700)

                    if (!msg.adminReply.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Admin Reply", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text(msg.adminReply, fontSize = 12.5.sp, color = Slate900)
                            }
                        }
                    }

                    if (replyingId == msg.id) {
                        Spacer(Modifier.height(8.dp))
                        GcssInputField(
                            fieldId = "reply_${msg.id}",
                            value = replyDraft,
                            label = "Reply",
                            placeholder = "Type reply...",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { replyDraft = it },
                            multiline = true
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { replyingId = null },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Text("Cancel", color = Slate700, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    onReplyMessage(msg.id, replyDraft)
                                    replyingId = null
                                    replyDraft = ""
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                            ) {
                                Text("Save Reply", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (!msg.isFromAdmin) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = DividerLight)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    replyingId = msg.id
                                    replyDraft = msg.adminReply ?: ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AdminBlue),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, tint = AdminBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (msg.adminReply.isNullOrBlank()) "Reply" else "Edit Reply",
                                    color = AdminBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!msg.isRead) {
                                OutlinedButton(
                                    onClick = { onMarkRead(msg.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, EmeraldDark),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mark Read", color = EmeraldDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
private fun StudentMessagesContent(
    uiState: AppUiState,
    onSendStudentMessage: (String, String, String, String) -> Boolean,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    var name by remember(uiState.activeStudent) { mutableStateOf(uiState.activeStudent?.name ?: "") }
    var mobile by remember(uiState.activeStudent) { mutableStateOf(uiState.activeStudent?.mobile ?: "") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    val myMessages = remember(uiState.data.messages, uiState.activeStudentMobile, mobile) {
        val activeMob = FormatUtils.normalizeDigits(uiState.activeStudentMobile ?: mobile)
        if (activeMob.length < 10) emptyList()
        else uiState.data.messages.filter { FormatUtils.normalizeDigits(it.mobile) == activeMob }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GcssCard(padding = 14.dp) {
            Text("Send Message to Admin", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GcssInputField(
                    fieldId = "stu_msg_name",
                    value = name,
                    label = "Your Name",
                    placeholder = "Full name",
                    keypadState = uiState.keypad,
                    onOpenKeypad = onOpenKeypad,
                    onSyncValue = onSyncKeypadValue,
                    onValueChange = { name = it },
                    modifier = Modifier.weight(1f)
                )
                GcssInputField(
                    fieldId = "stu_msg_mobile",
                    value = mobile,
                    label = "Mobile",
                    placeholder = "10 digits",
                    keypadState = uiState.keypad,
                    onOpenKeypad = onOpenKeypad,
                    onSyncValue = onSyncKeypadValue,
                    onValueChange = { mobile = FormatUtils.normalizeDigits(it).take(10) },
                    layout = KeypadLayout.NUM,
                    maxLength = 10,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            GcssInputField(
                fieldId = "stu_msg_subject",
                value = subject,
                label = "Subject (Optional)",
                placeholder = "e.g., Batch change request",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { subject = it }
            )
            Spacer(Modifier.height(8.dp))
            GcssInputField(
                fieldId = "stu_msg_body",
                value = body,
                label = "Message",
                placeholder = "Write your message...",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { body = it },
                multiline = true
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    if (onSendStudentMessage(name, mobile, subject, body)) {
                        subject = ""
                        body = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("student_send_message_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Send to Admin", fontWeight = FontWeight.Bold)
            }
        }

        Text("Your Messages & Replies (${myMessages.size})", style = MaterialTheme.typography.titleMedium)
        if (myMessages.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.Forum,
                title = "No messages yet",
                subtitle = "Messages sent from your registered mobile will show here with Admin replies."
            )
        } else {
            myMessages.forEach { msg ->
                GcssCard(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (msg.isFromAdmin) "From Admin" else "You Sent",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (msg.isFromAdmin) AdminBlue else StudentOrange
                        )
                        Text(
                            FormatUtils.formatTimestamp(msg.createdAt),
                            fontSize = 10.5.sp,
                            color = Slate500,
                            style = TabularStyle
                        )
                    }
                    if (msg.subject.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(msg.subject, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(msg.body, fontSize = 13.sp, color = Slate700)
                    if (!msg.adminReply.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Admin Reply", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(msg.adminReply, fontSize = 12.5.sp, color = Slate900)
                            }
                        }
                    }
                }
            }
        }
    }
}
