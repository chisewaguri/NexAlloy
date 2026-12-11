package io.github.nexalloy.morphe.tiktok.sticker

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch
import java.io.File
import java.io.IOException
import java.lang.reflect.Field
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

private const val SAVE_BUTTON_TAG = "nexalloy_tiktok_save_sticker_button"
private const val URL_MODEL_CLASS = "com.ss.android.ugc.aweme.base.model.UrlModel"

private val stickerExecutor = Executors.newSingleThreadExecutor { task ->
    Thread(task, "NexAlloy-TikTok-StickerSave").apply { isDaemon = true }
}

private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

internal data class StickerMediaType(
    val extension: String,
    val mimeType: String,
)

internal fun detectStickerMediaType(bytes: ByteArray, contentType: String?, url: String): StickerMediaType {
    if (bytes.size >= 12 &&
        bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
        bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte() &&
        bytes[8] == 'W'.code.toByte() && bytes[9] == 'E'.code.toByte() &&
        bytes[10] == 'B'.code.toByte() && bytes[11] == 'P'.code.toByte()
    ) {
        return StickerMediaType("webp", "image/webp")
    }
    if (bytes.size >= 4 &&
        bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
        bytes[2] == 'F'.code.toByte() && bytes[3] == '8'.code.toByte()
    ) {
        return StickerMediaType("gif", "image/gif")
    }
    if (bytes.size >= 8 &&
        bytes[0] == 0x89.toByte() && bytes[1] == 'P'.code.toByte() &&
        bytes[2] == 'N'.code.toByte() && bytes[3] == 'G'.code.toByte()
    ) {
        return StickerMediaType("png", "image/png")
    }
    if (bytes.size >= 3 &&
        bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()
    ) {
        return StickerMediaType("jpg", "image/jpeg")
    }
    if (bytes.size >= 12 &&
        bytes[4] == 'f'.code.toByte() && bytes[5] == 't'.code.toByte() &&
        bytes[6] == 'y'.code.toByte() && bytes[7] == 'p'.code.toByte()
    ) {
        val brand = String(bytes, 8, 4, Charsets.US_ASCII).lowercase(Locale.US)
        return when {
            brand.startsWith("hei") || brand == "mif1" || brand == "msf1" ->
                StickerMediaType("heic", "image/heic")
            brand == "avif" || brand == "avis" ->
                StickerMediaType("avif", "image/avif")
            else ->
                StickerMediaType("mp4", "video/mp4")
        }
    }
    val ct = contentType?.substringBefore(';')?.trim()?.lowercase(Locale.US).orEmpty()
    when (ct) {
        "image/webp" -> return StickerMediaType("webp", "image/webp")
        "image/gif" -> return StickerMediaType("gif", "image/gif")
        "image/png" -> return StickerMediaType("png", "image/png")
        "image/jpeg", "image/jpg" -> return StickerMediaType("jpg", "image/jpeg")
        "image/heic", "image/heif" -> return StickerMediaType("heic", "image/heic")
        "image/avif" -> return StickerMediaType("avif", "image/avif")
        "video/mp4" -> return StickerMediaType("mp4", "video/mp4")
    }
    val lowerUrl = url.substringBefore('?').lowercase(Locale.US)
    return when {
        lowerUrl.endsWith(".webp") -> StickerMediaType("webp", "image/webp")
        lowerUrl.endsWith(".gif") -> StickerMediaType("gif", "image/gif")
        lowerUrl.endsWith(".png") -> StickerMediaType("png", "image/png")
        lowerUrl.endsWith(".jpg") || lowerUrl.endsWith(".jpeg") -> StickerMediaType("jpg", "image/jpeg")
        lowerUrl.endsWith(".heic") -> StickerMediaType("heic", "image/heic")
        lowerUrl.endsWith(".mp4") -> StickerMediaType("mp4", "video/mp4")
        else -> StickerMediaType("webp", "image/webp")
    }
}

internal fun sanitizeStickerName(raw: String?): String {
    val cleaned = raw.orEmpty()
        .substringAfterLast('/')
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
        .trim('_')
        .take(48)
    return cleaned.ifEmpty { "sticker" }
}

private fun downloadFirstWorkingUrl(urls: List<String>): Triple<ByteArray, String?, String> {
    var lastError: Exception? = null
    for (candidate in urls) {
        if (candidate.isBlank() || !candidate.startsWith("http")) continue
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(candidate).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "*/*")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                lastError = IOException("HTTP $code")
                continue
            }
            val bytes = connection.inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) {
                lastError = IOException("Empty sticker response")
                continue
            }
            return Triple(bytes, connection.contentType, candidate)
        } catch (error: Exception) {
            lastError = error
        } finally {
            connection?.disconnect()
        }
    }
    throw lastError ?: IOException("No downloadable sticker URL found")
}

