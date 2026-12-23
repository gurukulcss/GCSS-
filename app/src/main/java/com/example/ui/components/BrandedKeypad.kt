package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
import com.example.ui.theme.KeypadBg
import com.example.ui.theme.KeypadKeyBg
import com.example.ui.theme.KeypadKeySpecialBg
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.KeypadLayout
import com.example.viewmodel.KeypadState
import java.io.File

/**
 * Custom input field that routes ALL text entry through GCSS BrandedKeypad
 * so the phone's native system keyboard NEVER opens.
 */
@Composable
fun GcssInputField(
    fieldId: String,
    value: String,
    label: String,
    placeholder: String,
    keypadState: KeypadState,
    onOpenKeypad: (
        fieldId: String,
        label: String,
        value: String,
        layout: KeypadLayout,
        multiline: Boolean,
        password: Boolean,
        maxLength: Int,
        onValueChange: (String) -> Unit,
        onDone: (() -> Unit)?
    ) -> Unit,
    onSyncValue: (String, String) -> Unit,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    layout: KeypadLayout = KeypadLayout.ABC,
    multiline: Boolean = false,
    password: Boolean = false,
    maxLength: Int = 500,
    minHeight: Dp = 48.dp,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClear: Boolean = true,
    onDone: (() -> Unit)? = null
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val isFocused = keypadState.isOpen && keypadState.fieldId == fieldId

    LaunchedEffect(value) {
        onSyncValue(fieldId, value)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "caret")
    val caretAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "caretAlpha"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isFocused) AdminBlue else Slate700,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        val borderColor = if (isFocused) AdminBlue else CardBorder
        val borderWidth = if (isFocused) 1.5.dp else 1.dp

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CardWhite,
            border = BorderStroke(borderWidth, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clickable {
                    keyboardController?.hide()
                    onOpenKeypad(
                        fieldId,
                        label.ifBlank { placeholder },
                        value,
                        layout,
                        multiline,
                        password,
                        maxLength,
                        onValueChange,
                        onDone
                    )
                }
                .testTag("input_$fieldId")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = if (multiline) 10.dp else 0.dp),
                verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(8.dp))
                }
                val displayText = if (password) "•".repeat(value.length) else value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (multiline) 68.dp else 44.dp),
                    contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart
                ) {
                    if (displayText.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isFocused) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(18.dp)
                                        .alpha(caretAlpha)
                                        .background(AdminBlue)
                                )
                                Spacer(Modifier.width(2.dp))
                            }
                            Text(
                                text = placeholder,
                                color = Slate400,
                                fontSize = 13.5.sp,
                                maxLines = if (multiline) 3 else 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        val scroll = rememberScrollState()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (multiline) Modifier.verticalScroll(scroll) else Modifier),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isFocused) "$displayText${if (caretAlpha > 0.5f) "|" else " "}" else displayText,
                                color = Slate900,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                style = if (layout == KeypadLayout.NUM) TabularStyle else androidx.compose.ui.text.TextStyle.Default,
                                maxLines = if (multiline) 8 else 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (showClear && value.isNotEmpty() && !multiline) {
                    IconButton(
                        onClick = {
                            onValueChange("")
                            onSyncValue(fieldId, "")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = Slate400,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BrandedKeypad(
    state: KeypadState,
    logoPath: String?,
    onInsert: (String) -> Unit,
    onBackspace: () -> Unit,
    onToggleShift: () -> Unit,
    onSwitchLayout: (KeypadLayout) -> Unit,
    onDone: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state.isOpen,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = KeypadBg,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFBAC8DC))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Top utility bar: small logo, active field label, live preview (masked if password), chevron hide
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoBox(
                        logoPath = logoPath,
                        size = 26.dp,
                        cornerRadius = 7.dp,
                        backgroundColor = NavyDeep,
                        borderColor = NavyDeep
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.label.ifBlank { "Input" },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AdminBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val preview = if (state.isPassword) "•".repeat(state.value.length) else state.value
                        Text(
                            text = preview.ifEmpty { "Type below..." },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (preview.isEmpty()) Slate400 else Slate900,
                            style = if (state.layout == KeypadLayout.NUM) TabularStyle else androidx.compose.ui.text.TextStyle.Default,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("keypad_hide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Hide keypad",
                            tint = Slate700
                        )
                    }
                }

                // Keys area with centered watermark logo behind translucent keys
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    // Centered watermark
                    val fileExists = !logoPath.isNullOrBlank() && File(logoPath).exists()
                    Box(
                        modifier = Modifier
                            .matchParentSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (fileExists && logoPath != null) {
                            AsyncImage(
                                model = File(logoPath),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(136.dp)
                                    .alpha(0.18f)
                                    .clip(RoundedCornerShape(24.dp))
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.alpha(0.16f)
                            ) {
                                Text(
                                    text = "G",
                                    fontSize = 86.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = NavyDeep,
                                    lineHeight = 86.sp
                                )
                                Text(
                                    text = "GURUKUL COMPUTER",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.5.sp,
                                    color = NavyDeep
                                )
                            }
                        }
                    }

                    // Key rows by layout
                    when (state.layout) {
                        KeypadLayout.NUM -> NumericKeypadRows(
                            isMultiline = state.isMultiline,
                            onInsert = onInsert,
                            onBackspace = onBackspace,
                            onSwitchAbc = { onSwitchLayout(KeypadLayout.ABC) },
                            onDone = onDone
                        )
                        KeypadLayout.ABC -> AlphaKeypadRows(
                            isShifted = state.isShifted,
                            isMultiline = state.isMultiline,
                            onInsert = onInsert,
                            onBackspace = onBackspace,
                            onToggleShift = onToggleShift,
                            onSwitchSym = { onSwitchLayout(KeypadLayout.SYM) },
                            onDone = onDone
                        )
                        KeypadLayout.SYM -> SymbolKeypadRows(
                            isMultiline = state.isMultiline,
                            onInsert = onInsert,
                            onBackspace = onBackspace,
                            onSwitchAbc = { onSwitchLayout(KeypadLayout.ABC) },
                            onSwitchNum = { onSwitchLayout(KeypadLayout.NUM) },
                            onDone = onDone
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericKeypadRows(
    isMultiline: Boolean,
    onInsert: (String) -> Unit,
    onBackspace: () -> Unit,
    onSwitchAbc: () -> Unit,
    onDone: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        ).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                row.forEach { d ->
                    KeyCap(
                        text = d,
                        modifier = Modifier.weight(1f),
                        height = 50.dp,
                        fontSize = 18.sp,
                        isTabular = true,
                        onClick = { onInsert(d) }
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            KeyCap(
                text = "ABC",
                modifier = Modifier.weight(1f),
                height = 50.dp,
                bg = KeypadKeySpecialBg,
                fontSize = 13.sp,
                onClick = onSwitchAbc
            )
            KeyCap(
                text = "0",
                modifier = Modifier.weight(1f),
                height = 50.dp,
                fontSize = 18.sp,
                isTabular = true,
                onClick = { onInsert("0") }
            )
            KeyCap(
                text = ".",
                modifier = Modifier.weight(0.55f),
                height = 50.dp,
                fontSize = 18.sp,
                onClick = { onInsert(".") }
            )
            IconKeyCap(
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                modifier = Modifier.weight(0.75f),
                height = 50.dp,
                bg = KeypadKeySpecialBg,
                onClick = onBackspace
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            KeyCap(
                text = "Space",
                modifier = Modifier.weight(1.8f),
                height = 46.dp,
                bg = KeypadKeyBg,
                fontSize = 13.sp,
                onClick = { onInsert(" ") }
            )
            ActionDoneKeyCap(
                isMultiline = isMultiline,
                modifier = Modifier.weight(1f),
                height = 46.dp,
                onClick = onDone
            )
        }
    }
}

@Composable
private fun AlphaKeypadRows(
    isShifted: Boolean,
    isMultiline: Boolean,
    onInsert: (String) -> Unit,
    onBackspace: () -> Unit,
    onToggleShift: () -> Unit,
    onSwitchSym: () -> Unit,
    onDone: () -> Unit
) {
    val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    val row3 = listOf("z", "x", "c", "v", "b", "n", "m")

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row1.forEach { k ->
                val ch = if (isShifted) k.uppercase() else k
                KeyCap(text = ch, modifier = Modifier.weight(1f), onClick = { onInsert(ch) })
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row2.forEach { k ->
                val ch = if (isShifted) k.uppercase() else k
                KeyCap(text = ch, modifier = Modifier.weight(1f), onClick = { onInsert(ch) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconKeyCap(
                icon = Icons.Rounded.ArrowUpward,
                contentDescription = "Shift",
                modifier = Modifier.weight(1.4f),
                bg = if (isShifted) AdminBlue else KeypadKeySpecialBg,
                tint = if (isShifted) Color.White else Slate900,
                onClick = onToggleShift
            )
            row3.forEach { k ->
                val ch = if (isShifted) k.uppercase() else k
                KeyCap(text = ch, modifier = Modifier.weight(1f), onClick = { onInsert(ch) })
            }
            IconKeyCap(
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                modifier = Modifier.weight(1.4f),
                bg = KeypadKeySpecialBg,
                onClick = onBackspace
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyCap(
                text = "?123",
                modifier = Modifier.weight(1.5f),
                bg = KeypadKeySpecialBg,
                fontSize = 12.sp,
                onClick = onSwitchSym
            )
            KeyCap(text = ",", modifier = Modifier.weight(0.9f), onClick = { onInsert(",") })
            IconKeyCap(
                icon = Icons.Rounded.SpaceBar,
                contentDescription = "Space",
                modifier = Modifier.weight(3.8f),
                bg = KeypadKeyBg,
                onClick = { onInsert(" ") }
            )
            KeyCap(text = ".", modifier = Modifier.weight(0.9f), onClick = { onInsert(".") })
            ActionDoneKeyCap(
                isMultiline = isMultiline,
                modifier = Modifier.weight(1.7f),
                height = 46.dp,
                onClick = onDone
            )
        }
    }
}

@Composable
private fun SymbolKeypadRows(
    isMultiline: Boolean,
    onInsert: (String) -> Unit,
    onBackspace: () -> Unit,
    onSwitchAbc: () -> Unit,
    onSwitchNum: () -> Unit,
    onDone: () -> Unit
) {
    val row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val row2 = listOf("@", "#", "₹", "%", "&", "-", "+", "(", ")", "/")
    val row3 = listOf(":", ";", "!", "?", ".", ",", "_", "=", "*")

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row1.forEach { ch ->
                KeyCap(text = ch, modifier = Modifier.weight(1f), isTabular = true, onClick = { onInsert(ch) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row2.forEach { ch ->
                KeyCap(text = ch, modifier = Modifier.weight(1f), onClick = { onInsert(ch) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row3.forEach { ch ->
                KeyCap(text = ch, modifier = Modifier.weight(1f), onClick = { onInsert(ch) })
            }
            IconKeyCap(
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                modifier = Modifier.weight(1.4f),
                bg = KeypadKeySpecialBg,
                onClick = onBackspace
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyCap(
                text = "ABC",
                modifier = Modifier.weight(1.4f),
                bg = KeypadKeySpecialBg,
                fontSize = 12.sp,
                onClick = onSwitchAbc
            )
            KeyCap(
                text = "123",
                modifier = Modifier.weight(1.2f),
                bg = KeypadKeySpecialBg,
                fontSize = 12.sp,
                onClick = onSwitchNum
            )
            IconKeyCap(
                icon = Icons.Rounded.SpaceBar,
                contentDescription = "Space",
                modifier = Modifier.weight(3.8f),
                bg = KeypadKeyBg,
                onClick = { onInsert(" ") }
            )
            ActionDoneKeyCap(
                isMultiline = isMultiline,
                modifier = Modifier.weight(1.7f),
                height = 46.dp,
                onClick = onDone
            )
        }
    }
}

@Composable
private fun KeyCap(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp,
    bg: Color = KeypadKeyBg,
    fontSize: androidx.compose.ui.unit.TextUnit = 16.sp,
    isTabular: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = text,
                color = Slate900,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                style = if (isTabular) TabularStyle else androidx.compose.ui.text.TextStyle.Default
            )
        }
    }
}

@Composable
private fun IconKeyCap(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp,
    bg: Color = KeypadKeySpecialBg,
    tint: Color = Slate900,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ActionDoneKeyCap(
    isMultiline: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("keypad_done_button"),
        shape = RoundedCornerShape(8.dp),
        color = AdminBlue,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isMultiline) Icons.AutoMirrored.Rounded.KeyboardReturn else Icons.Rounded.Check,
                contentDescription = if (isMultiline) "Enter" else "Done",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isMultiline) "Enter" else "Done",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
