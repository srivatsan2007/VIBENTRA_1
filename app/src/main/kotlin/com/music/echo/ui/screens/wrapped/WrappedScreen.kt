package com.music.echo.ui.screens.wrapped

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.music.innertube.models.WatchEndpoint
import echo.music.iad1tya.LocalPlayerConnection
import echo.music.iad1tya.R
import echo.music.iad1tya.db.entities.Song
import echo.music.iad1tya.models.toMediaMetadata
import echo.music.iad1tya.playback.queues.YouTubeQueue
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private const val SLIDE_COUNT = 9
private const val SLIDE_DURATION_MS = 8500L

private val Song?.artistsText: String
  get() = this?.artists?.joinToString(", ") { it.name } ?: "Various Artists"

private val ObsidianBase = Color(0xFF0B0B12)
private val LavenderTitle = Color(0xFFB8ACFF)
private val MintAccent = Color(0xFF8EF4C8)
private val CoralAccent = Color(0xFFFF8F7A)
private val HoloGold = Color(0xFFF4D078)
private val HoloMint = Color(0xFF9EEFD0)
private val HoloViolet = Color(0xFF5A4AE3)
private val HoloDeepViolet = Color(0xFF4232B8)

@Immutable
private data class SlideAuraTheme(
  val auraTop: Color,
  val auraBottom: Color,
  val accent: Color,
  val showThermalContours: Boolean = false,
)

