package com.music.echo.ui.screens.wrapped

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import echo.music.iad1tya.R
import echo.music.iad1tya.db.entities.Song
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val Song?.artistsText: String
  get() = this?.artists?.joinToString(", ") { it.name }?.ifBlank { null } ?: "Various Artists"

enum class WrappedPosterTheme(
  val displayName: String,
  val composeBg: Color,
  val composeBg2: Color,
  val composeAccent: Color,
  val composeHeadline: Color,
  val composeSecondary: Color,
) {
  VIOLET_MINT(
    "Neon Violet",
    Color(0xFF2810C0),
    Color(0xFF8B5CF6),
    Color(0xFF00F5D4),
    Color.White,
    Color(0xFFD8CCFF),
  ),
  OBSIDIAN(
    "Obsidian",
    Color(0xFF0D0D10),
    Color(0xFF3F3F46),
    Color(0xFFC6F432),
    Color.White,
    Color(0xFFA1A1AA),
  ),
  FIRE_RED(
    "Crimson Gold",
    Color(0xFFB3122E),
    Color(0xFFF97316),
    Color(0xFFFFDF00),
    Color.White,
    Color(0xFFFFD0D6),
  ),
  COBALT_BLUE(
    "Electric Cobalt",
    Color(0xFF1B2F7A),
    Color(0xFF0EA5E9),
    Color(0xFF7DD3FC),
    Color.White,
    Color(0xFFC7D7FB),
  ),
  SUNSET_ORANGE(
    "Sunset",
    Color(0xFFC2410C),
    Color(0xFFF59E0B),
    Color(0xFFFFF4D6),
    Color.White,
    Color(0xFFFFD9B8),
  ),
  BUBBLEGUM(
    "Bubblegum",
    Color(0xFFD0246F),
    Color(0xFFF472B6),
    Color(0xFFFFF0A3),
    Color.White,
    Color(0xFFFFD6E8),
  ),
  FOREST(
    "Forest",
    Color(0xFF053D2F),
    Color(0xFF10B981),
    Color(0xFFD9F99D),
    Color.White,
    Color(0xFFB4E6D2),
  ),
  PAPER(
    "Paper",
    Color(0xFFF3EEE4),
    Color(0xFFE4D6BE),
    Color(0xFFE4572E),
    Color(0xFF15120F),
    Color(0xFF5E5850),
  ),
}

object WrappedShareHelper {

  private const val INSTAGRAM_PACKAGE = "com.instagram.android"

  private fun Color.hex(): String = String.format("#%06X", 0xFFFFFF and toArgb())

  private fun cacheUri(context: Context, bitmap: Bitmap, name: String): Uri {
    val dir = File(context.cacheDir, "images").apply { mkdirs() }
    val file = File(dir, "${name}_${UUID.randomUUID()}.png")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    return FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", file)
  }

