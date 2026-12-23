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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ALL_SHORTCUTS
import com.example.data.AppPage
import com.example.data.FormatUtils
import com.example.data.SHORTCUT_CATEGORIES
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.LogoBox
import com.example.ui.components.PageTopBar
import com.example.ui.components.safeDialIntent
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBlueSoft
import com.example.ui.theme.Amber
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerLight
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.Indigo
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyMid
import com.example.ui.theme.Purple
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.Sky
import com.example.ui.theme.SkySoft
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.TabularStyle
import com.example.ui.theme.Violet
import com.example.ui.theme.VioletSoft
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import com.example.viewmodel.KeypadState

@Composable
fun TeacherScreen(onBack: () -> Unit, onToast: (String) -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(title = "Teacher Profile", subtitle = "Director & Lead Instructor", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Gradient Hero with KK monogram
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(NavyDeep, NavyMid, NavyLight)))
                            .padding(vertical = 26.dp, horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(2.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "KK",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Keshav Kumar",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp
                            )
                            Spacer(Modifier.height(3.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "Director & Lead Instructor",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Details
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TeacherDetailRow(
                            icon = Icons.Rounded.School,
                            iconTint = AdminBlue,
                            bgTint = AdminBlueSoft,
                            label = "Qualification",
                            value = "Hardware and Networking Diploma, Electrician, ITI"
                        )
                        HorizontalDivider(color = DividerLight)
                        TeacherDetailRow(
                            icon = Icons.Rounded.Apartment,
                            iconTint = Amber,
                            bgTint = AmberSoft,
                            label = "Institute",
                            value = "Gurukul Computer Shiksha Sansthan"
                        )
                        HorizontalDivider(color = DividerLight)
                        TeacherDetailRow(
                            icon = Icons.Rounded.Call,
                            iconTint = EmeraldDark,
                            bgTint = EmeraldSoft,
                            label = "Contact Number",
                            value = "6307563477",
                            isTabular = true
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                safeDialIntent(context, "6307563477") {
                                    onToast("Dialer unavailable")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("teacher_call_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Call Now · 6307563477", fontWeight = FontWeight.Bold, style = TabularStyle)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherDetailRow(
    icon: ImageVector,
    iconTint: Color,
    bgTint: Color,
    label: String,
    value: String,
    isTabular: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(bgTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Slate500, fontWeight = FontWeight.SemiBold)
            Text(
                text = value,
                fontSize = 13.5.sp,
                color = Slate900,
                fontWeight = FontWeight.Bold,
                style = if (isTabular) TabularStyle else androidx.compose.ui.text.TextStyle.Default
            )
        }
    }
}

@Composable
fun OurInstituteScreen(
    uiState: AppUiState,
    onNavigate: (AppPage) -> Unit,
    onBack: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(title = "Our Institute", subtitle = "Gurukul Computer Shiksha Sansthan", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Gradient Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(NavyDeep, NavyMid, NavyLight)))
                    .padding(18.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    LogoBox(logoPath = uiState.data.logoPath, size = 62.dp, cornerRadius = 16.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Gurukul Computer",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "SHIKSHA SANSTHAN",
                        color = Color(0xFFDBEAFE),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HeroStat("Students", uiState.data.students.size.toString())
                        HeroStat("Courses", uiState.data.courses.size.toString())
                        HeroStat("Batches", uiState.data.batches.size.toString())
                    }
                }
            }

            // 4 Institute Highlights
            Text("Institute Highlights", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HighlightTile("Practical Computer Lab", "Hands-on daily lab training", Icons.Rounded.Computer, AdminBlue, AdminBlueSoft, Modifier.weight(1f))
                    HighlightTile("Experienced Faculty", "Dedicated guidance", Icons.Rounded.Verified, EmeraldDark, EmeraldSoft, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HighlightTile("Flexible Batch Timings", "Morning to evening slots", Icons.Rounded.Schedule, Sky, SkySoft, Modifier.weight(1f))
                    HighlightTile("Results & Certificates", "Verified PDF certificates", Icons.Rounded.Description, Purple, PurpleSoft, Modifier.weight(1f))
                }
            }

            // Available Courses preview (up to 6)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Available Courses", style = MaterialTheme.typography.titleMedium)
                Text(
                    "See All",
                    color = AdminBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigate(AppPage.COURSE) }.padding(8.dp)
                )
            }
            val previewCourses = uiState.data.courses.take(6)
            GcssCard(padding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    previewCourses.forEachIndexed { idx, course ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(IndigoSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Indigo, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(course.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Slate900)
                            }
                            Text(
                                "${FormatUtils.formatCurrency(course.fee)}/mo",
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldDark,
                                fontSize = 13.sp,
                                style = TabularStyle
                            )
                        }
                        if (idx < previewCourses.lastIndex) HorizontalDivider(color = DividerLight)
                    }
                }
            }

            // Quick Action Buttons: Call, Batches, Message
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { safeDialIntent(context, "6307563477") { onToast("Dialer unavailable") } },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onNavigate(AppPage.BATCH) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Sky, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Batches", fontSize = 12.sp, color = Slate900, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onNavigate(AppPage.MESSAGES) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Rounded.Forum, contentDescription = null, tint = AdminBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Message", fontSize = 12.sp, color = Slate900, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, style = TabularStyle)
        Text(label, color = Color(0xFFDBEAFE), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun HighlightTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    bgTint: Color,
    modifier: Modifier = Modifier
) {
    GcssCard(modifier = modifier, padding = 12.dp) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bgTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Slate900)
        Text(subtitle, fontSize = 11.sp, color = Slate500)
    }
}

@Composable
fun ShortcutsScreen(
    keypadState: KeypadState,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(selectedCategory, search) {
        ALL_SHORTCUTS.filter { item ->
            val catMatch = selectedCategory == "All" || item.category == selectedCategory
            val q = search.trim().lowercase()
            val qMatch = q.isEmpty() ||
                item.action.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.keys.joinToString("+").lowercase().contains(q)
            catMatch && qMatch
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Keyboard Shortcuts",
            subtitle = "${filtered.size} of ${ALL_SHORTCUTS.size} shortcuts",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GcssInputField(
                fieldId = "shortcuts_search",
                value = search,
                label = "",
                placeholder = "Search Ctrl+C, Excel, Tally...",
                keypadState = keypadState,
                onOpenKeypad = onOpenKeypad,
                onSyncValue = onSyncKeypadValue,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate500, modifier = Modifier.size(18.dp)) }
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SHORTCUT_CATEGORIES) { cat ->
                    val selected = selectedCategory == cat
                    val count = if (cat == "All") ALL_SHORTCUTS.size else ALL_SHORTCUTS.count { it.category == cat }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) Violet else CardWhite,
                        border = BorderStroke(1.dp, if (selected) Violet else CardBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { selectedCategory = cat }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$cat ($count)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Slate700,
                                style = TabularStyle
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Keyboard,
                    title = "No matching shortcuts",
                    subtitle = "Try another keyword or category filter."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filtered.forEach { item ->
                        GcssCard(padding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.category.uppercase(),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Violet,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = item.action,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Slate900
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    item.keys.forEachIndexed { idx, key ->
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = Slate100,
                                            border = BorderStroke(1.dp, Slate300),
                                            shadowElevation = 1.dp
                                        ) {
                                            Text(
                                                text = key,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Slate900,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (idx < item.keys.lastIndex) {
                                            Text("+", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate500)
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
