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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormatUtils
import com.example.data.Quiz
import com.example.data.QuizQuestion
import com.example.data.RoleMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GcssCard
import com.example.ui.components.GcssInputField
import com.example.ui.components.PageTopBar
import com.example.ui.theme.AdminBlue
import com.example.ui.theme.AdminBlueSoft
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardWhite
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
import com.example.ui.theme.StudentOrangeDark
import com.example.ui.theme.StudentOrangeSoft
import com.example.ui.theme.TabularStyle
import com.example.viewmodel.AppUiState
import com.example.viewmodel.KeypadLayout
import kotlinx.coroutines.delay
import java.util.Locale

private val QUIZ_DURATIONS = listOf(5, 10, 15, 20, 30)
private val QUIZ_PER_PAGE = listOf(1, 2, 5, 10, 0) // 0 = All

@Composable
fun QuizScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onAddQuiz: (String, String, Int, Int, List<QuizQuestion>) -> Boolean,
    onDeleteQuiz: (String) -> Unit,
    onStartQuiz: (String) -> Unit,
    onExitQuiz: () -> Unit,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    val activeQuiz = uiState.activeQuizId?.let { id -> uiState.data.quizzes.find { it.id == id } }
    if (activeQuiz != null) {
        QuizRunnerView(quiz = activeQuiz, onExit = onExitQuiz)
        return
    }

    val isAdmin = uiState.roleMode == RoleMode.ADMIN
    val visibleQuizzes = remember(uiState.data.quizzes, isAdmin, uiState.activeStudent) {
        if (isAdmin) uiState.data.quizzes
        else {
            val studentBatchId = uiState.activeStudent?.batchId
            uiState.data.quizzes.filter { q ->
                q.batchId == "all" || (studentBatchId != null && q.batchId == studentBatchId)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        PageTopBar(
            title = "Quiz & Tests",
            subtitle = if (isAdmin) "Test Builder & MCQ Runner" else "Solve tests for your batch",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isAdmin) {
                QuizBuilderCard(
                    uiState = uiState,
                    onAddQuiz = onAddQuiz,
                    onOpenKeypad = onOpenKeypad,
                    onSyncKeypadValue = onSyncKeypadValue
                )
            }

            Text(
                if (isAdmin) "Saved Quizzes (${visibleQuizzes.size})" else "Available Quizzes (${visibleQuizzes.size})",
                style = MaterialTheme.typography.titleMedium
            )

            if (visibleQuizzes.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Quiz,
                    title = "No quizzes available",
                    subtitle = if (isAdmin) "Build your first MCQ test above." else "Your teacher will publish quizzes for your batch."
                )
            } else {
                visibleQuizzes.forEach { quiz ->
                    val batchText = if (quiz.batchId == "all") "All Batches"
                    else uiState.batchById(quiz.batchId)?.name ?: "Batch"
                    val perPageLabel = if (quiz.perPage == 0) "All/page" else "${quiz.perPage}/page"

                    GcssCard(padding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(quiz.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Slate900)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "$batchText · ${quiz.durationMinutes} Min · ${quiz.questions.size} Qs · $perPageLabel",
                                    fontSize = 11.5.sp,
                                    color = Slate500,
                                    style = TabularStyle
                                )
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onDeleteQuiz(quiz.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete quiz", tint = RedAlert, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onStartQuiz(quiz.id) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_quiz_${quiz.id}"),
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StudentOrange)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Start Quiz", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizBuilderCard(
    uiState: AppUiState,
    onAddQuiz: (String, String, Int, Int, List<QuizQuestion>) -> Boolean,
    onOpenKeypad: (
        String, String, String, KeypadLayout, Boolean, Boolean, Int, (String) -> Unit, (() -> Unit)?
    ) -> Unit,
    onSyncKeypadValue: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf("all") }
    var duration by remember { mutableIntStateOf(10) }
    var perPage by remember { mutableIntStateOf(1) }

    val draftQuestions = remember { mutableStateListOf<QuizQuestion>() }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }

    GcssCard(padding = 14.dp) {
        Text("Create MCQ Quiz", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Slate900)
        Spacer(Modifier.height(10.dp))
        GcssInputField(
            fieldId = "quiz_title",
            value = title,
            label = "Quiz Title",
            placeholder = "e.g., Fundamentals Test 1",
            keypadState = uiState.keypad,
            onOpenKeypad = onOpenKeypad,
            onSyncValue = onSyncKeypadValue,
            onValueChange = { title = it }
        )

        // Batch selector
        Spacer(Modifier.height(10.dp))
        Text("Target Batch", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
        Spacer(Modifier.height(5.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChipPill(
                    label = "All Batches",
                    selected = selectedBatchId == "all",
                    onClick = { selectedBatchId = "all" }
                )
            }
            items(uiState.data.batches, key = { it.id }) { b ->
                FilterChipPill(
                    label = b.name,
                    selected = selectedBatchId == b.id,
                    onClick = { selectedBatchId = b.id }
                )
            }
        }

        // Duration selector: 5, 10, 15, 20, 30 Min
        Spacer(Modifier.height(10.dp))
        Text("Time Limit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
        Spacer(Modifier.height(5.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(QUIZ_DURATIONS) { min ->
                FilterChipPill(
                    label = "$min Min",
                    selected = duration == min,
                    onClick = { duration = min }
                )
            }
        }

        // Per Page selector: 1, 2, 5, 10, All
        Spacer(Modifier.height(10.dp))
        Text("Questions Per Page", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
        Spacer(Modifier.height(5.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(QUIZ_PER_PAGE) { pp ->
                FilterChipPill(
                    label = if (pp == 0) "All" else "$pp",
                    selected = perPage == pp,
                    onClick = { perPage = pp }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = DividerLight)
        Spacer(Modifier.height(10.dp))
        Text("Add Question (${draftQuestions.size} added)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AdminBlue)
        Spacer(Modifier.height(8.dp))

        GcssInputField(
            fieldId = "quiz_q_text",
            value = qText,
            label = "Question",
            placeholder = "Enter MCQ question...",
            keypadState = uiState.keypad,
            onOpenKeypad = onOpenKeypad,
            onSyncValue = onSyncKeypadValue,
            onValueChange = { qText = it },
            multiline = true
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GcssInputField("quiz_opt_a", optA, "Option A", "A", uiState.keypad, onOpenKeypad, onSyncKeypadValue, { optA = it }, modifier = Modifier.weight(1f))
            GcssInputField("quiz_opt_b", optB, "Option B", "B", uiState.keypad, onOpenKeypad, onSyncKeypadValue, { optB = it }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GcssInputField("quiz_opt_c", optC, "Option C", "C", uiState.keypad, onOpenKeypad, onSyncKeypadValue, { optC = it }, modifier = Modifier.weight(1f))
            GcssInputField("quiz_opt_d", optD, "Option D", "D", uiState.keypad, onOpenKeypad, onSyncKeypadValue, { optD = it }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Text("Correct Option", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate700)
        Spacer(Modifier.height(5.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (correctIdx == idx) EmeraldDark else Slate100,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { correctIdx = idx }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(lbl, color = if (correctIdx == idx) Color.White else Slate700, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                if (qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                    draftQuestions.add(
                        QuizQuestion(
                            id = FormatUtils.generateId("q"),
                            text = qText.trim(),
                            options = listOf(optA.trim(), optB.trim(), optC.trim(), optD.trim()),
                            correctIndex = correctIdx
                        )
                    )
                    qText = ""
                    optA = ""
                    optB = ""
                    optC = ""
                    optD = ""
                    correctIdx = 0
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_question_button"),
            shape = RoundedCornerShape(11.dp),
            border = BorderStroke(1.dp, AdminBlue)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = AdminBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Text("Add Question to Quiz", color = AdminBlue, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                if (onAddQuiz(title, selectedBatchId, duration, perPage, draftQuestions.toList())) {
                    title = ""
                    draftQuestions.clear()
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_quiz_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudentOrange)
        ) {
            Text("Save Quiz (${draftQuestions.size} Questions)", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) AdminBlue else Slate100,
        border = BorderStroke(1.dp, if (selected) AdminBlue else CardBorder),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                label,
                color = if (selected) Color.White else Slate700,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                style = TabularStyle
            )
        }
    }
}

@Composable
private fun QuizRunnerView(
    quiz: Quiz,
    onExit: () -> Unit
) {
    var remainingSeconds by remember(quiz.id) { mutableIntStateOf(quiz.durationMinutes * 60) }
    var submitted by remember(quiz.id) { mutableStateOf(false) }
    var instantAnswer by remember(quiz.id) { mutableStateOf(false) }
    var currentPage by remember(quiz.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(quiz.id) { mutableStateMapOf<String, Int>() }

    // Countdown timer auto-submits at 00:00
    LaunchedEffect(quiz.id, submitted) {
        while (!submitted && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds <= 0) {
                submitted = true
            }
        }
    }

    val perPage = if (quiz.perPage <= 0) quiz.questions.size.coerceAtLeast(1) else quiz.perPage
    val totalPages = ((quiz.questions.size + perPage - 1) / perPage).coerceAtLeast(1)
    val startIdx = (currentPage * perPage).coerceAtMost(quiz.questions.size)
    val endIdx = (startIdx + perPage).coerceAtMost(quiz.questions.size)
    val pageQuestions = quiz.questions.subList(startIdx, endIdx)

    val timerText = remember(remainingSeconds) {
        val m = remainingSeconds / 60
        val s = remainingSeconds % 60
        String.format(Locale.US, "%02d:%02d", m, s)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sticky-style Quiz Runner Header
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, CardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(quiz.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Slate900)
                        Text(
                            "Page ${currentPage + 1} / $totalPages · ${quiz.questions.size} Questions",
                            fontSize = 11.sp,
                            color = Slate500,
                            style = TabularStyle
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (remainingSeconds <= 60) RedSoft else StudentOrangeSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = "Timer",
                                tint = if (remainingSeconds <= 60) RedAlert else StudentOrangeDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                timerText,
                                color = if (remainingSeconds <= 60) RedAlert else StudentOrangeDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                style = TabularStyle
                            )
                        }
                    }
                }
                if (!submitted) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = DividerLight)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Instant Answer Switch (${if (instantAnswer) "ON" else "OFF"})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate700
                        )
                        Switch(
                            checked = instantAnswer,
                            onCheckedChange = { instantAnswer = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDark)
                        )
                    }
                }
            }
        }

        if (submitted) {
            val correct = quiz.questions.count { selectedAnswers[it.id] == it.correctIndex }
            val wrong = quiz.questions.count { selectedAnswers[it.id] != null && selectedAnswers[it.id] != it.correctIndex }
            val unanswered = quiz.questions.size - correct - wrong

            GcssCard(padding = 18.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(EmeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Quiz Summary", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScorePill("Correct", correct.toString(), EmeraldSoft, EmeraldDark, Modifier.weight(1f))
                        ScorePill("Wrong", wrong.toString(), RedSoft, RedAlert, Modifier.weight(1f))
                        ScorePill("Unanswered", unanswered.toString(), Slate100, Slate700, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onExit,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                    ) {
                        Text("Back to Quizzes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        val displayQuestions = if (submitted) quiz.questions else pageQuestions
        displayQuestions.forEachIndexed { idx, q ->
            val qNum = if (submitted) idx + 1 else startIdx + idx + 1
            val chosen = selectedAnswers[q.id]
            val reveal = submitted || (instantAnswer && chosen != null)

            GcssCard(padding = 14.dp) {
                Text(
                    "Q$qNum. ${q.text}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    q.options.forEachIndexed { oIdx, optText ->
                        val isChosen = chosen == oIdx
                        val isCorrect = oIdx == q.correctIndex
                        val bgColor = when {
                            reveal && isCorrect -> EmeraldSoft
                            reveal && isChosen && !isCorrect -> RedSoft
                            isChosen -> AdminBlueSoft
                            else -> Slate100
                        }
                        val borderColor = when {
                            reveal && isCorrect -> EmeraldDark
                            reveal && isChosen && !isCorrect -> RedAlert
                            isChosen -> AdminBlue
                            else -> CardBorder
                        }
                        val txtColor = when {
                            reveal && isCorrect -> EmeraldDark
                            reveal && isChosen && !isCorrect -> RedAlert
                            isChosen -> AdminBlue
                            else -> Slate900
                        }
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = bgColor,
                            border = BorderStroke(1.2.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .clickable(enabled = !submitted) {
                                    selectedAnswers[q.id] = oIdx
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${('A' + oIdx)}.",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = txtColor
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    optText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = txtColor,
                                    modifier = Modifier.weight(1f)
                                )
                                if (reveal && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = EmeraldDark, modifier = Modifier.size(18.dp))
                                } else if (reveal && isChosen && !isCorrect) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Wrong", tint = RedAlert, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!submitted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentPage > 0) currentPage-- },
                    enabled = currentPage > 0,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("Prev", fontWeight = FontWeight.Bold, color = if (currentPage > 0) Slate900 else Slate500)
                }
                if (currentPage < totalPages - 1) {
                    Button(
                        onClick = { currentPage++ },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                    ) {
                        Text("Next", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { submitted = true },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("submit_quiz_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark)
                    ) {
                        Text("Submit Quiz", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Text("Exit Quiz", color = Slate700, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ScorePill(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = fg, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, style = TabularStyle)
            Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
