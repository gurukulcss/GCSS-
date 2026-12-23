package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.RoleMode
import com.example.data.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.components.safeDialIntent
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBlueSoft
import com.example.ui.theme.Cyan
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import java.io.File

@Composable
fun ContactScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onUpdateStudentName: (String, String) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onQuickMessage: (Student) -> Unit,
    onToast: (String) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val context = LocalContext.current
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var search by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editName by remember { mutableStateOf("") }

    val filtered = remember(uiState.data.students, uiState.data.courses, uiState.data.batches, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) uiState.data.students
        else uiState.data.students.filter { s ->
            val courseName = uiState.courseById(s.courseId)?.name?.lowercase().orEmpty()
            val batchName = uiState.batchById(s.batchId)?.name?.lowercase().orEmpty()
            s.name.lowercase().contains(q) ||
                s.mobile.contains(q) ||
                courseName.contains(q) ||
                batchName.contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Student Directory",
            subtitle = "${filtered.size} contacts",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GcssInputField(
                fieldId = "contact_search",
                value = search,
                label = "",
                placeholder = "Search name, mobile, course, or batch...",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate500, modifier = Modifier.size(18.dp)) }
            )

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Contacts,
                    title = "No contacts found",
                    subtitle = "Admitted students will appear in this directory."
                )
            } else {
                filtered.forEach { student ->
                    val courseName = uiState.courseById(student.courseId)?.name ?: "Course"
                    val batchName = uiState.batchById(student.batchId)?.name ?: "Batch"
                    val isEditing = editingId == student.id

                    GcssCard(padding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val exists = !student.photoPath.isNullOrBlank() && File(student.photoPath).exists()
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(AdminBlueSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                if (exists && student.photoPath != null) {
                                    AsyncImage(
                                        model = File(student.photoPath),
                                        contentDescription = student.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        student.name.firstOrNull()?.uppercase() ?: "S",
                                        color = AdminBlue,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                if (isEditing) {
                                    GcssInputField(
                                        fieldId = "contact_edit_${student.id}",
                                        value = editName,
                                        label = "",
                                        placeholder = "Student name",
                                        keypadState = uiState.keypad,
                                        onOpenKeypad = onOpenKeypad,
                                        onSyncValue = onSyncKeypadValue,
                                        onValueChange = { editName = it }
                                    )
                                } else {
                                    Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(student.mobile, fontSize = 12.sp, color = Slate700, fontWeight = FontWeight.SemiBold, style = TabularStyle)
                                    Text("$courseName · $batchName", fontSize = 11.sp, color = AdminBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            if (isEditing) {
                                IconButton(onClick = {
                                    onUpdateStudentName(student.id, editName)
                                    editingId = null
                                }) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Save", tint = EmeraldDark)
                                }
                                IconButton(onClick = { editingId = null }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = Slate400)
                                }
                            } else {
                                Row {
                                    IconButton(
                                        onClick = { safeDialIntent(context, student.mobile) { onToast("Dialer unavailable") } }
                                    ) {
                                        Icon(Icons.Rounded.Call, contentDescription = "Call student", tint = EmeraldDark, modifier = Modifier.size(19.dp))
                                    }
                                    if (isAdmin) {
                                        IconButton(
                                            onClick = { onQuickMessage(student) },
                                            modifier = Modifier.testTag("contact_msg_${student.id}")
                                        ) {
                                            Icon(Icons.Rounded.Forum, contentDescription = "Quick message", tint = Cyan, modifier = Modifier.size(19.dp))
                                        }
                                        IconButton(onClick = {
                                            editingId = student.id
                                            editName = student.name
                                        }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit student", tint = Slate700, modifier = Modifier.size(19.dp))
                                        }
                                        IconButton(onClick = { onDeleteStudent(student.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete student", tint = RedAlert, modifier = Modifier.size(19.dp))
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