  suspend fun saveToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean =
    withContext(Dispatchers.IO) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext false
      runCatching {
          val resolver = context.contentResolver
          val values =
            ContentValues().apply {
              put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
              put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
              put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/Vibentra",
              )
              put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
          val uri =
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
              ?: error("MediaStore refused the image")
          resolver.openOutputStream(uri)?.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
          } ?: error("No output stream")
          values.clear()
          values.put(MediaStore.MediaColumns.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
          true
        }
        .getOrDefault(false)
    }

  suspend fun shareToInstagramStory(
    context: Context,
    card: Bitmap,
    topColor: Color,
    bottomColor: Color,
  ): Boolean {
    val uri =
      withContext(Dispatchers.IO) {
        cacheUri(context, roundCorners(card, card.width * 0.045f), "echo_wrapped_sticker")
      }
    val intent =
      Intent("com.instagram.share.ADD_TO_STORY").apply {
        setPackage(INSTAGRAM_PACKAGE)
        type = "image/png"
        putExtra("interactive_asset_uri", uri)
        putExtra("top_background_color", topColor.hex())
        putExtra("bottom_background_color", bottomColor.hex())
        putExtra("source_application", context.packageName)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.grantUriPermission(INSTAGRAM_PACKAGE, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
      context.startActivity(intent)
      true
    } catch (_: ActivityNotFoundException) {
      false
    } catch (_: SecurityException) {
      false
    }
  }

  suspend fun shareImage(context: Context, bitmap: Bitmap, data: WrappedData) {
    shareImage(
      context = context,
      bitmap = bitmap,
      fileName = "echo_wrapped_${data.yearLabel}",
      caption =
        "My ${data.yearLabel} Wrapped on Vibentra\n" +
          "Top song: ${data.topSong?.title ?: "-"}\n" +
          "Top artist: ${data.topArtist?.title ?: "-"}",
    )
  }

  suspend fun shareImage(
    context: Context,
    bitmap: Bitmap,
    fileName: String,
    caption: String,
  ) {
    val uri = withContext(Dispatchers.IO) { cacheUri(context, bitmap, fileName) }
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, caption)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(
      Intent.createChooser(intent, "Share Vibentra Wrapped").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
  }

  private fun roundCorners(source: Bitmap, radius: Float): Bitmap {
    val out = createBitmap(source.width, source.height)
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
      }
    Canvas(out)
      .drawRoundRect(
        RectF(0f, 0f, source.width.toFloat(), source.height.toFloat()),
        radius,
        radius,
        paint,
      )
    return out
  }

  private fun Paint.truncateText(text: String, maxWidth: Float): String {
    if (measureText(text) <= maxWidth) return text
    var end = text.length
    while (end > 1 && measureText(text.substring(0, end) + "…") > maxWidth) {
      end--
    }
    return text.substring(0, end) + "…"
  }

  suspend fun shareBirthdayCard(
    context: Context,
    senderName: String,
    songThumbnailUrl: String? = null,
  ) = withContext(Dispatchers.IO) {
    val width = 1080
    val height = 1920
    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)

    canvas.drawRect(
      0f,
      0f,
      width.toFloat(),
      height.toFloat(),
      Paint().apply {
        isAntiAlias = true
        color = 0xFF0B0B12.toInt()
      },
    )
    canvas.drawCircle(
      width * 0.5f,
      height * 0.18f,
      width * 0.85f,
      Paint().apply {
        isAntiAlias = true
        shader = android.graphics.RadialGradient(
          width * 0.5f,
          height * 0.18f,
          width * 0.85f,
          intArrayOf(0x665A4AE3, 0x000B0B12),
          null,
          Shader.TileMode.CLAMP,
        )
      },
    )
    canvas.drawCircle(
      width * 0.5f,
      height * 0.82f,
      width * 0.8f,
      Paint().apply {
        isAntiAlias = true
        shader = android.graphics.RadialGradient(
          width * 0.5f,
          height * 0.82f,
          width * 0.8f,
          intArrayOf(0x44F4D078, 0x000B0B12),
          null,
          Shader.TileMode.CLAMP,
        )
      },
    )

    val headerPaint = Paint().apply {
      isAntiAlias = true
      color = 0xFFB8ACFF.toInt()
      textSize = 38f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("Founder's Birthday Celebration", width / 2f, 180f, headerPaint)

    canvas.save()
    canvas.rotate(-2.2f, width / 2f, 820f)
    val cardRect = RectF(110f, 280f, width - 110f, 1320f)
    val cardPath = android.graphics.Path().apply {
      val radii = floatArrayOf(180f, 180f, 44f, 44f, 44f, 44f, 44f, 44f)
      addRoundRect(cardRect, radii, android.graphics.Path.Direction.CW)
    }
    val cardPaint = Paint().apply {
      isAntiAlias = true
      shader = android.graphics.LinearGradient(
        cardRect.left,
        cardRect.top,
        cardRect.right,
        cardRect.bottom,
        intArrayOf(0xFFF4D078.toInt(), 0xFF9EEFD0.toInt(), 0xFF5A4AE3.toInt(), 0xFF4232B8.toInt()),
        floatArrayOf(0f, 0.28f, 0.65f, 1f),
        Shader.TileMode.CLAMP,
      )
    }
    canvas.drawPath(cardPath, cardPaint)

    canvas.save()
    canvas.clipPath(cardPath)
    val stubLeft = cardRect.right - 120f
    canvas.drawRect(
      stubLeft,
      cardRect.top,
      cardRect.right,
      cardRect.bottom,
      Paint().apply {
        isAntiAlias = true
        color = 0x28FFFFFF
      },
    )
    val stubTextPaint = Paint().apply {
      isAntiAlias = true
      color = 0xFF0E0E14.toInt()
      textSize = 22f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("BIRTHDAY", stubLeft + 60f, cardRect.top + 120f, stubTextPaint)
    canvas.drawText("EDITION", stubLeft + 60f, cardRect.top + 150f, stubTextPaint)
    canvas.drawText("VIBENTRA", stubLeft + 60f, cardRect.centerY(), stubTextPaint)
    canvas.drawText("#01", stubLeft + 60f, cardRect.bottom - 70f, stubTextPaint)

    var artBitmap: Bitmap? = null
    if (!songThumbnailUrl.isNullOrBlank()) {
      try {
        val req = ImageRequest.Builder(context)
          .data(songThumbnailUrl)
          .size(400, 400)
          .allowHardware(false)
          .build()
        val result = context.imageLoader.execute(req)
        if (result is SuccessResult) {
          artBitmap = result.image.toBitmap()
        }
      } catch (_: Exception) {}
    }

    val centerX = (cardRect.left + stubLeft) / 2f
    val circleCenterY = cardRect.top + 320f
    val circleRadius = 155f
    if (artBitmap != null) {
      val artRect = RectF(
        centerX - circleRadius,
        circleCenterY - circleRadius,
        centerX + circleRadius,
        circleCenterY + circleRadius,
      )
      val rounded = roundCorners(artBitmap, circleRadius)
      canvas.drawBitmap(rounded, null, artRect, Paint(Paint.ANTI_ALIAS_FLAG))
    } else {
      canvas.drawCircle(
        centerX,
        circleCenterY,
        circleRadius,
        Paint().apply {
          isAntiAlias = true
          color = 0x33000000
        },
      )
      try {
        val logoDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_launcher_nobg)
        if (logoDrawable != null) {
          val logoSize = 180
          val l = (centerX - logoSize / 2f).toInt()
          val t = (circleCenterY - logoSize / 2f).toInt()
          logoDrawable.setBounds(l, t, l + logoSize, t + logoSize)
          logoDrawable.setTint(0xFFFFFFFF.toInt())
          logoDrawable.draw(canvas)
        }
      } catch (_: Exception) {}
    }
    canvas.drawCircle(
      centerX,
      circleCenterY,
      circleRadius,
      Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = 0xAAFFFFFF.toInt()
      },
    )

    val cardLeft = cardRect.left + 54f
    val cardTextMaxW = stubLeft - cardLeft - 32f
    val bdayLabelPaint = Paint().apply {
      isAntiAlias = true
      color = 0xDDFFFFFF.toInt()
      textSize = 28f
      letterSpacing = 0.14f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("HAPPY BIRTHDAY", cardLeft, cardRect.bottom - 350f, bdayLabelPaint)

    val devNamePaint = Paint().apply {
      isAntiAlias = true
      color = 0xFFFFFFFF.toInt()
      textSize = 72f
      letterSpacing = -0.02f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(devNamePaint.truncateText("SRIVATSAN R", cardTextMaxW), cardLeft, cardRect.bottom - 260f, devNamePaint)

    canvas.drawLine(
      cardLeft,
      cardRect.bottom - 220f,
      stubLeft - 42f,
      cardRect.bottom - 220f,
      Paint().apply {
        isAntiAlias = true
        strokeWidth = 2.5f
        color = 0x88FFFFFF.toInt()
      },
    )

    val subLabelPaint = Paint().apply {
      isAntiAlias = true
      color = 0xCCFFFFFF.toInt()
      textSize = 20f
      letterSpacing = 0.08f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subValPaint = Paint().apply {
      isAntiAlias = true
      color = 0xFFFFFFFF.toInt()
      textSize = 30f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("CREATOR OF", cardLeft, cardRect.bottom - 165f, subLabelPaint)
    canvas.drawText("VIBENTRA", cardLeft, cardRect.bottom - 125f, subValPaint)

    canvas.drawText("ANTHEM", cardLeft + 270f, cardRect.bottom - 165f, subLabelPaint)
    canvas.drawText("Sahana", cardLeft + 270f, cardRect.bottom - 125f, subValPaint)

    canvas.restore()
    canvas.restore()

    val cleanSender = senderName.trim().ifEmpty { "a Vibentra Listener" }
    val wishesPaint = Paint().apply {
      isAntiAlias = true
      color = 0xFF9EEFD0.toInt()
      textSize = 48f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("Wishes from $cleanSender", width / 2f, 1520f, wishesPaint)

    val wishSubPaint = Paint().apply {
      isAntiAlias = true
      color = 0xCCFFFFFF.toInt()
      textSize = 26f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    canvas.drawText("Celebrating another year of music & code", width / 2f, 1580f, wishSubPaint)

    val footerPaint = Paint().apply {
      isAntiAlias = true
      color = 0x99B8ACFF.toInt()
      textSize = 24f
      textAlign = Paint.Align.CENTER
      letterSpacing = 0.14f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("VIBENTRA • HAPPY BIRTHDAY SRIVATSAN R", width / 2f, 1780f, footerPaint)

    try {
      val cachePath = File(context.cacheDir, "images").apply { mkdirs() }
      val imageFile = File(cachePath, "Vibentra_Birthday_${System.currentTimeMillis()}.png")
      FileOutputStream(imageFile).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", imageFile)

      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(
          Intent.EXTRA_TEXT,
          "Happy Birthday SRIVATSAN R! 🎉🎂\nWishes from $cleanSender — celebrating Vibentra's creator with \"Sahana\" by Arra Aria, Khayal & Siri Xander! 🎵",
        )
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      val chooser = Intent.createChooser(intent, "Share Birthday Card").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
