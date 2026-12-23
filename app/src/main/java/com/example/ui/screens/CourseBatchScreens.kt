package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.RoleMode
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Indigo
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.Sky
import com.example.ui.theme.SkySoft
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout

@Composable
fun CourseScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onAddCourse: (String, String) -> Boolean,
    onDeleteCourse: (String) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var courseName by remember { mutableStateOf("") }
    var courseFee by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Courses",
            subtitle = if (isAdmin) "Manage institute courses & fees" else "Available courses (View Only)",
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
                    Text("Add New Course", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GcssInputField(
                            fieldId = "course_name",
                            value = courseName,
                            label = "Course Name",
                            placeholder = "e.g., DTP",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { courseName = it },
                            modifier = Modifier.weight(1.3f)
                        )
                        GcssInputField(
                            fieldId = "course_fee",
                            value = courseFee,
                            label = "Monthly Fee (₹)",
                            placeholder = "700",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { courseFee = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            layout = KeypadLayout.NUM,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (onAddCourse(courseName, courseFee)) {
                                courseName = ""
                                courseFee = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_course_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Course", fontWeight = FontWeight.Bold)
                    }
                }
            }

            uiState.data.courses.forEach { course ->
                GcssCard(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IndigoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Indigo, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(course.name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Slate900)
                            Text("Monthly Tuition Fee", fontSize = 11.5.sp, color = Slate500)
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = EmeraldSoft) {
                            Text(
                                "${FormatUtils.formatCurrency(course.fee)}/mo",
                                color = EmeraldDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                style = TabularStyle,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        if (isAdmin && uiState.data.courses.size > 1) {
                            IconButton(onClick = { onDeleteCourse(course.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete course", tint = RedAlert, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BatchScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onAddBatch: (String, String) -> Unit,
    onDeleteBatch: (String) -> Unit,
    onResetBatches: () -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    var batchName by remember { mutableStateOf("") }
    var batchTime by remember { mutableStateOf("14:00") }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Batches",
            subtitle = if (isAdmin) "Class timings (12-hour format)" else "Class schedule (View Only)",
            onBack = onBack,
            trailing = if (isAdmin) {
                {
                    OutlinedButton(
                        onClick = onResetBatches,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Slate700, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", color = Slate700, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    Text("Add New Batch", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GcssInputField(
                            fieldId = "batch_name_input",
                            value = batchName,
                            label = "Batch Name",
                            placeholder = "e.g., Batch 4",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { batchName = it },
                            modifier = Modifier.weight(1.3f)
                        )
                        GcssInputField(
                            fieldId = "batch_time_input",
                            value = batchTime,
                            label = "Start Time (24h)",
                            placeholder = "14:00",
                            keypadState = uiState.keypad,
                            onOpenKeypad = onOpenKeypad,
                            onSyncValue = onSyncKeypadValue,
                            onValueChange = { batchTime = it },
                            layout = KeypadLayout.SYM,
                            maxLength = 5,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onAddBatch(batchName, batchTime)
                            batchName = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_batch_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Batch", fontWeight = FontWeight.Bold)
                    }
                }
            }

            uiState.data.batches.forEach { batch ->
                val studentCount = uiState.data.students.count { it.batchId == batch.id }
                GcssCard(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SkySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Sky, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(batch.name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Slate900)
                            Text(
                                "${FormatUtils.formatTime12(batch.startTime24)} · $studentCount students",
                                fontSize = 12.sp,
                                color = Slate500,
                                style = TabularStyle
                            )
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = SkySoft) {
                            Text(
                                FormatUtils.formatTime12(batch.startTime24),
                                color = Sky,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                style = TabularStyle,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        if (isAdmin && uiState.data.batches.size > 1) {
                            IconButton(onClick = { onDeleteBatch(batch.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete batch", tint = RedAlert, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
