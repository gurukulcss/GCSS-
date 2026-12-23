package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ALL_SHORTCUTS
import com.example.data.AppPage
import com.example.data.FormatUtils
import com.example.data.RoleMode
import com.example.data.Student
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBlueDark
import com.example.ui.theme.AdminBlueSoft
import com.example.ui.theme.Amber
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.Cyan
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Indigo
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.Purple
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Rose
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.Sky
import com.example.ui.theme.SkySoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StudentOrange
import com.example.ui.theme.StudentOrangeDark
import com.example.ui.theme.StudentOrangeSoft
import com.example.ui.theme.TabularStyle
import com.example.ui.theme.Violet
import com.example.ui.theme.VioletSoft
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import java.io.File

private data class HomeTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val bgTint: Color,
    val page: AppPage,
    val badgeCount: Int? = null,
    val highlightBadge: Boolean = false
)

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onNavigate: (AppPage) -> Unit,
    onStudentLogin: (String) -> Unit,
    onStudentLogout: () -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.roleMode == RoleMode.ADMIN) {
            AdminSummaryCard(
                studentCount = uiState.data.students.size,
                collectedFees = uiState.totalCollectedFees,
                batchCount = uiState.data.batches.size
            )
        } else {
            val activeStudent = uiState.activeStudent
            if (activeStudent == null) {
                StudentLoginCard(
                    keypadState = uiState.keypad,
                    onOpenKeypad = onOpenKeypad,
                    onSyncKeypadValue = onSyncKeypadValue,
                    onLogin = onStudentLogin
                )
            } else {
                StudentIdCard(
                    student = activeStudent,
                    courseName = uiState.courseById(activeStudent.courseId)?.name ?: "Course",
                    batchLabel = uiState.batchById(activeStudent.batchId)?.let {
                        "${it.name} (${FormatUtils.formatTime12(it.startTime24)})"
                    } ?: "Not Assigned",
                    onLogout = onStudentLogout
                )
            }
        }

        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.roleMode == RoleMode.ADMIN) "Quick Modules" else "Student Services",
                style = MaterialTheme.typography.titleMedium,
                color = Slate900
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (uiState.roleMode == RoleMode.ADMIN) AdminBlueSoft else StudentOrangeSoft
            ) {
                Text(
                    text = if (uiState.roleMode == RoleMode.ADMIN) "All Controls" else "View Only Access",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.roleMode == RoleMode.ADMIN) AdminBlueDark else StudentOrangeDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        val tiles = remember(uiState.roleMode, uiState.data, uiState.unreadMessageCount) {
            if (uiState.roleMode == RoleMode.ADMIN) {
                listOf(
                    HomeTile("Admission", "Admit Student", Icons.Rounded.PersonAdd, AdminBlue, AdminBlueSoft, AppPage.ADMISSION, uiState.data.students.size),
                    HomeTile("Fees", "Fee Ledger", Icons.Rounded.AccountBalanceWallet, EmeraldDark, EmeraldSoft, AppPage.FEES, uiState.data.feePayments.size),
                    HomeTile("Course", "Manage Courses", Icons.Rounded.MenuBook, Indigo, IndigoSoft, AppPage.COURSE, uiState.data.courses.size),
                    HomeTile("Result", "PDF Certificates", Icons.Rounded.Description, StudentOrangeDark, StudentOrangeSoft, AppPage.RESULT, uiState.data.certificates.size),
                    HomeTile("Notice", "Alerts & Inbox", Icons.Rounded.Campaign, RedAlert, RedSoft, AppPage.NOTICE, uiState.data.notices.size),
                    HomeTile("Batch", "Class Timings", Icons.Rounded.Schedule, Sky, SkySoft, AppPage.BATCH, uiState.data.batches.size),
                    HomeTile("Gallery", "Media Files", Icons.Rounded.Collections, Purple, PurpleSoft, AppPage.GALLERY, uiState.data.gallery.size),
                    HomeTile("Contact", "Student Directory", Icons.Rounded.Contacts, AdminBlueDark, AdminBlueSoft, AppPage.CONTACT, uiState.data.students.size),
                    HomeTile("Online Practice", "Live Classes", Icons.Rounded.LiveTv, Rose, RoseSoft, AppPage.ONLINE_PRACTICE, uiState.data.liveClasses.size),
                    HomeTile("Quiz", "Test Builder", Icons.Rounded.Quiz, StudentOrange, StudentOrangeSoft, AppPage.QUIZ, uiState.data.quizzes.size),
                    HomeTile(
                        "Messages",
                        "Student Inbox",
                        Icons.Rounded.Forum,
                        Cyan,
                        CyanSoft,
                        AppPage.MESSAGES,
                        badgeCount = if (uiState.unreadMessageCount > 0) uiState.unreadMessageCount else null,
                        highlightBadge = uiState.unreadMessageCount > 0
                    ),
                    HomeTile("Shortcuts", "Computer Keys", Icons.Rounded.Keyboard, Violet, VioletSoft, AppPage.SHORTCUTS, ALL_SHORTCUTS.size)
                )
            } else {
                listOf(
                    HomeTile("Teacher", "Profile & Call", Icons.Rounded.Person, AdminBlueDark, AdminBlueSoft, AppPage.TEACHER),
                    HomeTile("Our Institute", "Our Center", Icons.Rounded.Apartment, Amber, AmberSoft, AppPage.OUR_INSTITUTE),
                    HomeTile("Fees", "View Status", Icons.Rounded.AccountBalanceWallet, EmeraldDark, EmeraldSoft, AppPage.FEES),
                    HomeTile("Course", "View Courses", Icons.Rounded.MenuBook, Indigo, IndigoSoft, AppPage.COURSE),
                    HomeTile("Notice", "Alerts & Chat", Icons.Rounded.Campaign, RedAlert, RedSoft, AppPage.NOTICE),
                    HomeTile("Batch", "Class Timings", Icons.Rounded.Schedule, Sky, SkySoft, AppPage.BATCH),
                    HomeTile("Gallery", "Photos & PDF", Icons.Rounded.Collections, Purple, PurpleSoft, AppPage.GALLERY),
                    HomeTile("Online Practice", "Live Classes", Icons.Rounded.LiveTv, Rose, RoseSoft, AppPage.ONLINE_PRACTICE),
                    HomeTile("Result", "Check PDF", Icons.Rounded.Description, StudentOrangeDark, StudentOrangeSoft, AppPage.RESULT),
                    HomeTile("Quiz", "Solve Tests", Icons.Rounded.Quiz, StudentOrange, StudentOrangeSoft, AppPage.QUIZ),
                    HomeTile("Messages", "Message Admin", Icons.Rounded.Forum, Cyan, CyanSoft, AppPage.MESSAGES),
                    HomeTile("Shortcuts", "Computer Keys", Icons.Rounded.Keyboard, Violet, VioletSoft, AppPage.SHORTCUTS)
                )
            }
        }

        // 3x4 Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(3).forEach { rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowTiles.forEach { tile ->
                        IconTileCard(
                            tile = tile,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(tile.page) }
                        )
                    }
                    repeat(3 - rowTiles.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSummaryCard(
    studentCount: Int,
    collectedFees: Double,
    batchCount: Int
) {
    GcssCard(padding = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryMetric(
                label = "Students",
                value = studentCount.toString(),
                valueColor = AdminBlue,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(modifier = Modifier.height(34.dp), color = DividerLight)
            SummaryMetric(
                label = "Collected",
                value = FormatUtils.formatCurrency(collectedFees),
                valueColor = EmeraldDark,
                modifier = Modifier.weight(1.2f)
            )
            VerticalDivider(modifier = Modifier.height(34.dp), color = DividerLight)
            SummaryMetric(
                label = "Batches",
                value = batchCount.toString(),
                valueColor = Sky,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            style = TabularStyle,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Slate500
        )
    }
}

@Composable
private fun StudentLoginCard(
    keypadState: com.example.viewmodel.KeypadState,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit,
    onLogin: (String) -> Unit
) {
    var mobile by remember { mutableStateOf("") }
    GcssCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudentOrangeSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = StudentOrange, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Student Portal Login", style = MaterialTheme.typography.titleMedium)
                Text("Enter registered mobile number to view your ID card", fontSize = 11.5.sp, color = Slate500)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GcssInputField(
                fieldId = "student_login_mobile",
                value = mobile,
                label = "",
                placeholder = "10-digit Mobile Number",
                keypadState = keypadState,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { mobile = FormatUtils.normalizeDigits(it).take(10) },
                layout = KeypadLayout.NUM,
                maxLength = 10,
                onDone = { onLogin(mobile) },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { onLogin(mobile) },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("student_login_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudentOrange)
            ) {
                Text("Login", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StudentIdCard(
    student: Student,
    courseName: String,
    batchLabel: String,
    onLogout: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gradient Top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(NavyDeep, NavyMid)))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val photoExists = !student.photoPath.isNullOrBlank() && File(student.photoPath).exists()
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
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
                                text = student.name.firstOrNull()?.uppercase() ?: "S",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = student.name,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${student.id}",
                            color = Color(0xFFBFDBFE),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = TabularStyle
                        )
                        Text(
                            text = "$courseName · ${student.mobile}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.5.sp,
                            style = TabularStyle
                        )
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("student_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                }
            }

            // Batch Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudentOrangeSoft)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = StudentOrangeDark, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Your Batch: $batchLabel",
                    color = StudentOrangeDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    style = TabularStyle
                )
            }

            // 2x2 Info Grid
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    IdFieldCell(
                        label = "Father's Name",
                        value = student.fatherName.ifBlank { "—" },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    IdFieldCell(
                        label = "Admission Date",
                        value = FormatUtils.formatDateDisplay(student.date),
                        isTabular = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DividerLight)
                Row(modifier = Modifier.fillMaxWidth()) {
                    IdFieldCell(
                        label = "Monthly Fee",
                        value = FormatUtils.formatCurrency(student.feeAmount),
                        valueColor = AdminBlue,
                        isTabular = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    IdFieldCell(
                        label = "Next Due",
                        value = FormatUtils.formatMonthYear(student.nextDueMonthIndex, student.nextDueYear),
                        valueColor = EmeraldDark,
                        isTabular = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun IdFieldCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Slate900,
    isTabular: Boolean = false
) {
    Column(modifier = modifier) {
        Text(text = label, fontSize = 10.5.sp, color = Slate500, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            style = if (isTabular) TabularStyle else androidx.compose.ui.text.TextStyle.Default,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun IconTileCard(
    tile: HomeTile,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, CardBorder.copy(alpha = 0.9f)),
        modifier = modifier
            .heightIn(min = 104.dp)
            .shadow(1.dp, RoundedCornerShape(16.dp), ambientColor = Slate900.copy(alpha = 0.05f))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("tile_${tile.page.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            if (tile.badgeCount != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (tile.highlightBadge) RedAlert else Slate100,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = tile.badgeCount.toString(),
                        color = if (tile.highlightBadge) Color.White else Slate700,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = TabularStyle,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(tile.bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.title,
                        tint = tile.iconTint,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    text = tile.title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate500,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
