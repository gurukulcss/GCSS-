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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeePayment
import com.example.data.FormatUtils
import com.example.data.RoleMode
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
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.RedAlert
import com.example.ui.theme.RedSoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StudentOrangeSoft
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout

@Composable
fun FeesScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onPayNow: (Student) -> Unit,
    onMarkUnpaid: (FeePayment) -> Unit,
    onOpenFeeHistory: (Student) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = if (uiState.roleMode == RoleMode.ADMIN) "Fee Ledger" else "Fee Status",
            subtitle = if (uiState.roleMode == RoleMode.ADMIN) "Collected: ${FormatUtils.formatCurrency(uiState.totalCollectedFees, decimals = true)}" else "View only fee summary",
            onBack = onBack
        )

        if (uiState.roleMode == RoleMode.ADMIN) {
            AdminFeesContent(
                uiState = uiState,
                onPayNow = onPayNow,
                onMarkUnpaid = onMarkUnpaid,
                onOpenFeeHistory = onOpenFeeHistory,
                onOpenKeypad = onOpenKeypad,
                onSyncKeypadValue = onSyncKeypadValue
            )
        } else {
            StudentFeesContent(uiState = uiState)
        }
    }
}

@Composable
private fun AdminFeesContent(
    uiState: AppUiState,
    onPayNow: (Student) -> Unit,
    onMarkUnpaid: (FeePayment) -> Unit,
    onOpenFeeHistory: (Student) -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Pending (emerald), 1=Paid (blue)
    var search by remember { mutableStateOf("") }

    val pendingStudents = remember(uiState.data.students, search) {
        val q = search.trim().lowercase()
        uiState.data.students.filter {
            q.isEmpty() || it.name.lowercase().contains(q) || it.mobile.contains(q)
        }
    }

    val paidList = remember(uiState.data.feePayments, search) {
        val q = search.trim().lowercase()
        uiState.data.feePayments.filter {
            q.isEmpty() || it.studentName.lowercase().contains(q) ||
                FormatUtils.formatMonthYear(it.monthIndex, it.year).lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Pending (emerald) / Paid (blue) Tabs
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
                    .background(if (tab == 0) EmeraldDark else Color.Transparent)
                    .clickable { tab = 0 }
                    .testTag("fees_pending_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Pending (${uiState.data.students.size})",
                    color = if (tab == 0) Color.White else Slate700,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    style = TabularStyle
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (tab == 1) AdminBlue else Color.Transparent)
                    .clickable { tab = 1 }
                    .testTag("fees_paid_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Paid (${uiState.data.feePayments.size})",
                    color = if (tab == 1) Color.White else Slate700,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    style = TabularStyle
                )
            }
        }

        GcssInputField(
            fieldId = "fees_search",
            value = search,
            label = "",
            placeholder = "Search student or month...",
            keypadState = uiState.keypad,
            onOpenKeypad = onOpenKeypad,
            onSyncValue = onSyncKeypadValue,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate500, modifier = Modifier.size(18.dp)) }
        )

        if (tab == 0) {
            if (pendingStudents.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No pending fee rows",
                    subtitle = "Admit students to start tracking monthly fees."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pendingStudents.forEach { student ->
                        // Exact row format: Name | Month | ₹500.00 | [ PAY ] | >
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenFeeHistory(student) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = student.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Slate900,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.3f)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = FormatUtils.formatMonthYear(student.nextDueMonthIndex, student.nextDueYear, short = true),
                                    fontSize = 11.5.sp,
                                    color = Slate500,
                                    fontWeight = FontWeight.SemiBold,
                                    style = TabularStyle,
                                    maxLines = 1,
                                    modifier = Modifier.weight(0.95f)
                                )
                                Text(
                                    text = FormatUtils.formatCurrency(student.feeAmount, decimals = true),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Slate900,
                                    style = TabularStyle,
                                    maxLines = 1
                                )
                                Spacer(Modifier.width(8.dp))
                                // Instant PAY with NO confirmation popup
                                Button(
                                    onClick = { onPayNow(student) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("pay_fee_${student.id}")
                                ) {
                                    Text("PAY", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "View history",
                                    tint = Slate400,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (paidList.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.CheckCircle,
                    title = "No payments recorded",
                    subtitle = "Tap PAY on the Pending tab to record a fee instantly."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    paidList.forEach { p ->
                        GcssCard(padding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.studentName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Slate900)
                                    Text(
                                        "${FormatUtils.formatMonthYear(p.monthIndex, p.year)} · ${FormatUtils.formatShortDate(p.paidAt)}",
                                        fontSize = 11.5.sp,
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
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = RedSoft,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { onMarkUnpaid(p) }
                                        .testTag("mark_unpaid_${p.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text("Mark Unpaid", color = RedAlert, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
private fun StudentFeesContent(uiState: AppUiState) {
    val student = uiState.activeStudent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (student == null) {
            EmptyStateCard(
                icon = Icons.Rounded.AccountBalanceWallet,
                title = "Login Required",
                subtitle = "Go to Home and sign in with your registered mobile number to view your fee status."
            )
            return
        }

        val myPayments = remember(uiState.data.feePayments, student.id) {
            uiState.data.feePayments.filter { it.studentId == student.id }
        }
        val totalPaid = myPayments.sumOf { it.amount }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudentOrangeSoft,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Next Due Month", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate700)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        FormatUtils.formatMonthYear(student.nextDueMonthIndex, student.nextDueYear),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900,
                        style = TabularStyle
                    )
                    Text(
                        "${FormatUtils.formatCurrency(student.feeAmount)} due",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate700,
                        style = TabularStyle
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldSoft,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Paid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        FormatUtils.formatCurrency(totalPaid, decimals = true),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDark,
                        style = TabularStyle
                    )
                    Text(
                        "${myPayments.size} receipts",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldDark,
                        style = TabularStyle
                    )
                }
            }
        }

        Text("Paid History", style = MaterialTheme.typography.titleMedium)
        if (myPayments.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.AccountBalanceWallet,
                title = "No payments yet",
                subtitle = "Your fee receipts will appear here after payment."
            )
        } else {
            myPayments.forEach { p ->
                GcssCard(padding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                FormatUtils.formatMonthYear(p.monthIndex, p.year),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = Slate900,
                                style = TabularStyle
                            )
                            Text(
                                "Paid on ${FormatUtils.formatTimestamp(p.paidAt)}",
                                fontSize = 11.sp,
                                color = Slate500,
                                style = TabularStyle
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = AdminBlueSoft) {
                            Text(
                                FormatUtils.formatCurrency(p.amount, decimals = true),
                                color = AdminBlue,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                style = TabularStyle,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
