package com.music.echo.ui.screens.wrapped

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.createBitmap
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import echo.music.iad1tya.R
import echo.music.iad1tya.db.entities.Song
import echo.music.iad1tya.utils.ComposeToImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Song?.artistsText: String
  get() = this?.artists?.joinToString(", ") { it.name } ?: "Various Artists"

/**
 * Authentic Spotify Wrapped colorway themes for recap posters.
 */
enum class WrappedPosterTheme(
  val displayName: String,
  val composeBg: Color,
  val composeAccent: Color,
  val composeHeadline: Color,
  val composeSecondary: Color,
  val bgInt: Int,
  val headlineInt: Int,
  val accentInt: Int,
  val secondaryInt: Int
) {
  VIOLET_MINT(
    displayName = "Neon Violet",
    composeBg = Color(0xFF2810C0),
    composeAccent = Color(0xFF00F5D4),
    composeHeadline = Color(0xFFFFFFFF),
    composeSecondary = Color(0xFFD8B4FE),
    bgInt = 0xFF2810C0.toInt(),
    headlineInt = 0xFFFFFFFF.toInt(),
    accentInt = 0xFF00F5D4.toInt(),
    secondaryInt = 0xFFD8B4FE.toInt()
  ),
  OBSIDIAN_GREEN(
    displayName = "Vibentra Obsidian",
    composeBg = Color(0xFF0E0E15),
    composeAccent = Color(0xFF9EE6B8),
    composeHeadline = Color(0xFFFFFFFF),
    composeSecondary = Color(0xFFB4A7FF),
    bgInt = 0xFF0E0E15.toInt(),
    headlineInt = 0xFFFFFFFF.toInt(),
    accentInt = 0xFF9EE6B8.toInt(),
    secondaryInt = 0xFFB4A7FF.toInt()
  ),
  FIRE_RED(
    displayName = "Crimson Gold",
    composeBg = Color(0xFFC41E3A),
    composeAccent = Color(0xFFFFDF00),
    composeHeadline = Color(0xFFFFFFFF),
    composeSecondary = Color(0xFFFECACA),
    bgInt = 0xFFC41E3A.toInt(),
    headlineInt = 0xFFFFFFFF.toInt(),
    accentInt = 0xFFFFDF00.toInt(),
    secondaryInt = 0xFFFECACA.toInt()
  ),
  COBALT_BLUE(
    displayName = "Electric Cobalt",
    composeBg = Color(0xFF1E3A8A),
    composeAccent = Color(0xFF38BDF8),
    composeHeadline = Color(0xFFFFFFFF),
    composeSecondary = Color(0xFFBFDBFE),
    bgInt = 0xFF1E3A8A.toInt(),
    headlineInt = 0xFFFFFFFF.toInt(),
    accentInt = 0xFF38BDF8.toInt(),
    secondaryInt = 0xFFBFDBFE.toInt()
  ),
  SUNSET_ORANGE(
    displayName = "Sunset Tangerine",
    composeBg = Color(0xFFC2410C),
    composeAccent = Color(0xFFFFFBEB),
    composeHeadline = Color(0xFFFFFFFF),
    composeSecondary = Color(0xFFFED7AA),
    bgInt = 0xFFC2410C.toInt(),
    headlineInt = 0xFFFFFFFF.toInt(),
    accentInt = 0xFFFFFBEB.toInt(),
    secondaryInt = 0xFFFED7AA.toInt()
  )
}

object WrappedShareHelper {

  private fun Paint.truncate(text: String, maxWidth: Float): String {
    if (measureText(text) <= maxWidth) return text
    var len = text.length
    while (len > 0 && measureText(text.take(len) + "…") > maxWidth) {
      len--
    }
    return if (len > 0) text.take(len) + "…" else ""
  }

