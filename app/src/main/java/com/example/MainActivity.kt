package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppPage
import com.example.data.GalleryType
import com.example.data.RoleMode
import com.example.ui.components.AppHeader
import com.example.ui.components.BottomNav
import com.example.ui.components.BrandedKeypad
import com.example.ui.components.FeeHistoryBottomSheet
import com.example.ui.components.GcssToast
import com.example.ui.components.LogoModal
import com.example.ui.components.PdfAndMediaViewerModal
import com.example.ui.components.QuickMessageDialog
import com.example.ui.components.ResetConfirmModal
import com.example.ui.components.RoleSwitcher
import com.example.ui.components.SendStudentModal
import com.example.ui.screens.AdmissionScreen
import com.example.ui.screens.BatchScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.CourseScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NoticeScreen
import com.example.ui.screens.OnlinePracticeScreen
import com.example.ui.screens.OurInstituteScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.ShortcutsScreen
import com.example.ui.screens.TeacherScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.GcssTheme
import com.example.ui.theme.OuterBackdrop
import com.example.ui.theme.Slate300
import com.example.viewmodel.GcssViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GcssViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleInviteUri(intent?.data)

        setContent {
            GcssTheme {
                GcssAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleInviteUri(intent.data)
    }
}

@Composable
private fun GcssAppRoot(viewModel: GcssViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Keep native IME hidden whenever our custom BrandedKeypad is active
    LaunchedEffect(uiState.keypad.isOpen) {
        if (uiState.keypad.isOpen) {
            keyboardController?.hide()
        }
    }

    // Handle system Back cleanly for keypad, modals, quiz runner, and secondary screens
    val shouldInterceptBack = uiState.keypad.isOpen ||
        uiState.mediaViewer != null ||
        uiState.sendStudentTarget != null ||
        uiState.quickMessageStudent != null ||
        uiState.feeHistoryStudent != null ||
        uiState.showLogoModal ||
        uiState.showResetModal ||
        uiState.activeQuizId != null ||
        uiState.currentPage != AppPage.HOME

    BackHandler(enabled = shouldInterceptBack) {
        viewModel.navigateBack()
    }

    // Outer desktop/tablet backdrop (#e6ebf2) with centered mobile shell (max 540dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OuterBackdrop),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .shadow(16.dp)
                .border(width = 1.dp, color = Slate300.copy(alpha = 0.6f))
                .background(AppBackground)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Persistent Sticky Top Header
                AppHeader(
                    logoPath = uiState.data.logoPath,
                    roleMode = uiState.roleMode,
                    onLogoClick = {
                        if (uiState.roleMode == RoleMode.ADMIN) {
                            viewModel.openLogoModal()
                        } else {
                            viewModel.navigateTo(AppPage.HOME)
                        }
                    }
                )

                // Persistent Role Switcher with 5-second press-and-hold reset on Student App
                RoleSwitcher(
                    roleMode = uiState.roleMode,
                    totalStudents = uiState.data.students.size,
                    onSelectRole = { viewModel.setRoleMode(it) },
                    onHoldResetTriggered = { viewModel.openResetModal() }
                )

                // Scrollable Main Page Content with fadeInUp (0.18s) animation
                val scrollState = rememberScrollState()
                LaunchedEffect(uiState.currentPage, uiState.activeQuizId) {
                    scrollState.scrollTo(0)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedContent(
                            targetState = uiState.currentPage,
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 18 }) togetherWith
                                    fadeOut(tween(120))
                            },
                            label = "pageTransition"
                        ) { page ->
                            when (page) {
                                AppPage.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onStudentLogin = { viewModel.loginStudent(it) },
                                    onStudentLogout = { viewModel.logoutStudent() },
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.ADMISSION -> AdmissionScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onSavePhoto = viewModel::saveStudentPhotoTemp,
                                    onAddBatch = viewModel::addBatch,
                                    onAdmitStudent = viewModel::admitStudent,
                                    onUpdateStudentName = viewModel::updateStudentName,
                                    onDeleteStudent = viewModel::deleteStudent,
                                    onDeleteAllStudents = viewModel::deleteAllStudents,
                                    onOpenSendModal = viewModel::openSendStudentModal,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.FEES -> FeesScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onPayNow = viewModel::payStudentFee,
                                    onMarkUnpaid = viewModel::markPaymentUnpaid,
                                    onOpenFeeHistory = viewModel::openFeeHistory,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.COURSE -> CourseScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onAddCourse = viewModel::addCourse,
                                    onDeleteCourse = viewModel::deleteCourse,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.BATCH -> BatchScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onAddBatch = { n, t -> viewModel.addBatch(n, t) },
                                    onDeleteBatch = viewModel::deleteBatch,
                                    onResetBatches = viewModel::resetBatches,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.RESULT -> ResultScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onUploadCertificate = viewModel::uploadCertificatePdf,
                                    onDeleteCertificate = viewModel::deleteCertificate,
                                    onDeleteAllCertificates = viewModel::deleteAllCertificates,
                                    onOpenMedia = viewModel::openMediaViewer,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.NOTICE -> NoticeScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onPublishNotice = viewModel::publishNotice,
                                    onDeleteNotice = viewModel::deleteNotice,
                                    onSendStudentMessage = viewModel::sendStudentMessage,
                                    onOpenMessagesPage = { viewModel.navigateTo(AppPage.MESSAGES) },
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.GALLERY -> GalleryScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onAddImage = viewModel::addGalleryImage,
                                    onAddVideo = viewModel::addGalleryVideo,
                                    onAddPdf = viewModel::addGalleryPdf,
                                    onDeleteItem = viewModel::deleteGalleryItem,
                                    onSetAsLogo = viewModel::setLogoFromGalleryImage,
                                    onResetLogo = viewModel::resetLogo,
                                    onOpenMedia = viewModel::openMediaViewer,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.CONTACT -> ContactScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onUpdateStudentName = viewModel::updateStudentName,
                                    onDeleteStudent = viewModel::deleteStudent,
                                    onQuickMessage = viewModel::openQuickMessageDialog,
                                    onToast = { viewModel.showToast(it, isError = true) },
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.ONLINE_PRACTICE -> OnlinePracticeScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onAddLiveClass = viewModel::addLiveClass,
                                    onDeleteLiveClass = viewModel::deleteLiveClass,
                                    onToast = { viewModel.showToast(it, isError = true) },
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.QUIZ -> QuizScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onAddQuiz = viewModel::addQuiz,
                                    onDeleteQuiz = viewModel::deleteQuiz,
                                    onStartQuiz = viewModel::startQuiz,
                                    onExitQuiz = viewModel::exitQuiz,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.MESSAGES -> MessagesScreen(
                                    uiState = uiState,
                                    onBack = { viewModel.navigateBack() },
                                    onSendStudentMessage = viewModel::sendStudentMessage,
                                    onOpenSendStudentModal = viewModel::openSendStudentModal,
                                    onReplyMessage = viewModel::replyToMessage,
                                    onMarkRead = viewModel::markMessageRead,
                                    onDeleteMessage = viewModel::deleteMessage,
                                    onClearAllMessages = viewModel::clearAllMessages,
                                    onToast = { viewModel.showToast(it, isError = true) },
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue
                                )

                                AppPage.SHORTCUTS -> ShortcutsScreen(
                                    keypadState = uiState.keypad,
                                    onOpenKeypad = viewModel::openKeypad,
                                    onSyncKeypadValue = viewModel::syncKeypadValue,
                                    onBack = { viewModel.navigateBack() }
                                )

                                AppPage.TEACHER -> TeacherScreen(
                                    onBack = { viewModel.navigateBack() },
                                    onToast = { viewModel.showToast(it, isError = true) }
                                )

                                AppPage.OUR_INSTITUTE -> OurInstituteScreen(
                                    uiState = uiState,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onBack = { viewModel.navigateBack() },
                                    onToast = { viewModel.showToast(it, isError = true) }
                                )
                            }
                        }
                        // Generous bottom scroll padding when BrandedKeypad is open
                        Spacer(Modifier.height(if (uiState.keypad.isOpen) 290.dp else 20.dp))
                    }
                }

                // Persistent 5-tab Bottom Navigation
                BottomNav(
                    activeTab = uiState.currentBottomTab,
                    onSelectTab = { viewModel.navigateBottomTab(it) }
                )
            }

            // Modals Layer
            if (uiState.showLogoModal) {
                LogoModal(
                    currentLogoPath = uiState.data.logoPath,
                    galleryImages = uiState.data.gallery.filter { it.type == GalleryType.IMAGE },
                    onUploadLogo = viewModel::uploadCustomLogo,
                    onSelectGalleryImage = viewModel::setLogoFromGalleryImage,
                    onResetLogo = viewModel::resetLogo,
                    onDismiss = viewModel::closeLogoModal
                )
            }

            if (uiState.showResetModal) {
                ResetConfirmModal(
                    onConfirm = viewModel::confirmResetAllData,
                    onDismiss = viewModel::closeResetModal
                )
            }

            val sendStudent = uiState.sendStudentTarget
            if (sendStudent != null) {
                SendStudentModal(
                    student = sendStudent,
                    sessionId = uiState.sendStudentSessionId,
                    course = uiState.courseById(sendStudent.courseId),
                    batch = uiState.batchById(sendStudent.batchId),
                    keypadState = uiState.keypad,
                    onOpenKeypad = viewModel::openKeypad,
                    onSyncValue = viewModel::syncKeypadValue,
                    onSendInApp = { subj, body ->
                        viewModel.sendAdminMessage(sendStudent, subj, body)
                    },
                    onCopyToast = { viewModel.showToast(it) },
                    onDismiss = viewModel::closeSendStudentModal
                )
            }

            val quickStudent = uiState.quickMessageStudent
            if (quickStudent != null) {
                QuickMessageDialog(
                    student = quickStudent,
                    keypadState = uiState.keypad,
                    onOpenKeypad = viewModel::openKeypad,
                    onSyncValue = viewModel::syncKeypadValue,
                    onSend = { body ->
                        viewModel.sendAdminMessage(quickStudent, "Message from GCSS", body)
                    },
                    onDismiss = viewModel::closeQuickMessageDialog
                )
            }

            val feeStudent = uiState.feeHistoryStudent?.let { target ->
                uiState.data.students.find { it.id == target.id }
            }
            if (feeStudent != null) {
                FeeHistoryBottomSheet(
                    student = feeStudent,
                    courseName = uiState.courseById(feeStudent.courseId)?.name ?: "Course",
                    payments = uiState.data.feePayments.filter { it.studentId == feeStudent.id },
                    isAdmin = uiState.roleMode == RoleMode.ADMIN,
                    onPayNextMonth = { viewModel.payStudentFee(feeStudent) },
                    onMarkUnpaid = viewModel::markPaymentUnpaid,
                    onDismiss = viewModel::closeFeeHistory
                )
            }

            val media = uiState.mediaViewer
            if (media != null) {
                PdfAndMediaViewerModal(
                    content = media,
                    onDismiss = viewModel::closeMediaViewer
                )
            }

            // Global Branded Watermark Keypad (always layered above content & dialogs!)
            BrandedKeypad(
                state = uiState.keypad,
                logoPath = uiState.data.logoPath,
                onInsert = viewModel::keypadInsert,
                onBackspace = viewModel::keypadBackspace,
                onToggleShift = viewModel::keypadToggleShift,
                onSwitchLayout = viewModel::keypadSwitchLayout,
                onDone = viewModel::keypadDone,
                onClose = viewModel::closeKeypad,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Floating Toast
            GcssToast(
                message = uiState.toastMessage,
                isError = uiState.toastIsError,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 86.dp)
            )
        }
    }
}
