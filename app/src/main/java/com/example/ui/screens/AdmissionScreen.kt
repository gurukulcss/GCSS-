package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Batch
import com.example.data.FormatUtils
import com.example.data.MONTH_NAMES
import com.example.data.Student
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBlueSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.RedAlert
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import java.io.File

@Composable
fun AdmissionScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSavePhoto: (android.net.Uri, (String) -> Unit) -> Unit,
    onAddBatch: (String, String) -> Batch?,
    onAdmitStudent: (
        name: String,
        fatherName: String,
        mobile: String,
        dateIso: String,
        batchId: String,
        courseId: String,
        startMonthIndex: Int,
        startYear: Int,
        photoPath: String?
    ) -> Student?,
    onUpdateStudentName: (String, String) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onDeleteAllStudents: () -> Unit,
    onOpenSendModal: (Student) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=New Admission, 1=Manage Students

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Admission",
            subtitle = "Enroll & manage students",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Tabs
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
                        .background(if (activeTab == 0) AdminBlue else Color.Transparent)
                        .clickable { activeTab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "New Admission",
                        color = if (activeTab == 0) Color.White else Slate700,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activeTab == 1) AdminBlue else Color.Transparent)
                        .clickable { activeTab = 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Manage Students (${uiState.data.students.size})",
                        color = if (activeTab == 1) Color.White else Slate700,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        style = TabularStyle
                    )
                }
            }

            if (activeTab == 0) {
                NewAdmissionForm(
                    uiState = uiState,
                    onSavePhoto = onSavePhoto,
                    onAddBatch = onAddBatch,
                    onAdmitStudent = onAdmitStudent,
                    onOpenKeypad = onOpenKeypad,
                    onSyncKeypadValue = onSyncKeypadValue
                )
            } else {
                ManageStudentsList(
                    uiState = uiState,
                    onUpdateStudentName = onUpdateStudentName,
                    onDeleteStudent = onDeleteStudent,
                    onDeleteAllStudents = onDeleteAllStudents,
                    onOpenSendModal = onOpenSendModal,
                    onOpenKeypad = onOpenKeypad,
                    onSyncKeypadValue = onSyncKeypadValue
                )
            }
        }
    }
}