@Composable
fun WrappedScreen(
  navController: NavController,
  viewModel: EchoWrappedViewModel = hiltViewModel(),
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsState()
  val selectedRange by viewModel.selectedRange.collectAsState()
  val isSavingPlaylist by viewModel.isPlaylistSaving.collectAsState()
  val playlistSaved by viewModel.playlistSaved.collectAsState()
  val playerConnection = LocalPlayerConnection.current

  when (val state = uiState) {
    is WrappedUiState.Loading -> {
      Box(
        modifier = Modifier.fillMaxSize().background(ObsidianBase),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(
            color = MintAccent,
            strokeWidth = 3.dp,
            modifier = Modifier.size(44.dp),
          )
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            "Synthesizing your Vibe Wrap…",
            color = Color.White.copy(alpha = 0.85f),
            style =
              MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp,
              ),
          )
        }
      }
    }

    is WrappedUiState.InsufficientData -> {
      InsufficientDataView(
        state = state,
        onTryAllTime = { viewModel.setTimeRange(WrappedTimeRange.ALL_TIME) },
        onBack = { navController.navigateUp() },
      )
    }

    is WrappedUiState.Ready -> {
      val data = state.data
      var currentSlide by remember { mutableIntStateOf(0) }
      var isPaused by remember { mutableStateOf(false) }
      var slideProgress by remember { mutableFloatStateOf(0f) }
      var selectedPosterTheme by remember { mutableStateOf(WrappedPosterTheme.OBSIDIAN_GREEN) }
      val coroutineScope = rememberCoroutineScope()
      val currentSlideUpdated by rememberUpdatedState(currentSlide)

      BackHandler {
        currentSlide = 0
        slideProgress = 0f
        isPaused = false
        navController.navigateUp()
      }

      val isPlaybackPlaying by
        (playerConnection?.isPlaying ?: MutableStateFlow(false)).collectAsState()

      LaunchedEffect(data.topSong) {
        val topSong = data.topSong
        if (topSong != null && playerConnection != null) {
          val currentId = playerConnection.mediaMetadata.value?.id
          if (currentId != topSong.id) {
            playerConnection.playQueue(
              YouTubeQueue(
                endpoint = WatchEndpoint(topSong.id),
                preloadItem = topSong.toMediaMetadata(),
              ),
            )
          } else if (!playerConnection.isPlaying.value) {
            playerConnection.play()
          }
        }
      }

      DisposableEffect(Unit) { onDispose { playerConnection?.pause() } }

      LaunchedEffect(currentSlide, isPaused) {
        if (isPaused) return@LaunchedEffect
        slideProgress = 0f
        val startTime = System.currentTimeMillis()
        while (!isPaused) {
          val elapsed = System.currentTimeMillis() - startTime
          val p = (elapsed.toFloat() / SLIDE_DURATION_MS).coerceIn(0f, 1f)
          slideProgress = p
          if (p >= 1f) {
            if (currentSlide < SLIDE_COUNT - 1) {
              currentSlide++
              slideProgress = 0f
            } else {
              isPaused = true
            }
            break
          }
          delay(16)
        }
      }

      val auraTheme =
        when (currentSlide) {
          0 -> SlideAuraTheme(HoloViolet, Color(0xFF311B92), HoloGold)
          1 -> SlideAuraTheme(Color(0xFF1D4ED8), Color(0xFF0E7490), MintAccent, showThermalContours = true)
          2 -> SlideAuraTheme(Color(0xFF4C1D95), Color(0xFF1E3A8A), LavenderTitle, showThermalContours = true)
          3 -> SlideAuraTheme(Color(0xFF9A3412), Color(0xFF4C1D95), CoralAccent)
          4 -> SlideAuraTheme(Color(0xFF1E3A8A), Color(0xFF0F766E), MintAccent, showThermalContours = true)
          5 -> SlideAuraTheme(Color(0xFF3730A3), Color(0xFF1E1B4B), HoloGold)
          6 -> SlideAuraTheme(Color(0xFF7C2D12), Color(0xFF312E81), CoralAccent, showThermalContours = true)
          7 -> SlideAuraTheme(Color(0xFF3B0764), Color(0xFF1E3A8A), LavenderTitle)
          else ->
            SlideAuraTheme(
              selectedPosterTheme.composeBg,
              Color(0xFF0F172A),
              selectedPosterTheme.composeAccent,
            )
        }

      val animTopAura by
        animateColorAsState(auraTheme.auraTop, tween(550, easing = FastOutSlowInEasing), label = "topAura")
      val animBottomAura by
        animateColorAsState(auraTheme.auraBottom, tween(550, easing = FastOutSlowInEasing), label = "botAura")

      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(ObsidianBase)
            .pointerInput(Unit) {
              detectTapGestures(
                onPress = {
                  isPaused = true
                  tryAwaitRelease()
                  isPaused = false
                },
                onTap = { offset ->
                  val screenWidth = size.width
                  if (offset.x < screenWidth * 0.35f) {
                    if (currentSlideUpdated > 0) {
                      currentSlide = currentSlideUpdated - 1
                      slideProgress = 0f
                      isPaused = false
                    }
                  } else {
                    if (currentSlideUpdated < SLIDE_COUNT - 1) {
                      currentSlide = currentSlideUpdated + 1
                      slideProgress = 0f
                      isPaused = false
                    }
                  }
                },
              )
            },
      ) {
        // 2026 Wrapped Ambient Aura + Optional Thermal Contour Waves
        Wrapped2026Backdrop(
          topAura = animTopAura,
          bottomAura = animBottomAura,
          showThermalContours = auraTheme.showThermalContours,
        )

        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
          // Top Segmented Story Progress Bar
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            for (i in 0 until SLIDE_COUNT) {
              val progress =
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
                  modifier =
                    Modifier.fillMaxHeight()
                      .fillMaxWidth(progress)
                      .background(auraTheme.accent),
                )
              }
            }
          }

          // Top Header: Vibentra Brand + Year Pill + Share / Mute / Close
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Image(
                painter = painterResource(R.drawable.ic_launcher_nobg),
                contentDescription = "Vibentra Logo",
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(22.dp),
              )
              Text(
                "Vibentra",
                style =
                  MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.4).sp,
                    fontSize = 17.sp,
                  ),
                color = Color.White,
              )

              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                      val nextRange =
                        when (selectedRange) {
                          WrappedTimeRange.THIS_YEAR -> WrappedTimeRange.LAST_YEAR
                          WrappedTimeRange.LAST_YEAR -> WrappedTimeRange.ALL_TIME
                          WrappedTimeRange.ALL_TIME -> WrappedTimeRange.THIS_YEAR
                        }
                      viewModel.setTimeRange(nextRange)
                      currentSlide = 0
                      slideProgress = 0f
                    }
                    .padding(horizontal = 9.dp, vertical = 3.dp),
              ) {
                Text(
                  data.yearLabel,
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Black,
                      fontSize = 10.sp,
                    ),
                  color = auraTheme.accent,
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              // Quick Social Share from any slide
              Box(
                modifier =
                  Modifier.size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                      isPaused = true
                      coroutineScope.launch {
                        WrappedShareHelper.shareWrappedSummary(
                          context,
                          data,
                          posterTheme = selectedPosterTheme,
                        )
                      }
                    },
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  painter = painterResource(R.drawable.share),
                  contentDescription = "Share to Social Media",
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
                  contentDescription = if (isPlaybackPlaying) "Mute" else "Unmute",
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

          // Main Interactive Slide Stage
          Box(
            modifier =
              Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            AnimatedContent(
              targetState = currentSlide,
              transitionSpec = {
                val enter =
                  slideInVertically(
                    animationSpec =
                      spring(
                        stiffness = Spring.StiffnessMediumLow,
                        dampingRatio = Spring.DampingRatioLowBouncy,
                      ),
                  ) { if (targetState > initialState) it / 4 else -it / 4 } +
                    fadeIn(tween(320)) +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(320))
                val exit =
                  slideOutVertically(tween(220)) {
                    if (targetState > initialState) -it / 5 else it / 5
                  } + fadeOut(tween(200))
                enter.togetherWith(exit)
              },
              label = "Wrapped2026SlideTransition",
            ) { slideIndex ->
              when (slideIndex) {
                0 ->
                  IntroSlide2026(
                    data = data,
                    onStartClick = {
                      currentSlide = 1
                      slideProgress = 0f
                    },
                  )
                1 -> MinutesSlide2026(data = data)
                2 -> SonicRangeSlide2026(data = data)
                3 ->
                  TopSongSlide2026(
                    song = data.topSong,
                    data = data,
                    isPlaybackPlaying = isPlaybackPlaying,
                    onTogglePlay = {
                      if (isPlaybackPlaying) playerConnection?.pause() else playerConnection?.play()
                    },
                  )
                4 -> Top5SongsSlide2026(data = data)
                5 -> TopArtistTicketSlide2026(data = data)
                6 -> Top5ArtistsStackedSlide2026(data = data)
                7 -> SoundStatusSlide2026(data = data)
                8 ->
                  RecapSlide2026(
                    data = data,
                    selectedPosterTheme = selectedPosterTheme,
                    onSelectPosterTheme = { selectedPosterTheme = it },
                    isSaving = isSavingPlaylist,
                    isSaved = playlistSaved,
                    onSavePlaylist = {
                      viewModel.createWrappedPlaylist(data) { success ->
                        Toast.makeText(
                            context,
                            if (success) "Saved 'Your ${data.yearLabel} Vibe Wrap' to library!"
                            else "Failed to create playlist",
                            Toast.LENGTH_SHORT,
                          )
                          .show()
                      }
                    },
                    onShare = {
                      isPaused = true
                      coroutineScope.launch {
                        WrappedShareHelper.shareWrappedSummary(
                          context,
                          data,
                          posterTheme = selectedPosterTheme,
                        )
                      }
                    },
                    onReplay = {
                      currentSlide = 0
                      slideProgress = 0f
                      isPaused = false
                    },
                  )
              }
            }
          }

          // Bottom Brand Footer (Image 1 & Image 3 style)
          if (currentSlide != 8) {
            Row(
              modifier =
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(CircleShape)
                    .background(LavenderTitle.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  painter = painterResource(R.drawable.ic_launcher_nobg),
                  contentDescription = null,
                  colorFilter = ColorFilter.tint(LavenderTitle),
                  modifier = Modifier.size(18.dp),
                )
              }

              Text(
                text = "VIBENTRA.APP/WRAPPED",
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.1.sp,
                    fontSize = 11.sp,
                  ),
                color = LavenderTitle.copy(alpha = 0.9f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun Wrapped2026Backdrop(
  topAura: Color,
  bottomAura: Color,
  showThermalContours: Boolean,
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    // Top & bottom atmospheric glows
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(topAura.copy(alpha = 0.42f), Color.Transparent),
          center = Offset(size.width * 0.5f, size.height * 0.14f),
          radius = size.width * 0.95f,
        ),
      radius = size.width * 0.95f,
      center = Offset(size.width * 0.5f, size.height * 0.14f),
    )

    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(bottomAura.copy(alpha = 0.38f), Color.Transparent),
          center = Offset(size.width * 0.5f, size.height * 0.88f),
          radius = size.width * 0.9f,
        ),
      radius = size.width * 0.9f,
      center = Offset(size.width * 0.5f, size.height * 0.88f),
    )

    // Topographic thermal contour rings (matching Image 2 & Listening Age style)
    if (showThermalContours) {
      val contourColors =
        listOf(
          HoloViolet.copy(alpha = 0.28f),
          Color(0xFF06B6D4).copy(alpha = 0.28f),
          Color(0xFF84CC16).copy(alpha = 0.25f),
          HoloGold.copy(alpha = 0.26f),
          CoralAccent.copy(alpha = 0.22f),
        )
      val origin = Offset(size.width * 0.52f, -size.height * 0.02f)
      contourColors.forEachIndexed { index, color ->
        val w = size.width * (1.15f - index * 0.17f)
        val h = size.height * (0.28f - index * 0.042f)
        drawOval(
          color = color,
          topLeft = Offset(origin.x - w / 2f, origin.y - h / 3f),
          size = Size(w, h),
          style = Stroke(width = 18f - index * 2f),
        )
      }
    }
  }
}

