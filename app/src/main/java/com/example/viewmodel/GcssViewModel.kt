package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppData
import com.example.data.AppPage
import com.example.data.Batch
import com.example.data.BottomTab
import com.example.data.Certificate
import com.example.data.Course
import com.example.data.FeePayment
import com.example.data.FormatUtils
import com.example.data.GalleryItem
import com.example.data.GalleryType
import com.example.data.InstituteMessage
import com.example.data.LiveClass
import com.example.data.LocalStore
import com.example.data.Notice
import com.example.data.Quiz
import com.example.data.QuizQuestion
import com.example.data.RoleMode
import com.example.data.Student
import com.example.data.defaultAppData
import com.example.data.defaultBatches
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class KeypadLayout { ABC, NUM, SYM }

data class KeypadState(
    val isOpen: Boolean = false,
    val fieldId: String = "",
    val label: String = "",
    val value: String = "",
    val layout: KeypadLayout = KeypadLayout.ABC,
    val isShifted: Boolean = false,
    val isMultiline: Boolean = false,
    val isPassword: Boolean = false,
    val maxLength: Int = 500,
    val onValueChange: (String) -> Unit = {},
    val onDone: (() -> Unit)? = null
)

sealed interface MediaViewerContent {
    data class Pdf(val title: String, val filePath: String) : MediaViewerContent
    data class Image(val title: String, val filePath: String) : MediaViewerContent
    data class Video(val title: String, val filePath: String) : MediaViewerContent
}

data class AppUiState(
    val data: AppData = defaultAppData(),
    val roleMode: RoleMode = RoleMode.ADMIN,
    val currentPage: AppPage = AppPage.HOME,
    val backStack: List<AppPage> = emptyList(),
    val activeStudentMobile: String? = null,
    val toastMessage: String? = null,
    val toastIsError: Boolean = false,
    val showLogoModal: Boolean = false,
    val showResetModal: Boolean = false,
    val sendStudentTarget: Student? = null,
    val sendStudentSessionId: Long = 0L,
    val quickMessageStudent: Student? = null,
    val feeHistoryStudent: Student? = null,
    val mediaViewer: MediaViewerContent? = null,
    val keypad: KeypadState = KeypadState(),
    val activeQuizId: String? = null
) {
    val activeStudent: Student?
        get() = activeStudentMobile?.let { mob ->
            data.students.find { FormatUtils.normalizeDigits(it.mobile) == FormatUtils.normalizeDigits(mob) }
        }

    val totalCollectedFees: Double
        get() = data.feePayments.sumOf { it.amount }

    val unreadMessageCount: Int
        get() = data.messages.count { !it.isFromAdmin && !it.isRead }

    val currentBottomTab: BottomTab?
        get() = when (currentPage) {
            AppPage.HOME -> BottomTab.HOME
            AppPage.TEACHER -> BottomTab.TEACHER
            AppPage.FEES -> BottomTab.FEES
            AppPage.COURSE -> BottomTab.COURSE
            AppPage.GALLERY -> BottomTab.GALLERY
            else -> null
        }

    fun courseById(id: String): Course? = data.courses.find { it.id == id }
    fun batchById(id: String): Batch? = data.batches.find { it.id == id }
}

class GcssViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStore(application.applicationContext)

    private val _uiState = MutableStateFlow(
        AppUiState(
            data = store.loadAppData(),
            activeStudentMobile = store.loadStudentMobile()
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var toastJob: kotlinx.coroutines.Job? = null

    private fun updateAndPersist(transform: (AppData) -> AppData) {
        _uiState.update { state ->
            val nextData = transform(state.data)
            store.saveAppData(nextData)
            state.copy(data = nextData)
        }
    }

    fun showToast(message: String, isError: Boolean = false) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message, toastIsError = isError) }
        toastJob = viewModelScope.launch {
            delay(2800)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = null) }
    }

    // Navigation & Role
    fun setRoleMode(mode: RoleMode) {
        closeKeypad()
        _uiState.update {
            val nextPage = if (mode == RoleMode.STUDENT && it.currentPage == AppPage.ADMISSION) {
                AppPage.HOME
            } else {
                it.currentPage
            }
            it.copy(roleMode = mode, currentPage = nextPage, activeQuizId = null)
        }
    }

    fun navigateTo(page: AppPage) {
        closeKeypad()
        _uiState.update { state ->
            if (state.currentPage == page) return@update state
            if (page == AppPage.HOME) {
                state.copy(currentPage = AppPage.HOME, backStack = emptyList(), activeQuizId = null)
            } else {
                state.copy(
                    currentPage = page,
                    backStack = (state.backStack + state.currentPage).takeLast(12),
                    activeQuizId = null
                )
            }
        }
    }

    fun navigateBottomTab(tab: BottomTab) {
        val target = when (tab) {
            BottomTab.HOME -> AppPage.HOME
            BottomTab.TEACHER -> AppPage.TEACHER
            BottomTab.FEES -> AppPage.FEES
            BottomTab.COURSE -> AppPage.COURSE
            BottomTab.GALLERY -> AppPage.GALLERY
        }
        closeKeypad()
        _uiState.update {
            it.copy(
                currentPage = target,
                backStack = if (target == AppPage.HOME) emptyList() else listOf(AppPage.HOME),
                activeQuizId = null
            )
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.keypad.isOpen) {
            closeKeypad()
            return true
        }
        if (state.mediaViewer != null) {
            _uiState.update { it.copy(mediaViewer = null) }
            return true
        }
        if (state.sendStudentTarget != null) {
            _uiState.update { it.copy(sendStudentTarget = null) }
            return true
        }
        if (state.quickMessageStudent != null) {
            _uiState.update { it.copy(quickMessageStudent = null) }
            return true
        }
        if (state.feeHistoryStudent != null) {
            _uiState.update { it.copy(feeHistoryStudent = null) }
            return true
        }
        if (state.showLogoModal) {
            _uiState.update { it.copy(showLogoModal = false) }
            return true
        }
        if (state.showResetModal) {
            _uiState.update { it.copy(showResetModal = false) }
            return true
        }
        if (state.activeQuizId != null) {
            _uiState.update { it.copy(activeQuizId = null) }
            return true
        }
        if (state.currentPage != AppPage.HOME) {
            val prev = state.backStack.lastOrNull() ?: AppPage.HOME
            _uiState.update {
                it.copy(
                    currentPage = prev,
                    backStack = if (state.backStack.isNotEmpty()) state.backStack.dropLast(1) else emptyList()
                )
            }
            return true
        }
        return false
    }

    // Reset all data
    fun openResetModal() {
        closeKeypad()
        _uiState.update { it.copy(showResetModal = true) }
    }

    fun closeResetModal() {
        _uiState.update { it.copy(showResetModal = false) }
    }

    fun confirmResetAllData() {
        store.clearAll()
        val fresh = defaultAppData()
        store.saveAppData(fresh)
        _uiState.update {
            AppUiState(
                data = fresh,
                roleMode = RoleMode.ADMIN,
                currentPage = AppPage.HOME,
                toastMessage = "All institute data has been reset"
            )
        }
    }

    // Branded Keypad
    fun openKeypad(
        fieldId: String,
        label: String,
        value: String,
        layout: KeypadLayout,
        isMultiline: Boolean = false,
        isPassword: Boolean = false,
        maxLength: Int = 500,
        onValueChange: (String) -> Unit,
        onDone: (() -> Unit)? = null
    ) {
        _uiState.update { state ->
            state.copy(
                keypad = KeypadState(
                    isOpen = true,
                    fieldId = fieldId,
                    label = label,
                    value = value,
                    layout = layout,
                    isShifted = false,
                    isMultiline = isMultiline,
                    isPassword = isPassword,
                    maxLength = maxLength,
                    onValueChange = onValueChange,
                    onDone = onDone
                )
            )
        }
    }

    fun syncKeypadValue(fieldId: String, value: String) {
        _uiState.update { state ->
            if (state.keypad.isOpen && state.keypad.fieldId == fieldId && state.keypad.value != value) {
                state.copy(keypad = state.keypad.copy(value = value))
            } else {
                state
            }
        }
    }

    fun keypadInsert(text: String) {
        val kp = _uiState.value.keypad
        if (!kp.isOpen) return
        if (kp.value.length >= kp.maxLength && text != "\n") return
        val next = (kp.value + text).take(kp.maxLength)
        kp.onValueChange(next)
        _uiState.update {
            it.copy(
                keypad = it.keypad.copy(
                    value = next,
                    isShifted = false
                )
            )
        }
    }

    fun keypadBackspace() {
        val kp = _uiState.value.keypad
        if (!kp.isOpen || kp.value.isEmpty()) return
        val next = kp.value.dropLast(1)
        kp.onValueChange(next)
        _uiState.update { it.copy(keypad = it.keypad.copy(value = next)) }
    }

    fun keypadClear() {
        val kp = _uiState.value.keypad
        if (!kp.isOpen) return
        kp.onValueChange("")
        _uiState.update { it.copy(keypad = it.keypad.copy(value = "")) }
    }

    fun keypadToggleShift() {
        _uiState.update {
            it.copy(keypad = it.keypad.copy(isShifted = !it.keypad.isShifted))
        }
    }

    fun keypadSwitchLayout(layout: KeypadLayout) {
        _uiState.update {
            it.copy(keypad = it.keypad.copy(layout = layout))
        }
    }

    fun keypadDone() {
        val kp = _uiState.value.keypad
        if (kp.isMultiline) {
            keypadInsert("\n")
        } else {
            kp.onDone?.invoke()
            closeKeypad()
        }
    }

    fun closeKeypad() {
        _uiState.update {
            if (!it.keypad.isOpen) it else it.copy(keypad = KeypadState(isOpen = false))
        }
    }

    // Logo Modal (header logo stays SEPARATE from gallery!)
    fun openLogoModal() {
        closeKeypad()
        _uiState.update { it.copy(showLogoModal = true) }
    }

    fun closeLogoModal() {
        _uiState.update { it.copy(showLogoModal = false) }
    }

    fun uploadCustomLogo(uri: Uri) {
        viewModelScope.launch {
            val res = store.saveCompressedImage(uri, prefix = "header_logo", maxDim = 512, quality = 85)
            res.onSuccess { path ->
                updateAndPersist { it.copy(logoPath = path) }
                _uiState.update { it.copy(showLogoModal = false) }
                showToast("Institute logo updated")
            }.onFailure {
                showToast("Failed to load logo image", isError = true)
            }
        }
    }

    fun setLogoFromGalleryImage(item: GalleryItem) {
        if (item.type != GalleryType.IMAGE) return
        viewModelScope.launch {
            val res = store.duplicateImageAsLogo(item.filePath)
            res.onSuccess { path ->
                updateAndPersist { it.copy(logoPath = path) }
                _uiState.update { it.copy(showLogoModal = false) }
                showToast("Gallery image set as institute logo")
            }.onFailure {
                showToast("Could not set logo from image", isError = true)
            }
        }
    }

    fun resetLogo() {
        updateAndPersist { it.copy(logoPath = null) }
        _uiState.update { it.copy(showLogoModal = false) }
        showToast("Logo reset to default G")
    }

    // Student Login / Logout / Invite Link
    fun loginStudent(rawMobile: String) {
        val digits = FormatUtils.normalizeDigits(rawMobile)
        if (digits.length < 10) {
            showToast("Enter a valid 10-digit mobile number", isError = true)
            return
        }
        val match = _uiState.value.data.students.find {
            FormatUtils.normalizeDigits(it.mobile) == digits
        }
        if (match == null) {
            showToast("No student found with mobile $digits", isError = true)
            return
        }
        store.saveStudentMobile(digits)
        closeKeypad()
        _uiState.update { it.copy(activeStudentMobile = digits) }
        showToast("Welcome back, ${match.name}!")
    }

    fun logoutStudent() {
        store.saveStudentMobile(null)
        _uiState.update { it.copy(activeStudentMobile = null) }
        showToast("Logged out from Student Portal")
    }

    fun handleInviteUri(uri: Uri?) {
        val payload = FormatUtils.parseStudentInviteUri(uri) ?: return
        val incoming = payload.student
        val digits = FormatUtils.normalizeDigits(incoming.mobile)
        if (digits.isEmpty()) return

        updateAndPersist { data ->
            val updatedCourses = if (payload.course != null && data.courses.none { it.id == payload.course.id }) {
                data.courses + payload.course
            } else {
                data.courses
            }
            val updatedBatches = if (payload.batch != null && data.batches.none { it.id == payload.batch.id }) {
                data.batches + payload.batch
            } else {
                data.batches
            }
            val existingIdx = data.students.indexOfFirst {
                it.id == incoming.id || FormatUtils.normalizeDigits(it.mobile) == digits
            }
            val updatedStudents = if (existingIdx >= 0) {
                data.students.toMutableList().apply {
                    val existing = this[existingIdx]
                    this[existingIdx] = incoming.copy(photoPath = existing.photoPath)
                }
            } else {
                listOf(incoming.copy(photoPath = null)) + data.students
            }
            data.copy(
                courses = updatedCourses,
                batches = updatedBatches,
                students = updatedStudents
            )
        }
        store.saveStudentMobile(digits)
        _uiState.update {
            it.copy(
                roleMode = RoleMode.STUDENT,
                activeStudentMobile = digits,
                currentPage = AppPage.HOME,
                backStack = emptyList()
            )
        }
        showToast("Welcome, ${incoming.name}! Student profile imported.")
    }

    // Modals helpers
    fun openSendStudentModal(student: Student) {
        closeKeypad()
        _uiState.update {
            it.copy(
                sendStudentTarget = student,
                sendStudentSessionId = System.currentTimeMillis()
            )
        }
    }

    fun closeSendStudentModal() {
        closeKeypad()
        _uiState.update { it.copy(sendStudentTarget = null) }
    }

    fun openQuickMessageDialog(student: Student) {
        closeKeypad()
        _uiState.update { it.copy(quickMessageStudent = student) }
    }

    fun closeQuickMessageDialog() {
        closeKeypad()
        _uiState.update { it.copy(quickMessageStudent = null) }
    }

    fun openFeeHistory(student: Student) {
        closeKeypad()
        _uiState.update { it.copy(feeHistoryStudent = student) }
    }

    fun closeFeeHistory() {
        _uiState.update { it.copy(feeHistoryStudent = null) }
    }

    fun openMediaViewer(content: MediaViewerContent) {
        closeKeypad()
        _uiState.update { it.copy(mediaViewer = content) }
    }

    fun closeMediaViewer() {
        _uiState.update { it.copy(mediaViewer = null) }
    }

    // Batches
    fun addBatch(name: String, time24: String): Batch? {
        val cleanName = name.trim()
        val cleanTime = time24.trim().ifEmpty { "09:00" }
        if (cleanName.isEmpty()) {
            showToast("Enter batch name", isError = true)
            return null
        }
        val batch = Batch(
            id = FormatUtils.generateId("batch"),
            name = cleanName,
            startTime24 = cleanTime
        )
        updateAndPersist { it.copy(batches = it.batches + batch) }
        showToast("Batch '$cleanName' added")
        return batch
    }

    fun deleteBatch(batchId: String) {
        val current = _uiState.value.data.batches
        if (current.size <= 1) {
            showToast("At least 1 batch is required", isError = true)
            return
        }
        updateAndPersist { data ->
            data.copy(batches = data.batches.filterNot { it.id == batchId })
        }
        showToast("Batch deleted")
    }

    fun resetBatches() {
        updateAndPersist { it.copy(batches = defaultBatches()) }
        showToast("Batches reset to 3 defaults")
    }

    // Courses
    fun addCourse(name: String, feeStr: String): Boolean {
        val cleanName = name.trim()
        val fee = feeStr.trim().toDoubleOrNull()
        if (cleanName.isEmpty() || fee == null || fee <= 0) {
            showToast("Enter valid course name and monthly fee", isError = true)
            return false
        }
        val course = Course(
            id = FormatUtils.generateId("course"),
            name = cleanName,
            fee = fee
        )
        updateAndPersist { it.copy(courses = it.courses + course) }
        showToast("Course '$cleanName' added")
        return true
    }

    fun deleteCourse(courseId: String) {
        val current = _uiState.value.data.courses
        if (current.size <= 1) {
            showToast("At least 1 course is required", isError = true)
            return
        }
        updateAndPersist { data ->
            data.copy(courses = data.courses.filterNot { it.id == courseId })
        }
        showToast("Course deleted")
    }

    // Students / Admission
    fun saveStudentPhotoTemp(uri: Uri, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            store.saveCompressedImage(uri, prefix = "student", maxDim = 512, quality = 78)
                .onSuccess(onSaved)
                .onFailure { showToast("Could not process photo", isError = true) }
        }
    }

    fun admitStudent(
        name: String,
        fatherName: String,
        mobile: String,
        dateIso: String,
        batchId: String,
        courseId: String,
        startMonthIndex: Int,
        startYear: Int,
        photoPath: String?
    ): Student? {
        val cleanName = name.trim()
        val digits = FormatUtils.normalizeDigits(mobile)
        if (cleanName.isEmpty()) {
            showToast("Student name is required", isError = true)
            return null
        }
        if (digits.length < 10) {
            showToast("Enter a valid 10-digit mobile number", isError = true)
            return null
        }
        val course = _uiState.value.data.courses.find { it.id == courseId }
            ?: _uiState.value.data.courses.firstOrNull()
        val fee = course?.fee ?: 500.0
        val student = Student(
            id = FormatUtils.generateStudentId(),
            name = cleanName,
            fatherName = fatherName.trim(),
            mobile = digits,
            date = dateIso.ifBlank { FormatUtils.todayIso() },
            batchId = batchId,
            courseId = course?.id ?: "",
            feeAmount = fee,
            startMonthIndex = startMonthIndex,
            startYear = startYear,
            nextDueMonthIndex = startMonthIndex,
            nextDueYear = startYear,
            photoPath = photoPath
        )
        updateAndPersist { data ->
            data.copy(students = listOf(student) + data.students)
        }
        showToast("Admitted ${student.name} (${student.id})")
        openSendStudentModal(student)
        return student
    }

    fun updateStudentName(studentId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) {
            showToast("Name cannot be empty", isError = true)
            return
        }
        updateAndPersist { data ->
            data.copy(
                students = data.students.map {
                    if (it.id == studentId) it.copy(name = clean) else it
                },
                feePayments = data.feePayments.map {
                    if (it.studentId == studentId) it.copy(studentName = clean) else it
                }
            )
        }
        showToast("Student updated")
    }

    fun deleteStudent(studentId: String) {
        val target = _uiState.value.data.students.find { it.id == studentId }
        store.deleteFileIfExists(target?.photoPath)
        updateAndPersist { data ->
            data.copy(
                students = data.students.filterNot { it.id == studentId },
                feePayments = data.feePayments.filterNot { it.studentId == studentId }
            )
        }
        if (target != null && _uiState.value.activeStudentMobile == FormatUtils.normalizeDigits(target.mobile)) {
            logoutStudent()
        }
        showToast("Student deleted")
    }

    fun deleteAllStudents() {
        _uiState.value.data.students.forEach { store.deleteFileIfExists(it.photoPath) }
        updateAndPersist { it.copy(students = emptyList(), feePayments = emptyList()) }
        store.saveStudentMobile(null)
        _uiState.update { it.copy(activeStudentMobile = null) }
        showToast("All students deleted")
    }

    // Fees (INSTANT PAY with NO confirmation popup!)
    fun payStudentFee(student: Student) {
        val payment = FeePayment(
            id = FormatUtils.generateId("fee"),
            studentId = student.id,
            studentName = student.name,
            monthIndex = student.nextDueMonthIndex,
            year = student.nextDueYear,
            amount = student.feeAmount,
            paidAt = System.currentTimeMillis()
        )
        val (nextM, nextY) = FormatUtils.nextMonthYear(student.nextDueMonthIndex, student.nextDueYear)
        updateAndPersist { data ->
            data.copy(
                feePayments = listOf(payment) + data.feePayments,
                students = data.students.map {
                    if (it.id == student.id) {
                        it.copy(nextDueMonthIndex = nextM, nextDueYear = nextY)
                    } else it
                }
            )
        }
        showToast("Paid ${FormatUtils.formatMonthYear(payment.monthIndex, payment.year, short = true)} for ${student.name}")
    }

    fun markPaymentUnpaid(payment: FeePayment) {
        updateAndPersist { data ->
            val updatedPayments = data.feePayments.filterNot { it.id == payment.id }
            val updatedStudents = data.students.map { s ->
                if (s.id == payment.studentId) {
                    val (prevM, prevY) = FormatUtils.prevMonthYear(s.nextDueMonthIndex, s.nextDueYear)
                    // Roll back to the earlier month (payment's month if it's strictly earlier than nextDue)
                    val payVal = payment.year * 12 + payment.monthIndex
                    val dueVal = s.nextDueYear * 12 + s.nextDueMonthIndex
                    if (payVal < dueVal) {
                        s.copy(nextDueMonthIndex = payment.monthIndex, nextDueYear = payment.year)
                    } else {
                        s.copy(nextDueMonthIndex = prevM, nextDueYear = prevY)
                    }
                } else s
            }
            data.copy(feePayments = updatedPayments, students = updatedStudents)
        }
        showToast("Payment reverted to Pending")
    }

    // Results / Certificates
    fun uploadCertificatePdf(studentName: String, rollNo: String, uri: Uri, onDone: () -> Unit) {
        val cleanName = studentName.trim()
        val cleanRoll = rollNo.trim()
        if (cleanName.isEmpty() || cleanRoll.isEmpty()) {
            showToast("Enter student name and roll number", isError = true)
            return
        }
        viewModelScope.launch {
            val res = store.saveBinaryFile(uri, prefix = "cert", extension = "pdf")
            res.onSuccess { (path, origName, size) ->
                val cert = Certificate(
                    id = FormatUtils.generateId("cert"),
                    studentName = cleanName,
                    rollNo = cleanRoll,
                    fileName = origName,
                    filePath = path,
                    fileSizeBytes = size
                )
                updateAndPersist { it.copy(certificates = listOf(cert) + it.certificates) }
                showToast("Certificate uploaded for $cleanName")
                onDone()
            }.onFailure { err ->
                showToast(err.message ?: "Failed to upload PDF (max 2.5 MB)", isError = true)
            }
        }
    }

    fun deleteCertificate(cert: Certificate) {
        store.deleteFileIfExists(cert.filePath)
        updateAndPersist { it.copy(certificates = it.certificates.filterNot { c -> c.id == cert.id }) }
        showToast("Certificate deleted")
    }

    fun deleteAllCertificates() {
        _uiState.value.data.certificates.forEach { store.deleteFileIfExists(it.filePath) }
        updateAndPersist { it.copy(certificates = emptyList()) }
        showToast("All certificates deleted")
    }

    // Notices
    fun publishNotice(title: String, body: String): Boolean {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            showToast("Enter notice title and message", isError = true)
            return false
        }
        val notice = Notice(
            id = FormatUtils.generateId("notice"),
            title = cleanTitle,
            body = cleanBody
        )
        updateAndPersist { it.copy(notices = listOf(notice) + it.notices) }
        showToast("Notice published")
        return true
    }

    fun deleteNotice(noticeId: String) {
        updateAndPersist { it.copy(notices = it.notices.filterNot { n -> n.id == noticeId }) }
        showToast("Notice deleted")
    }

    // Messages
    fun sendStudentMessage(name: String, mobile: String, subject: String, body: String): Boolean {
        val cleanName = name.trim()
        val digits = FormatUtils.normalizeDigits(mobile)
        val cleanBody = body.trim()
        if (cleanName.isEmpty() || digits.length < 10 || cleanBody.isEmpty()) {
            showToast("Fill name, 10-digit mobile, and message", isError = true)
            return false
        }
        val msg = InstituteMessage(
            id = FormatUtils.generateId("msg"),
            studentName = cleanName,
            mobile = digits,
            subject = subject.trim(),
            body = cleanBody,
            isFromAdmin = false,
            isRead = false
        )
        updateAndPersist { it.copy(messages = listOf(msg) + it.messages) }
        showToast("Message sent to Admin")
        return true
    }

    fun sendAdminMessage(student: Student, subject: String, body: String): Boolean {
        val cleanBody = body.trim()
        if (cleanBody.isEmpty()) {
            showToast("Write a message first", isError = true)
            return false
        }
        val msg = InstituteMessage(
            id = FormatUtils.generateId("msg"),
            studentName = student.name,
            mobile = FormatUtils.normalizeDigits(student.mobile),
            subject = subject.trim().ifEmpty { "From GCSS Admin" },
            body = cleanBody,
            isFromAdmin = true,
            isRead = true
        )
        updateAndPersist { it.copy(messages = listOf(msg) + it.messages) }
        showToast("Sent in-app message to ${student.name}")
        return true
    }

    fun replyToMessage(messageId: String, replyText: String) {
        val clean = replyText.trim()
        if (clean.isEmpty()) {
            showToast("Enter a reply message", isError = true)
            return
        }
        updateAndPersist { data ->
            data.copy(
                messages = data.messages.map {
                    if (it.id == messageId) {
                        it.copy(adminReply = clean, repliedAt = System.currentTimeMillis(), isRead = true)
                    } else it
                }
            )
        }
        showToast("Reply saved")
    }

    fun markMessageRead(messageId: String) {
        updateAndPersist { data ->
            data.copy(
                messages = data.messages.map {
                    if (it.id == messageId) it.copy(isRead = true) else it
                }
            )
        }
    }

    fun deleteMessage(messageId: String) {
        updateAndPersist { it.copy(messages = it.messages.filterNot { m -> m.id == messageId }) }
        showToast("Message deleted")
    }

    fun clearAllMessages() {
        updateAndPersist { it.copy(messages = emptyList()) }
        showToast("All messages cleared")
    }

    // Gallery
    fun addGalleryImage(title: String, uri: Uri, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = store.saveCompressedImage(uri, prefix = "gal_img", maxDim = 1024, quality = 82)
            res.onSuccess { path ->
                val item = GalleryItem(
                    id = FormatUtils.generateId("gal"),
                    title = title.trim().ifEmpty { "Campus Photo" },
                    type = GalleryType.IMAGE,
                    filePath = path,
                    fileName = path.substringAfterLast('/')
                )
                updateAndPersist { it.copy(gallery = listOf(item) + it.gallery) }
                showToast("Photo added to Gallery")
                onDone()
            }.onFailure {
                showToast("Failed to save photo", isError = true)
            }
        }
    }

    fun addGalleryVideo(title: String, uri: Uri, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = store.saveBinaryFile(uri, prefix = "gal_vid", extension = "mp4")
            res.onSuccess { (path, origName, size) ->
                val item = GalleryItem(
                    id = FormatUtils.generateId("gal"),
                    title = title.trim().ifEmpty { origName.substringBeforeLast('.') },
                    type = GalleryType.VIDEO,
                    filePath = path,
                    fileName = origName,
                    fileSizeBytes = size
                )
                updateAndPersist { it.copy(gallery = listOf(item) + it.gallery) }
                showToast("Video added to Gallery")
                onDone()
            }.onFailure { err ->
                showToast(err.message ?: "Video must be under 2.5 MB", isError = true)
            }
        }
    }

    fun addGalleryPdf(title: String, uri: Uri, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = store.saveBinaryFile(uri, prefix = "gal_pdf", extension = "pdf")
            res.onSuccess { (path, origName, size) ->
                val item = GalleryItem(
                    id = FormatUtils.generateId("gal"),
                    title = title.trim().ifEmpty { origName.substringBeforeLast('.') },
                    type = GalleryType.PDF,
                    filePath = path,
                    fileName = origName,
                    fileSizeBytes = size
                )
                updateAndPersist { it.copy(gallery = listOf(item) + it.gallery) }
                showToast("PDF added to Gallery")
                onDone()
            }.onFailure { err ->
                showToast(err.message ?: "PDF must be under 2.5 MB", isError = true)
            }
        }
    }

    fun deleteGalleryItem(item: GalleryItem) {
        store.deleteFileIfExists(item.filePath)
        updateAndPersist { it.copy(gallery = it.gallery.filterNot { g -> g.id == item.id }) }
        showToast("Media deleted")
    }

    // Online Practice / Live Classes
    fun addLiveClass(title: String, rawUrl: String): Boolean {
        val videoId = FormatUtils.extractYouTubeId(rawUrl)
        if (videoId == null) {
            showToast("Enter a valid YouTube link or 11-char ID", isError = true)
            return false
        }
        val cleanTitle = title.trim().ifEmpty { "Live Practice Session" }
        val item = LiveClass(
            id = FormatUtils.generateId("live"),
            title = cleanTitle,
            youtubeUrl = rawUrl.trim(),
            videoId = videoId
        )
        updateAndPersist { it.copy(liveClasses = listOf(item) + it.liveClasses) }
        showToast("Live class added")
        return true
    }

    fun deleteLiveClass(id: String) {
        updateAndPersist { it.copy(liveClasses = it.liveClasses.filterNot { l -> l.id == id }) }
        showToast("Live class removed")
    }

    // Quizzes
    fun addQuiz(
        title: String,
        batchId: String,
        durationMinutes: Int,
        perPage: Int,
        questions: List<QuizQuestion>
    ): Boolean {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            showToast("Enter quiz title", isError = true)
            return false
        }
        if (questions.isEmpty()) {
            showToast("Add at least 1 question", isError = true)
            return false
        }
        val quiz = Quiz(
            id = FormatUtils.generateId("quiz"),
            title = cleanTitle,
            batchId = batchId,
            durationMinutes = durationMinutes,
            perPage = perPage,
            questions = questions
        )
        updateAndPersist { it.copy(quizzes = listOf(quiz) + it.quizzes) }
        showToast("Quiz '$cleanTitle' created")
        return true
    }

    fun deleteQuiz(quizId: String) {
        updateAndPersist { it.copy(quizzes = it.quizzes.filterNot { q -> q.id == quizId }) }
        showToast("Quiz deleted")
    }

    fun startQuiz(quizId: String) {
        closeKeypad()
        _uiState.update { it.copy(activeQuizId = quizId) }
    }

    fun exitQuiz() {
        _uiState.update { it.copy(activeQuizId = null) }
    }
}
