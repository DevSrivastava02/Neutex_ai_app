// Location: app/src/main/java/com/neutexai/app/utils/Extensions.kt

package com.neutexai.app.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.ln
import kotlin.math.pow

// Context Extensions
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Context.shareText(text: String, title: String = "Share") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(intent, title))
}

fun Context.shareImage(imageUri: Uri, message: String = "") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, imageUri)
        if (message.isNotEmpty()) {
            putExtra(Intent.EXTRA_TEXT, message)
        }
    }
    startActivity(Intent.createChooser(intent, "Share Image"))
}

fun Context.shareFile(fileUri: Uri, mimeType: String = "*/*", title: String = "Share File") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, fileUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(intent, title))
}

fun Context.openUrl(url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    } catch (e: Exception) {
        showToast("Unable to open URL")
    }
}

// Modifier Extensions
fun Modifier.clickableWithRipple(
    bounded: Boolean = true,
    onClick: () -> Unit
) = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = rememberRipple(bounded = bounded),
        onClick = onClick
    )
}

// String Extensions
fun String.truncate(maxLength: Int): String {
    return if (length <= maxLength) this else "${take(maxLength)}..."
}

fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isValidUrl(): Boolean {
    return android.util.Patterns.WEB_URL.matcher(this).matches()
}

fun String.removeHtmlTags(): String {
    return this.replace(Regex("<[^>]*>"), "")
}

fun String.toBase64(): String {
    return Base64.encodeToString(this.toByteArray(), Base64.DEFAULT)
}

fun String.fromBase64(): String {
    return try {
        String(Base64.decode(this, Base64.DEFAULT))
    } catch (e: Exception) {
        ""
    }
}

fun String.isValidPrompt(): Boolean {
    return this.trim().length >= 3 && this.trim().length <= 1000
}

fun String.isValidCode(): Boolean {
    return this.trim().isNotEmpty() && this.length <= 10000
}

fun String.isValidConversationTitle(): Boolean {
    return this.trim().length in 1..100
}

fun String.sanitizeFileName(): String {
    return this.replace(Regex("[^a-zA-Z0-9._-]"), "_")
}

fun String.capitalizeWords(): String {
    return this.split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }
}

// Bitmap Extensions (Required for ObjectDetectionViewModel)
fun Bitmap.toBase64(): String {
    val byteArrayOutputStream = ByteArrayOutputStream()
    this.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
    val byteArray = byteArrayOutputStream.toByteArray()
    return Base64.encodeToString(byteArray, Base64.DEFAULT)
}

fun Bitmap.toBase64WithPrefix(): String {
    return "data:image/jpeg;base64,${this.toBase64()}"
}

fun Bitmap.resize(maxWidth: Int, maxHeight: Int): Bitmap {
    val width = this.width
    val height = this.height

    val ratio = minOf(
        maxWidth.toFloat() / width,
        maxHeight.toFloat() / height
    )

    val newWidth = (width * ratio).toInt()
    val newHeight = (height * ratio).toInt()

    return Bitmap.createScaledBitmap(this, newWidth, newHeight, true)
}

// Date Extensions
fun Long.formatDate(): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(this))
}

fun Long.formatTime(): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date(this))
}

fun Long.formatDateShort(): String {
    val formatter = SimpleDateFormat("MMM dd", Locale.getDefault())
    return formatter.format(Date(this))
}

fun Long.formatDateTime(): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(this))
}

fun Long.formatExportFileName(): String {
    val formatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    return formatter.format(Date(this))
}

fun Long.formatRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this

    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        diff < 2592000_000 -> "${diff / 86400_000}d ago"
        else -> formatDateShort()
    }
}

fun Long.isToday(): Boolean {
    val today = Calendar.getInstance()
    val date = Calendar.getInstance().apply { timeInMillis = this@isToday }

    return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
}

fun Long.isYesterday(): Boolean {
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val date = Calendar.getInstance().apply { timeInMillis = this@isYesterday }

    return yesterday.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
}

// File and URI Extensions
fun Long.formatFileSize(): String {
    if (this <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (ln(this.toDouble()) / ln(1024.0)).toInt()
    return String.format("%.1f %s", this / 1024.0.pow(digitGroups.toDouble()), units[digitGroups])
}

fun Uri.getMimeType(context: Context): String? {
    return context.contentResolver.getType(this)
}

fun Uri.getFileName(context: Context): String? {
    return context.contentResolver.query(this, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        cursor.moveToFirst()
        cursor.getString(nameIndex)
    }
}

fun Uri.getFileSize(context: Context): Long {
    return context.contentResolver.query(this, null, null, null, null)?.use { cursor ->
        val sizeIndex = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
        cursor.moveToFirst()
        cursor.getLong(sizeIndex)
    } ?: 0L
}

// Resource Pattern Extensions
inline fun <T> Resource<T>.onSuccess(action: (value: T?) -> Unit): Resource<T> {
    if (this is Resource.Success) action(data)
    return this
}

inline fun <T> Resource<T>.onError(action: (message: String?) -> Unit): Resource<T> {
    if (this is Resource.Error) action(message)
    return this
}

inline fun <T> Resource<T>.onLoading(action: () -> Unit): Resource<T> {
    if (this is Resource.Loading) action()
    return this
}

// Alternative version with null safety
inline fun <T> Resource<T>.onSuccessNotNull(action: (value: T) -> Unit): Resource<T> {
    if (this is Resource.Success && data != null) action(data)
    return this
}

// Utility Functions
fun formatCount(count: Long): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}

fun formatPercentage(value: Double, decimals: Int = 1): String {
    return String.format("%.${decimals}f%%", value * 100)
}

fun generateUniqueId(): String {
    return UUID.randomUUID().toString()
}

fun generateExportFileName(prefix: String, extension: String = "json"): String {
    val timestamp = System.currentTimeMillis().formatExportFileName()
    return "${prefix}_$timestamp.$extension"
}

inline fun <T> safeCall(action: () -> T): T? {
    return try {
        action()
    } catch (e: Exception) {
        null
    }
}

inline fun <T> safeCallWithDefault(default: T, action: () -> T): T {
    return try {
        action()
    } catch (e: Exception) {
        default
    }
}

// List Extensions
fun <T> List<T>.safeGet(index: Int): T? {
    return if (index in 0 until size) this[index] else null
}

fun <T> List<T>.isNotNullOrEmpty(): Boolean {
    return this.isNotEmpty()
}

// Collection Extensions for Chat History
fun <T> List<T>.chunked(size: Int, transform: (List<T>) -> List<T>): List<T> {
    return this.chunked(size).flatMap(transform)
}

fun List<String>.toSearchableString(): String {
    return this.joinToString(" ").lowercase()
}

// Validation Extensions
fun String.isValidJsonString(): Boolean {
    return try {
        org.json.JSONObject(this)
        true
    } catch (e: Exception) {
        try {
            org.json.JSONArray(this)
            true
        } catch (e: Exception) {
            false
        }
    }
}

fun ByteArray.isValidImageData(): Boolean {
    return this.isNotEmpty() && (
            this.size >= 2 &&
                    ((this[0] == 0xFF.toByte() && this[1] == 0xD8.toByte()) || // JPEG
                            (this[0] == 0x89.toByte() && this[1] == 0x50.toByte()))    // PNG
            )
}