// -------------------------------------------------------------
// SLIDE 0: STARTING SLIDE (Image 3 — Vibentra 2026 Wrapped)
// -------------------------------------------------------------
@Composable
private fun IntroSlide2026(
  data: WrappedData,
  onStartClick: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top bar inside intro: "| VIBENTRA" & "SWIPE >"
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(28.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(listOf(HoloViolet, Color(0xFF38BDF8), HoloMint)),
              ),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(R.drawable.ic_launcher_nobg),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(17.dp),
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "| VIBENTRA",
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.4.sp,
              fontSize = 12.sp,
            ),
          color = Color.White.copy(alpha = 0.85f),
        )
      }

      Text(
        text = "SWIPE ▶",
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            fontSize = 11.sp,
          ),
        color = Color.White.copy(alpha = 0.85f),
        modifier = Modifier.clickable(onClick = onStartClick),
      )
    }

    // Center: Large Glowing Iridescent Vibentra Emblem
    Box(
      modifier = Modifier.fillMaxWidth().weight(1f),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.size(240.dp)
            .background(
              Brush.radialGradient(
                colors =
                  listOf(
                    HoloViolet.copy(alpha = 0.45f),
                    HoloGold.copy(alpha = 0.16f),
                    Color.Transparent,
                  ),
              ),
            ),
      )

      Box(
        modifier =
          Modifier.size(196.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                colors = listOf(HoloGold, Color(0xFF88D969), HoloViolet),
                start = Offset(0f, 0f),
                end = Offset(450f, 450f),
              ),
            )
            .clickable(onClick = onStartClick),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(R.drawable.ic_launcher_nobg),
          contentDescription = "Vibentra Wrapped",
          colorFilter = ColorFilter.tint(ObsidianBase),
          modifier = Modifier.size(112.dp),
        )
      }
    }

    // Bottom-Left Bold Display Headline (Replacing "SPOTIFY WRAPPED 2026 IS OUT NOW")
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
      Text(
        text = "VIBENTRA WRAPPED",
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = 33.sp,
            lineHeight = 36.sp,
            letterSpacing = (-1).sp,
          ),
        color = Color.White,
      )
      Text(
        text = "${data.yearLabel.uppercase()} IS OUT NOW",
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = 33.sp,
            lineHeight = 36.sp,
            letterSpacing = (-1).sp,
          ),
        color = Color.White,
      )
    }
  }
}

