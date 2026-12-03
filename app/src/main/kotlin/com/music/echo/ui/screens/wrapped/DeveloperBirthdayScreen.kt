package com.music.echo.ui.screens.wrapped

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import echo.music.iad1tya.BuildConfig
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.models.toMediaMetadata
import echo.music.iad1tya.playback.queues.YouTubeQueue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val BDAY_SLIDE_COUNT = 4
private const val BDAY_SLIDE_DURATION_MS = 9000L
private const val DEV_NAME = "SRIVATSAN R"
private const val DEV_FAV_SONG_QUERY = "Sahana Arra Aria Khayal Siri Xander"
private const val DEV_FAV_SONG_TITLE = "Sahana"
private const val DEV_FAV_SONG_ARTIST = "Arra Aria, Khayal & Siri Xander"

private val BdayObsidian = Color(0xFF0B0B12)
private val BdayLavender = Color(0xFFB8ACFF)
private val BdayMint = Color(0xFF8EF4C8)
private val BdayGold = Color(0xFFF4D078)
private val BdayViolet = Color(0xFF5A4AE3)
private val BdayDeepViolet = Color(0xFF4232B8)

@Composable
fun DeveloperBirthdayBannerCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onDismiss: (() -> Unit)? = null,
) {
  var isVisible by remember { mutableStateOf(true) }

  AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color(0xFF141322),
      border =
        BorderStroke(
          width = 1.dp,
          brush = Brush.linearGradient(listOf(BdayGold.copy(alpha = 0.65f), BdayViolet.copy(alpha = 0.65f))),
        ),
      modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.linearGradient(listOf(BdayGold, BdayMint, BdayViolet))),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(R.drawable.ic_launcher_nobg),
            contentDescription = null,
            colorFilter = ColorFilter.tint(BdayObsidian),
            modifier = Modifier.size(26.dp),
          )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "FOUNDER'S BIRTHDAY EDITION",
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.1.sp,
                fontSize = 10.sp,
              ),
            color = BdayGold,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Happy Birthday, $DEV_NAME!",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Tap to open the card & play Sahana",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (onDismiss != null) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .clickable {
                  isVisible = false
                  onDismiss()
                },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(R.drawable.close),
              contentDescription = "Dismiss",
              tint = Color.White.copy(alpha = 0.7f),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun DeveloperBirthdayScreen(navController: NavController) {
  val context = LocalContext.current
  val playerConnection = LocalPlayerConnection.current
  val coroutineScope = rememberCoroutineScope()

  var currentSlide by remember { mutableIntStateOf(0) }
  var isPaused by remember { mutableStateOf(false) }
  var slideProgress by remember { mutableFloatStateOf(0f) }
  var senderName by rememberSaveable { mutableStateOf("") }
  var featuredSong by remember { mutableStateOf<SongItem?>(null) }

  val currentSlideUpdated by rememberUpdatedState(currentSlide)
  val isPlaybackPlaying by (playerConnection?.isPlaying ?: MutableStateFlow(false)).collectAsState()

  BackHandler {
    navController.navigateUp()
  }

  // Search & auto-play developer's favorite song: Sahana by Arra Aria, Khayal & Siri Xander
  LaunchedEffect(Unit) {
    val foundSong =
      withContext(Dispatchers.IO) {
        YouTube.search(DEV_FAV_SONG_QUERY, YouTube.SearchFilter.FILTER_SONG)
          .getOrNull()
          ?.items
          ?.filterIsInstance<SongItem>()
          ?.firstOrNull()
          ?: YouTube.searchSummary(DEV_FAV_SONG_QUERY)
            .getOrNull()
            ?.summaries
            ?.flatMap { it.items }
            ?.filterIsInstance<SongItem>()
            ?.firstOrNull()
      }
    featuredSong = foundSong
    if (foundSong != null && playerConnection != null) {
      val currentId = playerConnection.mediaMetadata.value?.id
      if (currentId != foundSong.id) {
        playerConnection.playQueue(
          YouTubeQueue(
            endpoint = WatchEndpoint(videoId = foundSong.id),
            preloadItem = foundSong.toMediaMetadata(),
          ),
        )
      } else if (!playerConnection.isPlaying.value) {
        playerConnection.play()
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      playerConnection?.pause()
    }
  }

  // Story timer (pauses automatically on final interactive card slide or while typing)
  LaunchedEffect(currentSlide, isPaused) {
    if (isPaused || currentSlide == BDAY_SLIDE_COUNT - 1) {
      if (currentSlide == BDAY_SLIDE_COUNT - 1) slideProgress = 1f
      return@LaunchedEffect
    }
    slideProgress = 0f
    val startTime = System.currentTimeMillis()
    while (!isPaused) {
      val elapsed = System.currentTimeMillis() - startTime
      val p = (elapsed.toFloat() / BDAY_SLIDE_DURATION_MS).coerceIn(0f, 1f)
      slideProgress = p
      if (p >= 1f) {
        if (currentSlide < BDAY_SLIDE_COUNT - 1) {
          currentSlide++
          slideProgress = 0f
        }
        break
      }
      delay(16)
    }
  }

  val auraTop by
    animateColorAsState(
      targetValue =
        when (currentSlide) {
          0 -> BdayViolet
          1 -> Color(0xFF9A3412)
          2 -> Color(0xFF0E7490)
          else -> Color(0xFF3730A3)
        },
      animationSpec = tween(550, easing = FastOutSlowInEasing),
      label = "bdayTopAura",
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(BdayObsidian)
        .pointerInput(currentSlide) {
          detectTapGestures(
            onPress = {
              isPaused = true
              tryAwaitRelease()
              isPaused = false
            },
            onTap = { offset ->
              // Don't steal taps on the final interactive birthday card slide
              if (currentSlideUpdated == BDAY_SLIDE_COUNT - 1) {
                if (offset.x < size.width * 0.2f && currentSlideUpdated > 0) {
                  currentSlide = currentSlideUpdated - 1
                  slideProgress = 0f
                }
                return@detectTapGestures
              }
              if (offset.x < size.width * 0.35f) {
                if (currentSlideUpdated > 0) {
                  currentSlide = currentSlideUpdated - 1
                  slideProgress = 0f
                }
              } else if (currentSlideUpdated < BDAY_SLIDE_COUNT - 1) {
                currentSlide = currentSlideUpdated + 1
                slideProgress = 0f
              }
            },
          )
        },
  ) {
    // Atmospheric Glow Backdrop
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(auraTop.copy(alpha = 0.44f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.14f),
            radius = size.width * 0.9f,
          ),
        radius = size.width * 0.9f,
        center = Offset(size.width * 0.5f, size.height * 0.14f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(BdayGold.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.88f),
            radius = size.width * 0.85f,
          ),
        radius = size.width * 0.85f,
        center = Offset(size.width * 0.5f, size.height * 0.88f),
      )

      if (currentSlide == 2) {
        val contourColors = listOf(BdayViolet.copy(alpha = 0.25f), BdayMint.copy(alpha = 0.24f), BdayGold.copy(alpha = 0.25f))
        contourColors.forEachIndexed { idx, col ->
          val w = size.width * (1.1f - idx * 0.18f)
          val h = size.height * (0.26f - idx * 0.04f)
          drawOval(
            color = col,
            topLeft = Offset(size.width * 0.5f - w / 2f, -h / 3f),
            size = Size(w, h),
            style = Stroke(width = 16f - idx * 2f),
          )
        }
      }
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
      // Top Segmented Story Progress Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        for (i in 0 until BDAY_SLIDE_COUNT) {
          val p =
            when {
              i < currentSlide -> 1f
              i == currentSlide -> slideProgress
              else -> 0f
            }
          Box(
            modifier =
              Modifier.weight(1f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.22f)),
          ) {
            Box(
              modifier = Modifier.fillMaxHeight().fillMaxWidth(p).background(BdayGold),
            )
          }
        }
      }

      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Image(
            painter = painterResource(R.drawable.ic_launcher_nobg),
            contentDescription = "Vibentra",
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = "Vibentra",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontSize = 17.sp),
            color = Color.White,
          )
          Surface(shape = CircleShape, color = BdayGold.copy(alpha = 0.2f)) {
            Text(
              text = "BIRTHDAY",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
              color = BdayGold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .clickable {
                  coroutineScope.launch {
                    WrappedShareHelper.shareBirthdayCard(
                      context = context,
                      senderName = senderName,
                      songThumbnailUrl = featuredSong?.thumbnail,
                    )
                  }
                },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(R.drawable.share),
              contentDescription = "Share Birthday Card",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }

          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .clickable {
                  if (isPlaybackPlaying) playerConnection?.pause() else playerConnection?.play()
                },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter =
                painterResource(
                  if (isPlaybackPlaying) R.drawable.volume_up else R.drawable.volume_off,
                ),
              contentDescription = "Toggle Song",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }

          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .clickable { navController.navigateUp() },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(R.drawable.close),
              contentDescription = "Close",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      // Main Story Stage
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        AnimatedContent(
          targetState = currentSlide,
          transitionSpec = {
            (slideInVertically(
              animationSpec =
                spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
            ) { it / 4 } + fadeIn(tween(300)) + scaleIn(initialScale = 0.96f, animationSpec = tween(300)))
              .togetherWith(slideOutVertically(tween(200)) { -it / 5 } + fadeOut(tween(180)))
          },
          label = "BdaySlideAnim",
        ) { slideIndex ->
          when (slideIndex) {
            0 ->
              BdayIntroSlide(
                onNext = {
                  currentSlide = 1
                  slideProgress = 0f
                },
              )
            1 ->
              BdaySongSlide(
                song = featuredSong,
                isPlaying = isPlaybackPlaying,
                onTogglePlay = {
                  if (isPlaybackPlaying) playerConnection?.pause() else playerConnection?.play()
                },
              )
            2 -> BdayMilestonesSlide()
            else ->
              BdayShareCardSlide(
                senderName = senderName,
                onSenderNameChange = { senderName = it },
                songThumbnailUrl = featuredSong?.thumbnail,
                onShare = {
                  coroutineScope.launch {
                    WrappedShareHelper.shareBirthdayCard(
                      context = context,
                      senderName = senderName,
                      songThumbnailUrl = featuredSong?.thumbnail,
                    )
                  }
                },
              )
          }
        }
      }

      // Footer
      if (currentSlide != BDAY_SLIDE_COUNT - 1) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(BdayLavender.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Image(
              painter = painterResource(R.drawable.ic_launcher_nobg),
              contentDescription = null,
              colorFilter = ColorFilter.tint(BdayLavender),
              modifier = Modifier.size(16.dp),
            )
          }
          Text(
            text = "VIBENTRA • FOUNDER'S BIRTHDAY",
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontSize = 10.sp,
              ),
            color = BdayLavender.copy(alpha = 0.9f),
          )
        }
      }
    }
  }
}

