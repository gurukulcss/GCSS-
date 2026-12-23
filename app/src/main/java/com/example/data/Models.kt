package com.example.data

import com.squareup.moshi.JsonClass

val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

val MONTH_SHORT = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

enum class RoleMode { ADMIN, STUDENT }

enum class BottomTab { HOME, TEACHER, FEES, COURSE, GALLERY }

enum class AppPage {
    HOME,
    ADMISSION,
    FEES,
    COURSE,
    RESULT,
    NOTICE,
    BATCH,
    GALLERY,
    CONTACT,
    ONLINE_PRACTICE,
    QUIZ,
    MESSAGES,
    SHORTCUTS,
    TEACHER,
    OUR_INSTITUTE
}

enum class GalleryType { IMAGE, VIDEO, PDF }

@JsonClass(generateAdapter = true)
data class Batch(
    val id: String,
    val name: String,
    val startTime24: String // e.g., "08:00"
)

@JsonClass(generateAdapter = true)
data class Course(
    val id: String,
    val name: String,
    val fee: Double
)

@JsonClass(generateAdapter = true)
data class Student(
    val id: String, // e.g., "GC-123456"
    val name: String,
    val fatherName: String = "",
    val mobile: String,
    val date: String, // YYYY-MM-DD
    val batchId: String,
    val courseId: String,
    val feeAmount: Double,
    val startMonthIndex: Int, // 0..11
    val startYear: Int,
    val nextDueMonthIndex: Int, // 0..11
    val nextDueYear: Int,
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class FeePayment(
    val id: String,
    val studentId: String,
    val studentName: String,
    val monthIndex: Int,
    val year: Int,
    val amount: Double,
    val paidAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class Certificate(
    val id: String,
    val studentName: String,
    val rollNo: String,
    val fileName: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val uploadedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class Notice(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class InstituteMessage(
    val id: String,
    val studentName: String,
    val mobile: String,
    val subject: String = "",
    val body: String,
    val isFromAdmin: Boolean = false,
    val isRead: Boolean = false,
    val adminReply: String? = null,
    val repliedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class GalleryItem(
    val id: String,
    val title: String,
    val type: GalleryType,
    val filePath: String,
    val fileName: String,
    val fileSizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class LiveClass(
    val id: String,
    val title: String,
    val youtubeUrl: String,
    val videoId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val id: String,
    val text: String,
    val options: List<String>, // 4 options
    val correctIndex: Int // 0..3
)

@JsonClass(generateAdapter = true)
data class Quiz(
    val id: String,
    val title: String,
    val batchId: String, // "all" or specific batchId
    val durationMinutes: Int, // 5, 10, 15, 20, 30
    val perPage: Int, // 1, 2, 5, 10, 0 (=All)
    val questions: List<QuizQuestion>,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class AppData(
    val logoPath: String? = null,
    val batches: List<Batch> = defaultBatches(),
    val courses: List<Course> = defaultCourses(),
    val students: List<Student> = emptyList(),
    val feePayments: List<FeePayment> = emptyList(),
    val certificates: List<Certificate> = emptyList(),
    val notices: List<Notice> = emptyList(),
    val messages: List<InstituteMessage> = emptyList(),
    val gallery: List<GalleryItem> = emptyList(),
    val liveClasses: List<LiveClass> = emptyList(),
    val quizzes: List<Quiz> = emptyList()
)

@JsonClass(generateAdapter = true)
data class InvitePayload(
    val student: Student,
    val course: Course?,
    val batch: Batch?
)

data class ShortcutItem(
    val id: Int,
    val category: String, // "Windows", "MS Word", "MS Excel", "Tally"
    val keys: List<String>,
    val action: String
)

fun defaultBatches(): List<Batch> = listOf(
    Batch(id = "batch_1", name = "Batch 1", startTime24 = "08:00"),
    Batch(id = "batch_2", name = "Batch 2", startTime24 = "10:00"),
    Batch(id = "batch_3", name = "Batch 3", startTime24 = "16:00")
)

fun defaultCourses(): List<Course> = listOf(
    Course(id = "course_dca", name = "DCA", fee = 500.0),
    Course(id = "course_adca", name = "ADCA", fee = 1000.0),
    Course(id = "course_ccc", name = "CCC", fee = 600.0),
    Course(id = "course_tally", name = "Tally", fee = 800.0)
)

fun defaultAppData(): AppData = AppData(
    logoPath = null,
    batches = defaultBatches(),
    courses = defaultCourses()
)
