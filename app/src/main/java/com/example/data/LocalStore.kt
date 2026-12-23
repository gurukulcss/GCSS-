package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

const val MAX_PDF_VIDEO_BYTES: Long = (2.5 * 1024 * 1024).toLong() // 2.5 MB limit

class LocalStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val appDataAdapter = moshi.adapter(AppData::class.java)
    private val mediaDir = File(context.filesDir, "gcss_media").apply { mkdirs() }

    fun loadAppData(): AppData {
        val raw = prefs.getString(KEY_APP_DATA, null) ?: return defaultAppData()
        return try {
            val parsed = appDataAdapter.fromJson(raw) ?: defaultAppData()
            parsed.copy(
                batches = if (parsed.batches.isEmpty()) defaultBatches() else parsed.batches,
                courses = if (parsed.courses.isEmpty()) defaultCourses() else parsed.courses
            )
        } catch (_: Exception) {
            defaultAppData()
        }
    }

    fun saveAppData(data: AppData) {
        val json = appDataAdapter.toJson(data)
        prefs.edit().putString(KEY_APP_DATA, json).apply()
    }

    fun loadStudentMobile(): String? {
        return prefs.getString(KEY_STUDENT_MOBILE, null)?.takeIf { it.isNotBlank() }
    }

    fun saveStudentMobile(mobile: String?) {
        if (mobile.isNullOrBlank()) {
            prefs.edit().remove(KEY_STUDENT_MOBILE).apply()
        } else {
            prefs.edit().putString(KEY_STUDENT_MOBILE, FormatUtils.normalizeDigits(mobile)).apply()
        }
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        try {
            mediaDir.listFiles()?.forEach { it.delete() }
        } catch (_: Exception) {
        }
    }

    fun queryDisplayNameAndSize(uri: Uri): Pair<String, Long> {
        var name = "file_${System.currentTimeMillis()}"
        var size = -1L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    cursor.getString(nameIdx)?.let { if (it.isNotBlank()) name = it }
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    suspend fun saveCompressedImage(uri: Uri, prefix: String, maxDim: Int = 720, quality: Int = 78): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Could not open image"))

                var sampleSize = 1
                val largest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                while (largest / sampleSize > maxDim * 2) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(IllegalStateException("Could not decode image"))

                val scale = minOf(
                    1f,
                    maxDim.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
                )
                val finalBitmap = if (scale < 1f) {
                    val w = (rawBitmap.width * scale).toInt().coerceAtLeast(1)
                    val h = (rawBitmap.height * scale).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(rawBitmap, w, h, true).also {
                        if (it !== rawBitmap) rawBitmap.recycle()
                    }
                } else {
                    rawBitmap
                }

                val baos = ByteArrayOutputStream()
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                finalBitmap.recycle()

                val targetFile = File(mediaDir, "${prefix}_${System.currentTimeMillis()}.jpg")
                FileOutputStream(targetFile).use { it.write(baos.toByteArray()) }
                Result.success(targetFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun duplicateImageAsLogo(sourcePath: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val src = File(sourcePath)
                if (!src.exists()) return@withContext Result.failure(IllegalStateException("Image missing"))
                val targetFile = File(mediaDir, "logo_copy_${System.currentTimeMillis()}.jpg")
                src.copyTo(targetFile, overwrite = true)
                Result.success(targetFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun saveBinaryFile(
        uri: Uri,
        prefix: String,
        extension: String,
        maxBytes: Long = MAX_PDF_VIDEO_BYTES
    ): Result<Triple<String, String, Long>> = withContext(Dispatchers.IO) {
        try {
            val (origName, reportedSize) = queryDisplayNameAndSize(uri)
            if (reportedSize > maxBytes) {
                return@withContext Result.failure(IllegalArgumentException("File exceeds 2.5 MB limit"))
            }
            val safeExt = extension.lowercase().trimStart('.')
            val targetFile = File(mediaDir, "${prefix}_${System.currentTimeMillis()}.$safeExt")
            var total = 0L
            val buffer = ByteArray(16 * 1024)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) {
                            targetFile.delete()
                            return@withContext Result.failure(IllegalArgumentException("File exceeds 2.5 MB limit"))
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext Result.failure(IllegalStateException("Could not open file"))

            Result.success(Triple(targetFile.absolutePath, origName, total))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteFileIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val f = File(path)
            if (f.exists() && f.canonicalPath.startsWith(mediaDir.canonicalPath)) {
                f.delete()
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val PREFS_NAME = "gurukul_css_storage"
        const val KEY_APP_DATA = "gurukul_css_app_v1"
        const val KEY_STUDENT_MOBILE = "gurukul_css_student_mobile_v1"
    }
}