@Composable
private fun NewAdmissionForm(
    uiState: AppUiState,
    onSavePhoto: (android.net.Uri, (String) -> Unit) -> Unit,
    onAddBatch: (String, String) -> Batch?,
    onAdmitStudent: (
        String, String, String, String, String, String, Int, Int, String?
    ) -> Student?,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val (nowMonth, nowYear) = remember { FormatUtils.currentMonthYear() }
    var name by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(FormatUtils.todayIso()) }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var selectedBatchId by remember(uiState.data.batches) {
        mutableStateOf(uiState.data.batches.firstOrNull()?.id ?: "")
    }
    var selectedCourseId by remember(uiState.data.courses) {
        mutableStateOf(uiState.data.courses.firstOrNull()?.id ?: "")
    }
    var startMonthIndex by remember { mutableIntStateOf(nowMonth) }
    var startYear by remember { mutableIntStateOf(nowYear) }

    var showInlineAddBatch by remember { mutableStateOf(false) }
    var newBatchName by remember { mutableStateOf("") }
    var newBatchTime by remember { mutableStateOf("14:00") }

    var courseMenuExpanded by remember { mutableStateOf(false) }
    var monthMenuExpanded by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSavePhoto(uri) { saved -> photoPath = saved }
        }
    }

    GcssCard(padding = 16.dp) {
        // Photo Upload Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate100)
                    .border(1.5.dp, CardBorder, RoundedCornerShape(16.dp))
                    .clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                val exists = !photoPath.isNullOrBlank() && File(photoPath!!).exists()
                if (exists && photoPath != null) {
                    AsyncImage(
                        model = File(photoPath!!),
                        contentDescription = "Student photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Upload photo", tint = Slate500, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Student Photo", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Slate900)
                Text("Optional · Auto-compressed JPEG", fontSize = 11.5.sp, color = Slate500)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AdminBlue),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Choose Photo", color = AdminBlue, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    if (photoPath != null) {
                        IconButton(onClick = { photoPath = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = RedAlert)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        GcssInputField(
            fieldId = "adm_name",
            value = name,
            label = "Student Name *",
            placeholder = "Full name",
            keypadState = uiState.keypad,
            onOpenKeypad = onOpenKeypad,
            onSyncValue = onSyncKeypadValue,
            onValueChange = { name = it }
        )
        Spacer(Modifier.height(10.dp))
        GcssInputField(
            fieldId = "adm_mobile",
            value = mobile,
            label = "Mobile Number *",
            placeholder = "10-digit mobile number",
            keypadState = uiState.keypad,
            onOpenKeypad = onOpenKeypad,
            onSyncValue = onSyncKeypadValue,
            onValueChange = { mobile = FormatUtils.normalizeDigits(it).take(10) },
            layout = KeypadLayout.NUM,
            maxLength = 10
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GcssInputField(
                fieldId = "adm_father",
                value = fatherName,
                label = "Father's Name",
                placeholder = "Father's name",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { fatherName = it },
                modifier = Modifier.weight(1f)
            )
            GcssInputField(
                fieldId = "adm_date",
                value = dateIso,
                label = "Admission Date",
                placeholder = "YYYY-MM-DD",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { dateIso = it },
                layout = KeypadLayout.SYM,
                maxLength = 10,
                modifier = Modifier.weight(1f)
            )
        }

        // Blue square Batch selector grid with inline + Add Batch (NO batch delete here!)
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select Batch *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
            Text(
                text = if (showInlineAddBatch) "Cancel" else "+ Add Batch",
                color = AdminBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { showInlineAddBatch = !showInlineAddBatch }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.data.batches.chunked(3).forEach { rowBatches ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowBatches.forEach { batch ->
                        val selected = selectedBatchId == batch.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) AdminBlue else AdminBlueSoft.copy(alpha = 0.55f),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) AdminBlue else AdminBlue.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedBatchId = batch.id }
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = batch.name,
                                    color = if (selected) Color.White else AdminBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = FormatUtils.formatTime12(batch.startTime24),
                                    color = if (selected) Color(0xFFDBEAFE) else Slate700,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    style = TabularStyle,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    repeat(3 - rowBatches.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (showInlineAddBatch) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Slate100,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GcssInputField(
                            fieldId = "adm_new_batch_name",
                            value = newBatchName,
                            label = "Batch Name",
                            placeholder = "e.g., Batch 4",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { newBatchName = it },
                            modifier = Modifier.weight(1.2f)
                        )
                        GcssInputField(
                            fieldId = "adm_new_batch_time",
                            value = newBatchTime,
                            label = "Time (24h)",
                            placeholder = "14:00",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { newBatchTime = it },
                            layout = KeypadLayout.SYM,
                            maxLength = 5,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val created = onAddBatch(newBatchName, newBatchTime)
                            if (created != null) {
                                selectedBatchId = created.id
                                newBatchName = ""
                                showInlineAddBatch = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add & Select Batch", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Course Dropdown
        Spacer(Modifier.height(14.dp))
        val selectedCourse = uiState.data.courses.find { it.id == selectedCourseId } ?: uiState.data.courses.firstOrNull()
        Text("Course *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700, modifier = Modifier.padding(bottom = 5.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { courseMenuExpanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedCourse?.let { "${it.name} — ${FormatUtils.formatCurrency(it.fee)}/month" } ?: "Select Course",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate900,
                        style = TabularStyle
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Slate500)
                }
            }
            DropdownMenu(
                expanded = courseMenuExpanded,
                onDismissRequest = { courseMenuExpanded = false }
            ) {
                uiState.data.courses.forEach { c ->
                    DropdownMenuItem(
                        text = { Text("${c.name} — ${FormatUtils.formatCurrency(c.fee)}/month", style = TabularStyle) },
                        onClick = {
                            selectedCourseId = c.id
                            courseMenuExpanded = false
                        }
                    )
                }
            }
        }

        // Fees Start Month Dropdown
        Spacer(Modifier.height(12.dp))
        Text("Fees Start Month *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700, modifier = Modifier.padding(bottom = 5.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { monthMenuExpanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${MONTH_NAMES[startMonthIndex]} $startYear",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate900,
                        style = TabularStyle
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Slate500)
                }
            }
            DropdownMenu(
                expanded = monthMenuExpanded,
                onDismissRequest = { monthMenuExpanded = false }
            ) {
                MONTH_NAMES.forEachIndexed { idx, mName ->
                    DropdownMenuItem(
                        text = { Text("$mName $startYear", style = TabularStyle) },
                        onClick = {
                            startMonthIndex = idx
                            monthMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val created = onAdmitStudent(
                    name,
                    fatherName,
                    mobile,
                    dateIso,
                    selectedBatchId,
                    selectedCourse?.id ?: "",
                    startMonthIndex,
                    startYear,
                    photoPath
                )
                if (created != null) {
                    name = ""
                    fatherName = ""
                    mobile = ""
                    photoPath = null
                    dateIso = FormatUtils.todayIso()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("admit_student_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
        ) {
            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text("Admit Student", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun ManageStudentsList(
    uiState: AppUiState,
    onUpdateStudentName: (String, String) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onDeleteAllStudents: () -> Unit,
    onOpenSendModal: (Student) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editNameValue by remember { mutableStateOf("") }

    val filtered = remember(uiState.data.students, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) uiState.data.students
        else uiState.data.students.filter {
            it.name.lowercase().contains(q) ||
                it.mobile.contains(q) ||
                it.id.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GcssInputField(
                fieldId = "adm_manage_search",
                value = search,
                label = "",
                placeholder = "Search name, mobile, ID...",
                keypadState = uiState.keypad,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate500, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f)
            )
            if (uiState.data.students.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RedSoft,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onDeleteAllStudents() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Delete All", tint = RedAlert, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("All", color = RedAlert, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.PersonAdd,
                title = "No students yet",
                subtitle = "Switch to New Admission to enroll your first student."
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
                        val photoExists = !student.photoPath.isNullOrBlank() && File(student.photoPath).exists()
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AdminBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (photoExists && student.photoPath != null) {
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
                                    fieldId = "edit_student_${student.id}",
                                    value = editNameValue,
                                    label = "",
                                    placeholder = "Student name",
                                    keypadState = uiState.keypad,
                                    onOpenKeypad = onOpenKeypad,
                                    onSyncValue = onSyncKeypadValue,
                                    onValueChange = { editNameValue = it }
                                )
                            } else {
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${student.id} · ${student.mobile}",
                                    fontSize = 11.5.sp,
                                    color = Slate500,
                                    style = TabularStyle
                                )
                                Text(
                                    "$courseName · $batchName · ${FormatUtils.formatCurrency(student.feeAmount)}/mo",
                                    fontSize = 11.sp,
                                    color = AdminBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    style = TabularStyle
                                )
                            }
                        }
                        if (isEditing) {
                            IconButton(onClick = {
                                onUpdateStudentName(student.id, editNameValue)
                                editingId = null
                            }) {
                                Icon(Icons.Rounded.Check, contentDescription = "Save name", tint = EmeraldDark)
                            }
                            IconButton(onClick = { editingId = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = Slate400)
                            }
                        } else {
                            IconButton(onClick = {
                                editingId = student.id
                                editNameValue = student.name
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit student", tint = Slate700, modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = { onOpenSendModal(student) }) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share student app", tint = AdminBlue, modifier = Modifier.size(19.dp))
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
