package com.example.data

import android.net.Uri
import android.util.Base64
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Random

object FormatUtils {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val inviteAdapter = moshi.adapter(InvitePayload::class.java)

    fun formatTime12(time24: String): String {
        val parts = time24.trim().split(":")
        val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return time24
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, m, suffix)
    }

    fun formatCurrency(amount: Double, decimals: Boolean = false): String {
        return if (decimals) {
            String.format(Locale.US, "₹%.2f", amount)
        } else {
            if (amount % 1.0 == 0.0) {
                String.format(Locale.US, "₹%.0f", amount)
            } else {
                String.format(Locale.US, "₹%.2f", amount)
            }
        }
    }

    fun formatMonthYear(monthIndex: Int, year: Int, short: Boolean = false): String {
        val idx = monthIndex.coerceIn(0, 11)
        val name = if (short) MONTH_SHORT[idx] else MONTH_NAMES[idx]
        return "$name $year"
    }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun formatDateDisplay(iso: String): String {
        return try {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
            val d = inFmt.parse(iso)
            if (d != null) outFmt.format(d) else iso
        } catch (_: Exception) {
            iso
        }
    }

    fun formatTimestamp(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb >= 1024) {
            String.format(Locale.US, "%.2f MB", kb / 1024.0)
        } else {
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun currentMonthYear(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.MONTH) to cal.get(Calendar.YEAR)
    }

    fun nextMonthYear(monthIndex: Int, year: Int): Pair<Int, Int> {
        return if (monthIndex >= 11) {
            0 to (year + 1)
        } else {
            (monthIndex + 1) to year
        }
    }

    fun prevMonthYear(monthIndex: Int, year: Int): Pair<Int, Int> {
        return if (monthIndex <= 0) {
            11 to (year - 1)
        } else {
            (monthIndex - 1) to year
        }
    }

    fun normalizeDigits(input: String): String {
        return input.filter { it.isDigit() }
    }

    fun generateStudentId(): String {
        val num = 100000 + Random().nextInt(900000)
        return "GC-$num"
    }

    fun generateId(prefix: String): String {
        return "${prefix}_${System.currentTimeMillis()}_${Random().nextInt(9999)}"
    }

    /**
     * Supports watch?v=, youtu.be/, /live/, /embed/, /shorts/, or raw 11-char YouTube ID.
     */
    fun extractYouTubeId(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val idRegex = Regex("^[a-zA-Z0-9_-]{11}$")
        if (idRegex.matches(trimmed)) return trimmed

        val patterns = listOf(
            Regex("(?:youtube\\.com/watch\\?.*v=)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtu\\.be/)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtube\\.com/live/)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtube\\.com/embed/)([a-zA-Z0-9_-]{11})"),
            Regex("(?:youtube\\.com/shorts/)([a-zA-Z0-9_-]{11})"),
            Regex("[?&]v=([a-zA-Z0-9_-]{11})")
        )
        for (pattern in patterns) {
            val match = pattern.find(trimmed)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun encodeStudentInviteLink(
        student: Student,
        course: Course?,
        batch: Batch?,
        useHttpsScheme: Boolean = true
    ): String {
        val payload = InvitePayload(
            student = student.copy(photoPath = null), // Exclude photo as required
            course = course,
            batch = batch
        )
        val json = inviteAdapter.toJson(payload)
        val encoded = Base64.encodeToString(
            json.toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        val digits = normalizeDigits(student.mobile)
        return if (useHttpsScheme) {
            "https://gcss.app/?mode=student&mobile=$digits&sd=$encoded"
        } else {
            "gcss://invite?mode=student&mobile=$digits&sd=$encoded"
        }
    }

    fun parseStudentInviteUri(uri: Uri?): InvitePayload? {
        if (uri == null) return null
        val sd = uri.getQueryParameter("sd") ?: return null
        return try {
            val decoded = Base64.decode(
                sd,
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            val json = String(decoded, Charsets.UTF_8)
            inviteAdapter.fromJson(json)
        } catch (_: Exception) {
            null
        }
    }
}