  private fun drawRoundedBitmap(
    canvas: Canvas,
    bitmap: Bitmap,
    rect: RectF,
    cornerRadius: Float
  ) {
    val scale = maxOf(rect.width() / bitmap.width.toFloat(), rect.height() / bitmap.height.toFloat())
    val scaledWidth = bitmap.width * scale
    val scaledHeight = bitmap.height * scale
    val dx = rect.left + (rect.width() - scaledWidth) / 2f
    val dy = rect.top + (rect.height() - scaledHeight) / 2f

    val matrix = Matrix().apply {
      setScale(scale, scale)
      postTranslate(dx, dy)
    }
    val shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
      setLocalMatrix(matrix)
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.shader = shader
      isFilterBitmap = true
    }
    canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)
  }

  suspend fun shareWrappedSummary(
    context: Context,
    data: WrappedData,
    posterTheme: WrappedPosterTheme = WrappedPosterTheme.VIOLET_MINT,
    isStoryFormat: Boolean = true
  ) = withContext(Dispatchers.IO) {
    val width = 1080
    val height = 1920

    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)

    // 1. Full-Bleed Saturated Spotify Poster Canvas (Zero bento boxes)
    val bgPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.bgInt
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // Margin Insets (Safe Story margins: 80px left/right, starts at Y=110px)
    val marginX = 80f
    val contentWidth = width - (marginX * 2f) // 920f
    val colWidth = 430f
    val colLeftX = marginX
    val colRightX = marginX + contentWidth - colWidth // 570f

    // Common Paints
    val headlinePaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val accentPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val secondaryPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.secondaryInt
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }

    val dividerPaint = Paint().apply {
      isAntiAlias = true
      strokeWidth = 1.5f
      color = 0x24FFFFFF.toInt()
    }

    // 2. Header: Echo Music Logo + Wordmark + 2026 WRAPPED
    try {
      val logoDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_launcher_nobg)
      if (logoDrawable != null) {
        val logoSize = 56
        val logoBmp = Bitmap.createBitmap(logoSize, logoSize, Bitmap.Config.ARGB_8888)
        val logoCanvas = Canvas(logoBmp)
        logoDrawable.setBounds(0, 0, logoSize, logoSize)
        logoDrawable.setTint(posterTheme.headlineInt)
        logoDrawable.draw(logoCanvas)
        canvas.drawBitmap(logoBmp, marginX, 115f, null)
      }
    } catch (_: Exception) {}

    val wordmarkPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 38f
      letterSpacing = -0.04f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("Vibentra", marginX + 70f, 156f, wordmarkPaint)

    val yearPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      textSize = 28f
      textAlign = Paint.Align.RIGHT
      letterSpacing = 0.14f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("${data.yearLabel} WRAPPED", width - marginX, 156f, yearPaint)

    // 3. Editorial Section Headline
    val tagPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      textSize = 22f
      letterSpacing = 0.18f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("YOUR YEAR IN SOUND", marginX, 230f, tagPaint)

    val titlePaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 54f
      letterSpacing = -0.04f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("MY TOP TRACKS & ARTISTS", marginX, 292f, titlePaint)

    // 4. Hero Split: Top Track (Left) & Top Artist (Right)
    val heroY = 340f
    val heroArtSize = 145f

    // Load artwork bitmaps (robust Coil loading with cache policy fallback)
    suspend fun loadArtworkBitmap(url: String?): Bitmap? {
      if (url.isNullOrBlank()) return null
      return try {
        val req = ImageRequest.Builder(context)
          .data(url)
          .size(400, 400)
          .allowHardware(false)
          .build()
        var result = context.imageLoader.execute(req)
        if (result is ErrorResult) {
          result = context.imageLoader.execute(
            req.newBuilder().networkCachePolicy(CachePolicy.READ_ONLY).build()
          )
        }
        if (result is SuccessResult) {
          result.image.toBitmap()
        } else null
      } catch (_: Exception) {
        null
      }
    }

    val trackBitmap = loadArtworkBitmap(data.topSong?.thumbnailUrl)
    val artistBitmap = loadArtworkBitmap(data.topArtist?.thumbnailUrl)

    val heroLabelPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      textSize = 19f
      letterSpacing = 0.12f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val heroTitlePaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 32f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val heroSubPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.secondaryInt
      textSize = 23f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }

    // Left Hero: Top Track
    val trackRect = RectF(colLeftX, heroY, colLeftX + heroArtSize, heroY + heroArtSize)
    if (trackBitmap != null) {
      drawRoundedBitmap(canvas, trackBitmap, trackRect, 14f)
    } else {
      val fallbackPaint = Paint().apply {
        isAntiAlias = true
        color = 0x22FFFFFF.toInt()
      }
      canvas.drawRoundRect(trackRect, 14f, 14f, fallbackPaint)
      try {
        val musicDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.music_note)
        if (musicDrawable != null) {
          val iconSize = 64
          val iconLeft = (trackRect.left + (heroArtSize - iconSize) / 2f).toInt()
          val iconTop = (trackRect.top + (heroArtSize - iconSize) / 2f).toInt()
          musicDrawable.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
          musicDrawable.setTint(posterTheme.headlineInt)
          musicDrawable.draw(canvas)
        }
      } catch (_: Exception) {}
    }

    val trackInfoX = colLeftX + heroArtSize + 20f
    val trackTextWidth = colWidth - heroArtSize - 20f
    canvas.drawText("TOP TRACK", trackInfoX, heroY + 28f, heroLabelPaint)
    val sTitle = heroTitlePaint.truncate(data.topSong?.title ?: "Various", trackTextWidth)
    canvas.drawText(sTitle, trackInfoX, heroY + 66f, heroTitlePaint)
    val sArtists = heroSubPaint.truncate(data.topSong?.artistsText ?: "Various Artists", trackTextWidth)
    canvas.drawText(sArtists, trackInfoX, heroY + 98f, heroSubPaint)
    val playCount = data.topSongStats?.songCountListened ?: 12
    canvas.drawText("Played $playCount times", trackInfoX, heroY + 126f, heroSubPaint)

    // Right Hero: Top Artist
    val artistRect = RectF(colRightX, heroY, colRightX + heroArtSize, heroY + heroArtSize)
    if (artistBitmap != null) {
      drawRoundedBitmap(canvas, artistBitmap, artistRect, 14f)
    } else {
      val fallbackPaint = Paint().apply {
        isAntiAlias = true
        color = 0x22FFFFFF.toInt()
      }
      canvas.drawRoundRect(artistRect, 14f, 14f, fallbackPaint)
      try {
        val personDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.person)
        if (personDrawable != null) {
          val iconSize = 64
          val iconLeft = (artistRect.left + (heroArtSize - iconSize) / 2f).toInt()
          val iconTop = (artistRect.top + (heroArtSize - iconSize) / 2f).toInt()
          personDrawable.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
          personDrawable.setTint(posterTheme.headlineInt)
          personDrawable.draw(canvas)
        }
      } catch (_: Exception) {}
    }

    val artistInfoX = colRightX + heroArtSize + 20f
    val artistTextWidth = colWidth - heroArtSize - 20f
    canvas.drawText("TOP ARTIST", artistInfoX, heroY + 28f, heroLabelPaint)
    val aTitle = heroTitlePaint.truncate(data.topArtist?.title ?: "Various", artistTextWidth)
    canvas.drawText(aTitle, artistInfoX, heroY + 66f, heroTitlePaint)
    canvas.drawText("#1 In Heavy Rotation", artistInfoX, heroY + 98f, heroSubPaint)
    canvas.drawText("${data.uniqueArtistsCount} artists explored", artistInfoX, heroY + 126f, heroSubPaint)

    // Divider Line
    canvas.drawLine(marginX, 505f, width - marginX, 505f, dividerPaint)

    // 5. Two-Column Countdown: Top 5 Songs (Left) & Top 5 Artists (Right)
    val colHeaderPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      textSize = 24f
      letterSpacing = 0.16f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("MY TOP SONGS", colLeftX, 555f, colHeaderPaint)
    canvas.drawText("MY TOP ARTISTS", colRightX, 555f, colHeaderPaint)

    val rowStartOY = 620f
    val rowStep = 115f
    val colContentWidth = colWidth - 55f

    val rank01Paint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      textSize = 34f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val rankOtherPaint = Paint().apply {
      isAntiAlias = true
      color = 0x88FFFFFF.toInt()
      textSize = 34f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val rowTitlePaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 31f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    val rowSubPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.secondaryInt
      textSize = 22f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }

    // Render 5 Songs
    data.top5Songs.take(5).forEachIndexed { i, song ->
      val itemY = rowStartOY + i * rowStep
      val rank = "0${i + 1}"
      val rPaint = if (i == 0) rank01Paint else rankOtherPaint
      canvas.drawText(rank, colLeftX, itemY + 12f, rPaint)

      val sName = rowTitlePaint.truncate(song.title, colContentWidth)
      canvas.drawText(sName, colLeftX + 55f, itemY - 6f, rowTitlePaint)

      val sArtist = rowSubPaint.truncate(song.artistsText ?: "Various Artists", colContentWidth)
      canvas.drawText(sArtist, colLeftX + 55f, itemY + 28f, rowSubPaint)
    }

    // Render 5 Artists
    data.top5Artists.take(5).forEachIndexed { i, artist ->
      val itemY = rowStartOY + i * rowStep
      val rank = "0${i + 1}"
      val rPaint = if (i == 0) rank01Paint else rankOtherPaint
      canvas.drawText(rank, colRightX, itemY + 12f, rPaint)

      val aName = rowTitlePaint.truncate(artist.title, colContentWidth)
      canvas.drawText(aName, colRightX + 55f, itemY - 6f, rowTitlePaint)

      val sub = if (i == 0) "Top Rotation Artist" else "Featured Creator"
      canvas.drawText(sub, colRightX + 55f, itemY + 28f, rowSubPaint)
    }

    // Divider Line
    canvas.drawLine(marginX, 1220f, width - marginX, 1220f, dividerPaint)

    // 6. Typographic Stats Dual Showcase (Minutes & Sonic Persona)
    val statsY = 1270f

    // Left: Total Minutes
    canvas.drawText("TOTAL MINUTES", colLeftX, statsY, colHeaderPaint)
    val statNumberPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 92f
      letterSpacing = -0.04f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("${data.totalMinutes}", colLeftX, statsY + 90f, statNumberPaint)
    val hoursVal = String.format(java.util.Locale.US, "%.1f", data.totalMinutes / 60f)
    canvas.drawText("$hoursVal hours of uninterrupted soundtrack", colLeftX, statsY + 138f, rowSubPaint)

    // Right: Sonic Persona
    canvas.drawText("SONIC PERSONA", colRightX, statsY, colHeaderPaint)
    val personaTitlePaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 46f
      letterSpacing = -0.02f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(data.dominantVibe.uppercase(), colRightX, statsY + 74f, personaTitlePaint)

    val quote = when (data.dominantVibe) {
      "Musical Nomad" -> "Your taste spans worlds, moods, and eras."
      "Certified Audiophile" -> "Music listened with pure intent."
      "Infinite Playlist Curator" -> "Uncovering diamonds before the crowd."
      else -> "Deeply connected to the frequency."
    }
    canvas.drawText(quote, colRightX, statsY + 126f, rowSubPaint)

    // Divider Line
    canvas.drawLine(marginX, 1450f, width - marginX, 1450f, dividerPaint)

    // 7. Trio Secondary Stats
    val trioY = 1515f
    val statTrioPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.headlineInt
      textSize = 24f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val statTrioAccentPaint = Paint().apply {
      isAntiAlias = true
      color = posterTheme.accentInt
      textSize = 24f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("${data.uniqueSongsCount} SONGS PLAYED", marginX, trioY, statTrioPaint)
    canvas.drawText("${data.uniqueArtistsCount} ARTISTS DISCOVERED", marginX + 330f, trioY, statTrioPaint)
    canvas.drawText("VIBENTRA", marginX + 730f, trioY, statTrioAccentPaint)

    // 8. Watermark Footer
    val footerPaint = Paint().apply {
      isAntiAlias = true
      color = 0x88FFFFFF.toInt()
      textSize = 21f
      textAlign = Paint.Align.CENTER
      letterSpacing = 0.16f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(
      "CRAFTED WITH VIBENTRA • ${data.yearLabel} WRAPPED • vibentra.app/wrapped",
      width / 2f,
      1750f,
      footerPaint
    )

    // Save Bitmap & Launch Share Intent
    try {
      val uri = try {
        ComposeToImage.saveBitmapAsFile(
          context = context,
          bitmap = bitmap,
          fileName = "Vibentra_Wrapped_${data.yearLabel}_${System.currentTimeMillis()}"
        )
      } catch (_: Exception) {
        val cachePath = java.io.File(context.cacheDir, "images").apply { mkdirs() }
        val imageFile = java.io.File(cachePath, "Vibentra_Wrapped_${System.currentTimeMillis()}.png")
        java.io.FileOutputStream(imageFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", imageFile)
      }

      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(
          Intent.EXTRA_TEXT,
          "Here is my ${data.yearLabel} Vibe Wrap on Vibentra! 🎵\nTop Song: ${data.topSong?.title ?: "Various"}\nTop Artist: ${data.topArtist?.title ?: "Various"}\nSound Status: ${data.dominantVibe}"
        )
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      val chooser = Intent.createChooser(intent, "Share Vibe Wrap").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
    } catch (e: Exception) {
      e.printStackTrace()
    }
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

    // 1. Deep Obsidian Base + Radial Violet/Gold Aura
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

    // 2. Top Header
    val headerPaint = Paint().apply {
      isAntiAlias = true
      color = 0xFFB8ACFF.toInt()
      textSize = 38f
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("Founder's Birthday Celebration", width / 2f, 180f, headerPaint)

    // 3. Tilted Holographic Birthday Card (2026 Vibe Wrap style)
    canvas.save()
    canvas.rotate(-2.2f, width / 2f, 820f)
    val cardRect = RectF(110f, 280f, width - 110f, 1320f)
    val cardPath = android.graphics.Path().apply {
      val radii = floatArrayOf(
        180f, 180f,
        44f, 44f,
        44f, 44f,
        44f, 44f,
      )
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

    // Right Ticket Stub Strip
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

    // Circular Emblem / Song Artwork inside Card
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
      drawRoundedBitmap(canvas, artBitmap, artRect, circleRadius)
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

    // Card Text: HAPPY BIRTHDAY / SRIVATSAN R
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
    canvas.drawText(devNamePaint.truncate("SRIVATSAN R", cardTextMaxW), cardLeft, cardRect.bottom - 260f, devNamePaint)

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

    canvas.restore() // clip
    canvas.restore() // rotate

    // 4. Below the Wrap Card: "Wishes from <User Name>"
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

    // 5. Footer
    val footerPaint = Paint().apply {
      isAntiAlias = true
      color = 0x99B8ACFF.toInt()
      textSize = 24f
      textAlign = Paint.Align.CENTER
      letterSpacing = 0.14f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("VIBENTRA • HAPPY BIRTHDAY SRIVATSAN R", width / 2f, 1780f, footerPaint)

    // Save & Share Intent
    try {
      val uri = try {
        ComposeToImage.saveBitmapAsFile(
          context = context,
          bitmap = bitmap,
          fileName = "Vibentra_Birthday_Srivatsan_${System.currentTimeMillis()}",
        )
      } catch (_: Exception) {
        val cachePath = java.io.File(context.cacheDir, "images").apply { mkdirs() }
        val imageFile = java.io.File(cachePath, "Vibentra_Birthday_${System.currentTimeMillis()}.png")
        java.io.FileOutputStream(imageFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.FileProvider", imageFile)
      }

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