// -------------------------------------------------------------
// SLIDE 1: MINUTES LISTENED (Image 2 Thermal Aura + Oversized Numeral)
// -------------------------------------------------------------
@Composable
private fun MinutesSlide2026(data: WrappedData) {
  val formattedMinutes = NumberFormat.getNumberInstance(Locale.US).format(data.totalMinutes)
  val hours = String.format(Locale.US, "%.1f", data.totalMinutes / 60f)

  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "My listening time",
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
        ),
      color = LavenderTitle,
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = formattedMinutes,
      style =
        MaterialTheme.typography.displayLarge.copy(
          fontWeight = FontWeight.Black,
          fontSize = 72.sp,
          lineHeight = 74.sp,
          letterSpacing = (-2.5).sp,
        ),
      color = MintAccent,
      textAlign = TextAlign.Center,
    )

    Text(
      text = "minutes listened",
      style =
        MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
        ),
      color = Color.White,
    )

    Spacer(modifier = Modifier.height(22.dp))

    Surface(
      shape = CircleShape,
      color = Color.White.copy(alpha = 0.08f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
    ) {
      Text(
        text = "$hours hours of nonstop Vibentra soundtrack",
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = Color.White.copy(alpha = 0.85f),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
      )
    }
  }
}

// -------------------------------------------------------------
// SLIDE 2: SONIC RANGE / LISTENING AGE STYLE
// -------------------------------------------------------------
@Composable
private fun SonicRangeSlide2026(data: WrappedData) {
  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "My sonic range",
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
        ),
      color = LavenderTitle,
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "${data.uniqueSongsCount}",
      style =
        MaterialTheme.typography.displayLarge.copy(
          fontWeight = FontWeight.Black,
          fontSize = 84.sp,
          lineHeight = 84.sp,
          letterSpacing = (-3).sp,
        ),
      color = LavenderTitle,
    )

    Text(
      text = "unique tracks explored",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
      color = Color.White.copy(alpha = 0.9f),
    )

    Spacer(modifier = Modifier.height(28.dp))

    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      StatGlassBox(
        value = "${data.uniqueArtistsCount}",
        label = "Artists",
        accent = HoloGold,
        modifier = Modifier.weight(1f),
      )
      StatGlassBox(
        value = "${data.uniqueAlbumsCount}",
        label = "Albums",
        accent = MintAccent,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun StatGlassBox(
  value: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color.White.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
    ) {
      Text(
        text = value,
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = 34.sp,
          ),
        color = accent,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = Color.White.copy(alpha = 0.8f),
      )
    }
  }
}