private fun saveStickerToDownloads(
    context: Context,
    urls: List<String>,
    hintName: String?,
) {
    val appContext = context.applicationContext
    val candidates = urls.filter { it.isNotBlank() && it.startsWith("http") }.distinct()
    if (candidates.isEmpty()) {
        showToast(appContext, "No sticker URL available")
        return
    }
    stickerExecutor.execute {
        try {
            val (bytes, contentType, resolvedUrl) = downloadFirstWorkingUrl(candidates)
            val mediaType = detectStickerMediaType(bytes, contentType, resolvedUrl)
            val fileName = "tiktok_${sanitizeStickerName(hintName)}_${System.currentTimeMillis()}.${mediaType.extension}"
            writeBytesToDownloadsTikTok(appContext, fileName, mediaType.mimeType, bytes)
            showToast(appContext, "Saved sticker to Downloads/TikTok")
        } catch (_: Exception) {
            showToast(appContext, "Failed to save sticker")
        }
    }
}

private fun writeBytesToDownloadsTikTok(
    context: Context,
    fileName: String,
    mimeType: String,
    bytes: ByteArray,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/TikTok")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Failed to create Downloads/TikTok entry")
        try {
            resolver.openOutputStream(uri)?.use { it.write(bytes) }
                ?: throw IOException("Failed to open Downloads/TikTok stream")
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    } else {
        @Suppress("DEPRECATION")
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "TikTok",
        )
        if (!dir.exists() && !dir.mkdirs()) {
            throw IOException("Failed to create ${dir.absolutePath}")
        }
        val target = File(dir, fileName)
        target.writeBytes(bytes)
        MediaScannerConnection.scanFile(context, arrayOf(target.absolutePath), arrayOf(mimeType), null)
    }
}

private fun showToast(context: Context, message: String) {
    mainHandler.post {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}

private fun findFieldByTypeName(clazz: Class<*>, typeName: String): Field? {
    var current: Class<*>? = clazz
    while (current != null && current != Any::class.java) {
        current.declaredFields.firstOrNull { it.type.name == typeName }?.let { field ->
            field.isAccessible = true
            return field
        }
        current = current.superclass
    }
    return null
}

private fun dp(context: Context, value: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), context.resources.displayMetrics).toInt()

private fun ensureSaveButton(sheet: LinearLayout, urls: List<String>, hintName: String?) {
    val existing = sheet.findViewWithTag<TextView>(SAVE_BUTTON_TAG)
    val button = existing ?: TextView(sheet.context).apply {
        tag = SAVE_BUTTON_TAG
        text = "Save to Downloads/TikTok"
        gravity = Gravity.CENTER
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Color.WHITE)
        val vertical = dp(context, 12)
        val horizontal = dp(context, 16)
        setPadding(horizontal, vertical, horizontal, vertical)
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#FE2C55"))
            cornerRadius = dp(context, 8).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            val side = dp(context, 16)
            setMargins(side, dp(context, 8), side, dp(context, 12))
        }
        sheet.addView(this)
    }
    button.setOnClickListener {
        saveStickerToDownloads(sheet.context, urls, hintName)
    }
}

val SaveStickersToDownloads = patch(
    name = "Save stickers to Downloads",
    description = "Adds a Save to Downloads/TikTok button on sticker sheets and long-press saving for DM stickers.",
) {
    val getUrlList = StickerUrlModelGetUrlListFingerprint.method
    val getUri = StickerUrlModelGetUriFingerprint.method
    var urlModelField: Field? = null

    StickerDetailSheetBindFingerprint.memberOrNull?.hookMethod {
        after { param ->
            val sheet = param.thisObject as? LinearLayout ?: return@after
            val model = param.args.firstOrNull() ?: return@after
            val field = urlModelField ?: findFieldByTypeName(model.javaClass, URL_MODEL_CLASS)?.also {
                urlModelField = it
            } ?: return@after
            val urlModel = field.get(model) ?: return@after
            @Suppress("UNCHECKED_CAST")
            val urls = (getUrlList.invoke(urlModel) as? List<String>).orEmpty()
            if (urls.isEmpty()) return@after
            val uri = getUri.invoke(urlModel) as? String
            ensureSaveButton(sheet, urls, uri)
        }
    }

    var imageComponentField: Field? = null
    var imageUrlsField: Field? = null
    var imageIdField: Field? = null

    ::dmStickerClickMethods.dexMethodList.forEach { method ->
        method.hookMethod {
            before { param ->
                val view = param.args.getOrNull(0) as? View ?: return@before
                val template = param.args.getOrNull(3) ?: return@before
                val icField = imageComponentField ?: template.javaClass.getDeclaredField("imageComponent").apply {
                    isAccessible = true
                    imageComponentField = this
                }
                val imageComponent = icField.get(template) ?: return@before
                val uField = imageUrlsField ?: imageComponent.javaClass.getDeclaredField("urls").apply {
                    isAccessible = true
                    imageUrlsField = this
                }
                val iField = imageIdField ?: imageComponent.javaClass.getDeclaredField("id").apply {
                    isAccessible = true
                    imageIdField = this
                }
                @Suppress("UNCHECKED_CAST")
                val urls = (uField.get(imageComponent) as? List<String>).orEmpty()
                if (urls.isEmpty()) return@before
                val id = iField.get(imageComponent) as? String
                view.setOnLongClickListener {
                    saveStickerToDownloads(view.context, urls, id)
                    true
                }
            }
        }
    }
}
