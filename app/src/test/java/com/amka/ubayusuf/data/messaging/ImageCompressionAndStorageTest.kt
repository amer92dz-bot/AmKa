package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ImageCompressionAndStorageTest {

  private fun buildNoisyPngBytes(width: Int, height: Int): ByteArray {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width * height)
    var seed = 0x1234567
    for (i in pixels.indices) {
      seed = seed * 1664525 + 1013904223
      val r = (seed ushr 16) and 0xFF
      val g = (seed ushr 8) and 0xFF
      val b = seed and 0xFF
      pixels[i] = Color.rgb(r, g, b)
    }
    bmp.setPixels(pixels, 0, width, 0, 0, width, height)
    return ByteArrayOutputStream().use { baos ->
      bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
      bmp.recycle()
      baos.toByteArray()
    }
  }

  @Test
  fun `computeInSampleSize targets max dimension cleanly`() {
    assertEquals(1, ImageAttachmentCompressor.computeInSampleSize(1200, 900, 2048))
    assertEquals(1, ImageAttachmentCompressor.computeInSampleSize(3000, 2000, 2048))
    assertEquals(2, ImageAttachmentCompressor.computeInSampleSize(4096, 3000, 2048))
    assertEquals(4, ImageAttachmentCompressor.computeInSampleSize(8192, 6000, 2048))
  }

  @Test
  fun `large picked image is downscaled to at most 2048px and compressed to JPEG when smaller`() {
    val rawPng = buildNoisyPngBytes(3000, 2000)
    assertTrue("Expected noisy 3000x2000 PNG to be large (> 1 MB)", rawPng.size > 1_000_000)

    val result =
      ImageAttachmentCompressor.compressPickedImageIfBeneficial(
        rawBytes = rawPng,
        originalMimeType = "image/png",
        originalFileName = "family_photo.png",
      )

    assertTrue(result.wasCompressed)
    assertEquals("image/jpeg", result.mimeType)
    assertEquals("family_photo.jpg", result.fileName)
    assertTrue(result.bytes.size < rawPng.size)

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(result.bytes, 0, result.bytes.size, bounds)
    assertTrue(
      "Expected longest side <= 2048, got ${bounds.outWidth}x${bounds.outHeight}",
      maxOf(bounds.outWidth, bounds.outHeight) <= ImageAttachmentCompressor.MAX_DIMENSION_PX,
    )
    assertEquals(2048, maxOf(bounds.outWidth, bounds.outHeight))
  }

  @Test
  fun `keeps original bytes, mimeType, and filename when compressed output is not smaller`() {
    val bmp = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    bmp.setPixel(0, 0, Color.BLACK)
    val tinyPng =
      ByteArrayOutputStream().use { baos ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
        bmp.recycle()
        baos.toByteArray()
      }

    val result =
      ImageAttachmentCompressor.compressPickedImageIfBeneficial(
        rawBytes = tinyPng,
        originalMimeType = "image/png",
        originalFileName = "tiny_icon.png",
      )

    assertFalse(result.wasCompressed)
    assertEquals("image/png", result.mimeType)
    assertEquals("tiny_icon.png", result.fileName)
    assertArrayEquals(tinyPng, result.bytes)
  }

  @Test
  fun `documents up to 12MB are never re-encoded and documents above 12MB return TooLarge`() =
    runBlocking<Unit> {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val storage = LocalAttachmentStorage(context)

      // 1. A binary PNG picked as a document (expectImage = false) must keep exact bytes & PNG header
      val rawPng = buildNoisyPngBytes(400, 300)
      val docImageFile = File(context.cacheDir, "diagram_${System.nanoTime()}.png").apply {
        writeBytes(rawPng)
      }
      val docImgOutcome = storage.readFromContentUri(Uri.fromFile(docImageFile), expectImage = false)
      assertTrue(docImgOutcome is AttachmentReadOutcome.Success)
      val loadedImgAsDoc = (docImgOutcome as AttachmentReadOutcome.Success).file
      assertEquals(rawPng.size.toLong(), loadedImgAsDoc.sizeBytes)
      assertArrayEquals(rawPng, loadedImgAsDoc.bytes)
      // Verify PNG magic header (89 50 4E 47) is untouched — never re-encoded to JPEG
      assertEquals(0x89.toByte(), loadedImgAsDoc.bytes[0])
      assertEquals(0x50.toByte(), loadedImgAsDoc.bytes[1])
      docImageFile.delete()

      // 2. Exact 12_000_000-byte document succeeds with exact bytes intact
      val exactLimitBytes = ByteArray(AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt()) { i -> (i and 0xFF).toByte() }
      val exactDocFile = File(context.cacheDir, "report_${System.nanoTime()}.pdf").apply {
        writeBytes(exactLimitBytes)
      }
      val exactOutcome = storage.readFromContentUri(Uri.fromFile(exactDocFile), expectImage = false)
      assertTrue(exactOutcome is AttachmentReadOutcome.Success)
      val loadedDoc = (exactOutcome as AttachmentReadOutcome.Success).file
      assertEquals(AttachmentCodec.MAX_ATTACHMENT_BYTES, loadedDoc.sizeBytes)
      assertArrayEquals(exactLimitBytes, loadedDoc.bytes)
      exactDocFile.delete()

      // 3. 12_000_001-byte document is rejected with TooLarge
      val overLimitBytes = ByteArray(AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() + 1) { 0x42 }
      val overDocFile = File(context.cacheDir, "oversize_${System.nanoTime()}.pdf").apply {
        writeBytes(overLimitBytes)
      }
      val overOutcome = storage.readFromContentUri(Uri.fromFile(overDocFile), expectImage = false)
      assertEquals(AttachmentReadOutcome.TooLarge, overOutcome)
      overDocFile.delete()
    }

  @Test
  fun `picked image over 12MB raw compresses under 12MB and succeeds`() =
    runBlocking<Unit> {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val storage = LocalAttachmentStorage(context)

      val hugeRawPng = buildNoisyPngBytes(2400, 2000)
      assertTrue("Expected >12MB raw PNG for test, got ${hugeRawPng.size}", hugeRawPng.size > AttachmentCodec.MAX_ATTACHMENT_BYTES)

      val imageFile = File(context.cacheDir, "camera_${System.nanoTime()}.png").apply {
        writeBytes(hugeRawPng)
      }
      val outcome = storage.readFromContentUri(Uri.fromFile(imageFile), expectImage = true)
      assertTrue(outcome is AttachmentReadOutcome.Success)
      val loaded = (outcome as AttachmentReadOutcome.Success).file
      assertEquals("image/jpeg", loaded.mimeType)
      assertTrue(loaded.fileName.endsWith(".jpg"))
      assertTrue(loaded.sizeBytes <= AttachmentCodec.MAX_ATTACHMENT_BYTES)
      imageFile.delete()
    }
}