// -------------------------------------------------------------
// SLIDE 3: TOP SONG (Holographic Card + Play Preview)
// -------------------------------------------------------------
@Composable
private fun TopSongSlide2026(
  song: Song?,
  data: WrappedData,
  isPlaybackPlaying: Boolean,
  onTogglePlay: () -> Unit,
) {
  val playCount = data.topSongStats?.songCountListened ?: 0
  val songMinutes = (data.topSongStats?.timeListened ?: 0L) / 60000L

  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "My Top Song",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
      color = LavenderTitle,
    )

    Spacer(modifier = Modifier.height(18.dp))

    Box(
      modifier =
        Modifier.fillMaxWidth(0.86f)
          .graphicsLayer { rotationZ = 1.8f }
          .shadow(22.dp, RoundedCornerShape(24.dp))
          .clip(RoundedCornerShape(24.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(Color(0xFF2B1E54), Color(0xFF4C2A85), Color(0xFF8E3B46)),
            ),
          )
          .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
          .padding(20.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier =
            Modifier.size(168.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(Color.Black.copy(alpha = 0.35f))
              .clickable(onClick = onTogglePlay),
          contentAlignment = Alignment.Center,
        ) {
          if (!song?.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
              model = song.thumbnailUrl,
              contentDescription = song.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(
              painter = painterResource(R.drawable.music_note),
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(54.dp),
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
              painter = painterResource(if (isPlaybackPlaying) R.drawable.pause else R.drawable.play),
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = song?.title ?: "No Top Song",
          style =
            MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Black,
              fontSize = 23.sp,
            ),
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = song.artistsText,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
          color = Color.White.copy(alpha = 0.78f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
            Text(
              text = "$playCount plays • $songMinutes mins",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = HoloGold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
          AnimatedEqualizerBars(color = MintAccent, height = 16.dp, isPlaying = isPlaybackPlaying)
        }
      }
    }
  }
}

// -------------------------------------------------------------
// SLIDE 4: TOP 5 SONGS (2026 Dark Glass Ranked Stack)
// -------------------------------------------------------------
@Composable
private fun Top5SongsSlide2026(data: WrappedData) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "My Top Songs",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
      color = LavenderTitle,
      modifier = Modifier.align(Alignment.CenterHorizontally),
    )

    Spacer(modifier = Modifier.height(16.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      data.top5Songs.take(5).forEachIndexed { index, song ->
        val stat = data.top5SongsStats.getOrNull(index)
        val count = stat?.songCountListened ?: 0
        val isFirst = index == 0
        Surface(
          shape = RoundedCornerShape(18.dp),
          color =
            if (isFirst) HoloViolet.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.08f),
          border =
            BorderStroke(
              1.dp,
              if (isFirst) HoloMint.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f),
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Text(
              text = "0${index + 1}",
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 18.sp,
                ),
              color = if (isFirst) MintAccent else Color.White.copy(alpha = 0.6f),
              modifier = Modifier.width(34.dp),
            )

            AsyncImage(
              model = song.thumbnailUrl,
              contentDescription = song.title,
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.size(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color.White.copy(alpha = 0.1f)),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${song.artistsText} • $count plays",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// SLIDE 5: MY TOP ARTIST (Image 1 — Tilted Holographic Ticket Pass)
// -------------------------------------------------------------
@Composable
private fun TopArtistTicketSlide2026(data: WrappedData) {
  val artist = data.topArtist
  val artistName = (artist?.title ?: "Various Artists").uppercase()
  val artistMs = artist?.timeListened?.toLong() ?: 0L
  val timeMinutes = if (artistMs > 0L) artistMs / 60000L else data.totalMinutes
  val sharePct =
    if (data.totalPlayTimeMs > 0L && artistMs > 0L) {
      ((artistMs.toFloat() / data.totalPlayTimeMs.toFloat()) * 100f).coerceIn(1f, 100f).toInt()
    } else {
      100
    }
  val formattedMinutes = NumberFormat.getNumberInstance(Locale.US).format(timeMinutes)
  val cardShape =
    RoundedCornerShape(topStart = 96.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)

  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = "My Top Artist",
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 21.sp,
          letterSpacing = (-0.3).sp,
        ),
      color = LavenderTitle,
    )

    Spacer(modifier = Modifier.height(22.dp))

    // Tilted Holographic Collector Pass (Image 1 layout)
    Box(
      modifier =
        Modifier.fillMaxWidth(0.90f)
          .height(415.dp)
          .graphicsLayer { rotationZ = -2.2f }
          .shadow(28.dp, cardShape)
          .clip(cardShape)
          .background(
            Brush.linearGradient(
              colorStops =
                arrayOf(
                  0.0f to HoloGold,
                  0.26f to HoloMint,
                  0.58f to HoloViolet,
                  0.85f to HoloDeepViolet,
                  1.0f to HoloMint,
                ),
              start = Offset(0f, 0f),
              end = Offset(900f, 1100f),
            ),
          )
          .border(1.dp, Color.White.copy(alpha = 0.25f), cardShape),
    ) {
      Row(modifier = Modifier.fillMaxSize()) {
        // Main Left Content Area
        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .padding(start = 22.dp, end = 14.dp, top = 26.dp, bottom = 22.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          // Circular Artist Portrait
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(164.dp)
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.25f))
                  .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              if (!artist?.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                  model = artist.thumbnailUrl,
                  contentDescription = artistName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
              } else {
                Icon(
                  painter = painterResource(R.drawable.person),
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(64.dp),
                )
              }
            }
          }

          // Artist Name + Divider + 2 Stat Columns
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = artistName,
              style =
                MaterialTheme.typography.headlineLarge.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 32.sp,
                  lineHeight = 34.sp,
                  letterSpacing = (-1).sp,
                ),
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
              modifier =
                Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.55f)),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
              Column {
                Text(
                  text = "TIME SHARE",
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 9.sp,
                      letterSpacing = 0.7.sp,
                    ),
                  color = Color.White.copy(alpha = 0.8f),
                )
                Text(
                  text = "$sharePct%",
                  style =
                    MaterialTheme.typography.titleLarge.copy(
                      fontWeight = FontWeight.Black,
                      fontSize = 22.sp,
                    ),
                  color = Color.White,
                )
              }

              Column {
                Text(
                  text = "MINUTES PLAYED",
                  style =
                    MaterialTheme.typography.labelSmall.copy(
                      fontWeight = FontWeight.Bold,
                      fontSize = 9.sp,
                      letterSpacing = 0.7.sp,
                    ),
                  color = Color.White.copy(alpha = 0.8f),
                )
                Text(
                  text = formattedMinutes,
                  style =
                    MaterialTheme.typography.titleLarge.copy(
                      fontWeight = FontWeight.Black,
                      fontSize = 22.sp,
                    ),
                  color = Color.White,
                )
              }
            }
          }
        }

        // Right Vertical Ticket Stub Strip (matching Image 1)
        Box(
          modifier =
            Modifier.width(56.dp)
              .fillMaxHeight()
              .background(Color.White.copy(alpha = 0.16f))
              .padding(vertical = 18.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Box(
                modifier = Modifier.size(22.dp).clip(CircleShape).background(Color(0xFF0E0E14)),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  painter = painterResource(R.drawable.ic_launcher_nobg),
                  contentDescription = null,
                  colorFilter = ColorFilter.tint(Color.White),
                  modifier = Modifier.size(14.dp),
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${data.yearLabel.uppercase()}\nWRAPPED",
                style =
                  MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                  ),
                color = Color(0xFF0E0E14),
                textAlign = TextAlign.Center,
              )
            }

            Text(
              text = "1ST TOP\nARTIST",
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 8.sp,
                  lineHeight = 10.sp,
                  letterSpacing = 0.6.sp,
                ),
              color = Color(0xFF0E0E14).copy(alpha = 0.85f),
              textAlign = TextAlign.Center,
            )

            Text(
              text = "#01",
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 11.sp,
                ),
              color = Color(0xFF0E0E14),
            )
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// SLIDE 6: TOP 5 ARTISTS (Image 2 Stacked Pack of Passes)
// -------------------------------------------------------------
@Composable
private fun Top5ArtistsStackedSlide2026(data: WrappedData) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = "My Top 5 Artists",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 21.sp),
      color = LavenderTitle,
    )

    Spacer(modifier = Modifier.height(18.dp))

    val cardGradients =
      listOf(
        listOf(HoloGold, HoloViolet),
        listOf(HoloMint, Color(0xFF2563EB)),
        listOf(CoralAccent, Color(0xFF7C3AED)),
        listOf(Color(0xFF38BDF8), Color(0xFF312E81)),
        listOf(Color(0xFFA3E635), Color(0xFF0F766E)),
      )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      data.top5Artists.take(5).forEachIndexed { index, artist ->
        val mins = (artist.timeListened?.toLong() ?: 0L) / 60000L
        val grad = cardGradients[index % cardGradients.size]
        val rot = if (index % 2 == 0) -0.8f else 0.8f

        Surface(
          shape = RoundedCornerShape(topStart = 28.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
          color = Color(0xFF151420),
          border = BorderStroke(1.dp, grad.first().copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth().graphicsLayer { rotationZ = rot },
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(68.dp),
          ) {
            Spacer(modifier = Modifier.width(12.dp))
            Box(
              modifier =
                Modifier.size(46.dp)
                  .clip(CircleShape)
                  .border(1.5.dp, Brush.linearGradient(grad), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              if (!artist.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                  model = artist.thumbnailUrl,
                  contentDescription = artist.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
              } else {
                Icon(
                  painter = painterResource(R.drawable.person),
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = artist.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "$mins mins listened",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
              )
            }

            // Right accent stub
            Box(
              modifier =
                Modifier.width(46.dp)
                  .fillMaxHeight()
                  .background(Brush.verticalGradient(grad)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "#0${index + 1}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                color = ObsidianBase,
              )
            }
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// SLIDE 7: MY SOUND STATUS (Image 1 Left Card Style)
// -------------------------------------------------------------
@Composable
private fun SoundStatusSlide2026(data: WrappedData) {
  val totalPlays = data.top5SongsStats.sumOf { it.songCountListened ?: 0 }.coerceAtLeast(1)
  val repeatPct =
    ((data.topSongStats?.songCountListened ?: 0).toFloat() / totalPlays.toFloat() * 100f)
      .coerceIn(12f, 92f)
      .toInt()

  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "My Sound Status",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium, fontSize = 18.sp),
        color = LavenderTitle,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = data.dominantVibe,
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.8).sp,
          ),
        color = LavenderTitle,
        textAlign = TextAlign.Center,
      )
    }

    // Glossy Iridescent 3D-shaded Heart Padlock Emblem
    Box(
      modifier = Modifier.size(210.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Shackle
        drawArc(
          brush =
            Brush.linearGradient(
              colors = listOf(Color(0xFF93C5FD), Color(0xFF1E293B), Color(0xFFF472B6)),
            ),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(w * 0.30f, h * 0.08f),
          size = Size(w * 0.40f, h * 0.42f),
          style = Stroke(width = 24f, cap = StrokeCap.Round),
        )

        // Heart Body Path
        val heart =
          Path().apply {
            val topY = h * 0.40f
            moveTo(w * 0.50f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.66f, w * 0.10f, h * 0.34f, w * 0.32f, topY - h * 0.06f)
            cubicTo(w * 0.42f, topY - h * 0.12f, w * 0.48f, topY - h * 0.02f, w * 0.50f, topY + h * 0.04f)
            cubicTo(w * 0.52f, topY - h * 0.02f, w * 0.58f, topY - h * 0.12f, w * 0.68f, topY - h * 0.06f)
            cubicTo(w * 0.90f, h * 0.34f, w * 0.88f, h * 0.66f, w * 0.50f, h * 0.88f)
            close()
          }

        drawPath(
          path = heart,
          brush =
            Brush.linearGradient(
              colors = listOf(Color(0xFFFB7185), Color(0xFF1E1B4B), Color(0xFF38BDF8)),
              start = Offset(0f, h * 0.3f),
              end = Offset(w, h * 0.9f),
            ),
        )
        drawPath(
          path = heart,
          brush =
            Brush.radialGradient(
              colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
              center = Offset(w * 0.68f, h * 0.48f),
              radius = w * 0.35f,
            ),
        )

        // Keyhole
        drawCircle(
          color = Color(0xFF0A0A12),
          radius = 16f,
          center = Offset(w * 0.50f, h * 0.54f),
        )
        drawRoundRect(
          color = Color(0xFF0A0A12),
          topLeft = Offset(w * 0.50f - 8f, h * 0.54f),
          size = Size(16f, 34f),
        )
      }
    }

    Text(
      text =
        "You explored ${data.uniqueArtistsCount} artists across ${data.uniqueSongsCount} tracks, with $repeatPct% of your top-5 plays locked onto your #1 obsession.",
      style =
        MaterialTheme.typography.bodyLarge.copy(
          fontSize = 15.sp,
          lineHeight = 22.sp,
          fontWeight = FontWeight.Medium,
        ),
      color = Color.White.copy(alpha = 0.86f),
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 12.dp),
    )
  }
}

