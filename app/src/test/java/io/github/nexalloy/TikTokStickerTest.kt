package io.github.nexalloy

import io.github.nexalloy.morphe.tiktok.sticker.detectStickerMediaType
import io.github.nexalloy.morphe.tiktok.sticker.sanitizeStickerName
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TikTokStickerTest {
    @Test
    fun detectsStickerMediaTypesFromMagicBytesAndHeaders() {
        val webp = "RIFF\u0000\u0000\u0000\u0000WEBP".toByteArray(Charsets.ISO_8859_1)
        assertEquals("webp", detectStickerMediaType(webp, null, "https://cdn.example/x").extension)
        assertEquals("image/webp", detectStickerMediaType(webp, null, "https://cdn.example/x").mimeType)

        val gif = "GIF89a\u0001\u0000".toByteArray(Charsets.ISO_8859_1)
        assertEquals("gif", detectStickerMediaType(gif, null, "https://cdn.example/x").extension)
        assertEquals("image/gif", detectStickerMediaType(gif, null, "https://cdn.example/x").mimeType)

        val png = byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte(), 0, 0, 0, 0)
        assertEquals("png", detectStickerMediaType(png, null, "https://cdn.example/x").extension)

        val heic = byteArrayOf(0, 0, 0, 24, 'f'.code.toByte(), 't'.code.toByte(), 'y'.code.toByte(), 'p'.code.toByte(), 'h'.code.toByte(), 'e'.code.toByte(), 'i'.code.toByte(), 'c'.code.toByte())
        assertEquals("heic", detectStickerMediaType(heic, null, "https://cdn.example/x").extension)

        val unknown = byteArrayOf(1, 2, 3, 4)
        assertEquals("png", detectStickerMediaType(unknown, "image/png; charset=binary", "https://cdn.example/x").extension)
        assertEquals("gif", detectStickerMediaType(unknown, null, "https://cdn.example/a.gif?x=1").extension)
    }

    @Test
    fun sanitizesStickerFileNames() {
        assertEquals("abc_123", sanitizeStickerName("tos-maliva/abc 123"))
        assertEquals("sticker", sanitizeStickerName("///"))
        assertEquals("sticker", sanitizeStickerName(null))
    }
}