@Composable
private fun BdayIntroSlide(onNext: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "| VIBENTRA FOUNDER",
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold),
        color = Color.White.copy(alpha = 0.85f),
      )
      Text(
        text = "SWIPE ▶",
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold),
        color = BdayGold,
        modifier = Modifier.clickable(onClick = onNext),
      )
    }

    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
      Box(
        modifier =
          Modifier.size(200.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(BdayGold, BdayMint, BdayViolet)))
            .clickable(onClick = onNext),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(R.drawable.ic_launcher_nobg),
          contentDescription = null,
          colorFilter = ColorFilter.tint(BdayObsidian),
          modifier = Modifier.size(112.dp),
        )
      }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
      Text(
        text = "HAPPY BIRTHDAY",
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = 34.sp,
            lineHeight = 36.sp,
            letterSpacing = (-1).sp,
          ),
        color = BdayGold,
      )
      Text(
        text = DEV_NAME,
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = 38.sp,
            lineHeight = 40.sp,
            letterSpacing = (-1).sp,
          ),
        color = Color.White,
      )
    }
  }
}

@Composable
private fun BdaySongSlide(
  song: SongItem?,
  isPlaying: Boolean,
  onTogglePlay: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "The Creator's Favorite Track",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
      color = BdayLavender,
    )

    Spacer(modifier = Modifier.height(18.dp))

    Box(
      modifier =
        Modifier.fillMaxWidth(0.86f)
          .graphicsLayer { rotationZ = 1.5f }
          .shadow(22.dp, RoundedCornerShape(24.dp))
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.linearGradient(listOf(Color(0xFF2B1E54), Color(0xFF4C2A85), Color(0xFF8E3B46))))
          .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
          .padding(20.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier =
            Modifier.size(172.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(Color.Black.copy(alpha = 0.35f))
              .clickable(onClick = onTogglePlay),
          contentAlignment = Alignment.Center,
        ) {
          if (!song?.thumbnail.isNullOrBlank()) {
            AsyncImage(
              model = song.thumbnail,
              contentDescription = DEV_FAV_SONG_TITLE,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(
              painter = painterResource(R.drawable.music_note),
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(56.dp),
            )
          }

          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = song?.title ?: DEV_FAV_SONG_TITLE,
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black, fontSize = 24.sp),
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = song?.artists?.joinToString(", ") { it.name } ?: DEV_FAV_SONG_ARTIST,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
          color = Color.White.copy(alpha = 0.8f),
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
            Text(
              text = if (isPlaying) "NOW PLAYING IN BACKGROUND" else "TAP TO PLAY",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = BdayGold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
          BdayEqBars(color = BdayMint, isPlaying = isPlaying)
        }
      }
    }
  }
}