// -------------------------------------------------------------
// SLIDE 8: SHAREABLE 2026 RECAP & SOCIAL EXPORT
// -------------------------------------------------------------
@Composable
private fun RecapSlide2026(
  data: WrappedData,
  selectedPosterTheme: WrappedPosterTheme,
  onSelectPosterTheme: (WrappedPosterTheme) -> Unit,
  isSaving: Boolean,
  isSaved: Boolean,
  onSavePlaylist: () -> Unit,
  onShare: () -> Unit,
  onReplay: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // 2026 Collector Recap Card
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = selectedPosterTheme.composeBg,
      border = BorderStroke(1.dp, selectedPosterTheme.composeAccent.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(R.drawable.ic_launcher_nobg),
              contentDescription = null,
              colorFilter = ColorFilter.tint(selectedPosterTheme.composeHeadline),
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "VIBENTRA",
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Black,
                  letterSpacing = 1.sp,
                ),
              color = selectedPosterTheme.composeHeadline,
            )
          }

          Text(
            text = "${data.yearLabel.uppercase()} WRAPPED",
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
              ),
            color = selectedPosterTheme.composeAccent,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "TOP ARTISTS",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
              color = selectedPosterTheme.composeAccent,
            )
            Spacer(modifier = Modifier.height(6.dp))
            data.top5Artists.take(5).forEachIndexed { idx, artist ->
              Text(
                text = "${idx + 1}. ${artist.title}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = selectedPosterTheme.composeHeadline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "TOP SONGS",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
              color = selectedPosterTheme.composeAccent,
            )
            Spacer(modifier = Modifier.height(6.dp))
            data.top5Songs.take(5).forEachIndexed { idx, song ->
              Text(
                text = "${idx + 1}. ${song.title}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = selectedPosterTheme.composeHeadline,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          SpotifyPosterStat("${data.totalMinutes}", "MINUTES", selectedPosterTheme.composeAccent)
          SpotifyPosterStat("${data.uniqueSongsCount}", "TRACKS", selectedPosterTheme.composeAccent)
          SpotifyPosterStat("${data.uniqueArtistsCount}", "ARTISTS", selectedPosterTheme.composeAccent)
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Theme Swatches for Social Media Export
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      WrappedPosterTheme.entries.forEach { pTheme ->
        val selected = pTheme == selectedPosterTheme
        Box(
          modifier =
            Modifier.size(if (selected) 34.dp else 28.dp)
              .clip(CircleShape)
              .background(pTheme.composeBg)
              .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                shape = CircleShape,
              )
              .clickable { onSelectPosterTheme(pTheme) },
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Primary Social Share CTA + Save Playlist + Replay
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Button(
        onClick = onShare,
        shape = CircleShape,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MintAccent,
            contentColor = ObsidianBase,
          ),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Icon(
          painter = painterResource(R.drawable.share),
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Share to Social Media",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
        )
      }

      OutlinedButton(
        onClick = onSavePlaylist,
        enabled = !isSaving && !isSaved,
        shape = CircleShape,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth().height(46.dp),
      ) {
        Text(
          text =
            when {
              isSaved -> "Saved to Library ✓"
              isSaving -> "Saving Playlist…"
              else -> "Save '${data.yearLabel} Vibe Wrap' Playlist"
            },
          color = Color.White,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }

      TextButton(onClick = onReplay, modifier = Modifier.align(Alignment.CenterHorizontally)) {
        Text(
          text = "Replay Story",
          color = LavenderTitle,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun SpotifyPosterStat(value: String, label: String, accentColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontSize = 18.sp),
      color = Color.White,
    )
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelSmall.copy(
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.5.sp,
        ),
      color = accentColor,
    )
  }
}

@Composable
private fun AnimatedEqualizerBars(
  color: Color,
  height: Dp = 16.dp,
  isPlaying: Boolean = true,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "EQBars")
  val bar1 by
    infiniteTransition.animateFloat(
      0.3f,
      1.0f,
      infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse),
      label = "b1",
    )
  val bar2 by
    infiniteTransition.animateFloat(
      0.6f,
      0.2f,
      infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Reverse),
      label = "b2",
    )
  val bar3 by
    infiniteTransition.animateFloat(
      0.2f,
      0.9f,
      infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
      label = "b3",
    )
  val bar4 by
    infiniteTransition.animateFloat(
      0.8f,
      0.4f,
      infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
      label = "b4",
    )

  Row(
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.Bottom,
    modifier = Modifier.height(height),
  ) {
    listOf(bar1, bar2, bar3, bar4).forEach { scale ->
      val actualScale = if (isPlaying) scale else 0.25f
      Box(
        modifier =
          Modifier.width(3.dp)
            .fillMaxHeight(actualScale)
            .clip(RoundedCornerShape(1.5.dp))
            .background(color),
      )
    }
  }
}

@Composable
private fun InsufficientDataView(
  state: WrappedUiState.InsufficientData,
  onTryAllTime: () -> Unit,
  onBack: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize().background(ObsidianBase).systemBarsPadding().padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Image(
        painter = painterResource(R.drawable.ic_launcher_nobg),
        contentDescription = "Vibentra",
        colorFilter = ColorFilter.tint(MintAccent),
        modifier = Modifier.size(64.dp),
      )

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "MORE MUSIC NEEDED",
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            fontSize = 14.sp,
          ),
        color = MintAccent,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Keep Listening",
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black, fontSize = 32.sp),
        color = Color.White,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text =
          "You've played ${state.songsPlayed} songs so far. Listen to at least ${state.minSongsRequired} tracks to unlock your personalized Vibe Wrap story.",
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
        color = Color.White.copy(alpha = 0.7f),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(28.dp))

      Button(
        onClick = onTryAllTime,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = ObsidianBase),
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text(
          "View All-Time Stats",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      TextButton(onClick = onBack) {
        Text(
          "Go Back",
          color = Color.White.copy(alpha = 0.7f),
          style = MaterialTheme.typography.labelMedium,
        )
      }
    }
  }
}