@Composable
private fun BdayMilestonesSlide() {
  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "Built by $DEV_NAME",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
      color = BdayLavender,
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "v${BuildConfig.VERSION_NAME}",
      style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Black, fontSize = 64.sp),
      color = BdayMint,
    )

    Text(
      text = "crafted for pure music",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
      color = Color.White,
    )

    Spacer(modifier = Modifier.height(26.dp))

    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color.White.copy(alpha = 0.08f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = "Thank you for building Vibentra — ad-free streaming, Liquid Glass UI, and unforgettable listening moments.",
        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
        color = Color.White.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(20.dp),
      )
    }
  }
}

@Composable
private fun BdayShareCardSlide(
  senderName: String,
  onSenderNameChange: (String) -> Unit,
  songThumbnailUrl: String?,
  onShare: () -> Unit,
) {
  val cardShape = RoundedCornerShape(topStart = 84.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
  val displaySender = senderName.trim().ifEmpty { "Iyyappan" }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Tilted Holographic Birthday Card (Vibe Wrap Ticket Style)
    Box(
      modifier =
        Modifier.fillMaxWidth(0.92f)
          .height(325.dp)
          .graphicsLayer { rotationZ = -2.0f }
          .shadow(24.dp, cardShape)
          .clip(cardShape)
          .background(
            Brush.linearGradient(
              colorStops =
                arrayOf(
                  0.0f to BdayGold,
                  0.28f to BdayMint,
                  0.62f to BdayViolet,
                  1.0f to BdayDeepViolet,
                ),
            ),
          )
          .border(1.dp, Color.White.copy(alpha = 0.25f), cardShape),
    ) {
      Row(modifier = Modifier.fillMaxSize()) {
        Column(
          modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 20.dp, end = 12.dp, top = 20.dp, bottom = 18.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
              modifier =
                Modifier.size(112.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.25f))
                  .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              if (!songThumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                  model = songThumbnailUrl,
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
              } else {
                Image(
                  painter = painterResource(R.drawable.ic_launcher_nobg),
                  contentDescription = null,
                  colorFilter = ColorFilter.tint(Color.White),
                  modifier = Modifier.size(64.dp),
                )
              }
            }
          }

          Column {
            Text(
              text = "HAPPY BIRTHDAY",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
              color = Color.White.copy(alpha = 0.85f),
            )
            Text(
              text = DEV_NAME,
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontSize = 28.sp),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.5f)))
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
              Column {
                Text("CREATOR OF", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold), color = Color.White.copy(alpha = 0.8f))
                Text("VIBENTRA", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
              }
              Column {
                Text("ANTHEM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold), color = Color.White.copy(alpha = 0.8f))
                Text(DEV_FAV_SONG_TITLE, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
              }
            }
          }
        }

        // Right Stub
        Box(
          modifier = Modifier.width(50.dp).fillMaxHeight().background(Color.White.copy(alpha = 0.16f)).padding(vertical = 14.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "BDAY\nPASS",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 8.sp, lineHeight = 9.sp),
              color = BdayObsidian,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "#01",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
              color = BdayObsidian,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Below the Wrap Card: "Wishes from <User Name>"
    Text(
      text = if (senderName.isBlank()) "Wishes from $displaySender (preview)" else "Wishes from $displaySender",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 20.sp),
      color = BdayMint,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = senderName,
      onValueChange = onSenderNameChange,
      singleLine = true,
      placeholder = {
        Text("Your name (e.g. Iyyappan)", color = Color.White.copy(alpha = 0.45f))
      },
      label = { Text("Your Name for the Card", color = BdayLavender) },
      shape = RoundedCornerShape(16.dp),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = BdayGold,
          unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
          cursorColor = BdayGold,
        ),
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))

    Button(
      onClick = onShare,
      shape = CircleShape,
      colors = ButtonDefaults.buttonColors(containerColor = BdayGold, contentColor = BdayObsidian),
      modifier = Modifier.fillMaxWidth().height(50.dp),
    ) {
      Icon(painter = painterResource(R.drawable.share), contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Share Birthday Card",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
      )
    }
  }
}

@Composable
private fun BdayEqBars(color: Color, isPlaying: Boolean) {
  val inf = rememberInfiniteTransition(label = "BdayEQ")
  val b1 by inf.animateFloat(0.3f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "1")
  val b2 by inf.animateFloat(0.7f, 0.25f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "2")
  val b3 by inf.animateFloat(0.25f, 0.9f, infiniteRepeatable(tween(490), RepeatMode.Reverse), label = "3")
  Row(
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    verticalAlignment = Alignment.Bottom,
    modifier = Modifier.height(14.dp),
  ) {
    listOf(b1, b2, b3).forEach { s ->
      Box(
        modifier =
          Modifier.width(3.dp)
            .fillMaxHeight(if (isPlaying) s else 0.25f)
            .clip(RoundedCornerShape(1.5.dp))
            .background(color),
      )
    }
  }
}
