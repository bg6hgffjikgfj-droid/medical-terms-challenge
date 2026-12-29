package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameUiState
import com.example.ui.theme.AlertContainer
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldInk
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.MedicalBlue

private enum class DragSourceSide {
    ARABIC,
    ENGLISH
}

private data class ActiveDrag(
    val sourceSide: DragSourceSide,
    val termId: Int,
    val startAnchor: Offset,
    val currentPointer: Offset
)

@Composable
fun GameScreen(
    state: GameUiState,
    onBackHome: () -> Unit,
    onSelectArabic: (Int) -> Unit,
    onSelectEnglish: (Int) -> Unit,
    onDragConnect: (arabicId: Int, englishId: Int) -> Unit,
    onSpeakSelected: () -> Unit,
    onSpeakTerm: (String) -> Unit,
    onShowMeaning: () -> Unit,
    onUseHint: () -> Unit,
    onChallengeFriend: () -> Unit,
    onNextScreen: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        MedicalBackgroundMotif()

        val isLargeScreen = maxWidth >= 600.dp
        val medicalFontSize = if (isLargeScreen) 24.sp else 22.sp
        val boardMaxWidth = if (isLargeScreen) 860.dp else 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isLargeScreen) 24.dp else 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = boardMaxWidth),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopClinicalHudBar(
                    state = state,
                    onExitClick = onBackHome,
                    onChallengeFriend = onChallengeFriend
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val feedback = state.feedbackBanner
                    val hint = state.activeHint
                    when {
                        feedback != null -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (feedback.isPositive) EmeraldContainer else AlertContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (feedback.isPositive) EmeraldPulse else AlertCrimson,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .testTag("feedback_banner")
                            ) {
                                Text(
                                    text = feedback.message,
                                    color = if (feedback.isPositive) EmeraldInk else Color(0xFF7F1D1D),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                        hint != null -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AmberContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, AmberWarning, RoundedCornerShape(14.dp))
                                    .testTag("hint_banner")
                            ) {
                                Text(
                                    text = "تلميح لـ «${hint.arabicText}»: ${hint.maskedPreview}",
                                    color = Color(0xFF78350F),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = if (state.isDailyChallengeMode) {
                                    state.dailyChallenge.title
                                } else {
                                    "وصّل كل مصطلح عربي في اليمين بترجمته الإنجليزية في اليسار"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Right-to-left slide transition between stages
                AnimatedContent(
                    targetState = state.currentScreen,
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(260)) { it } + fadeIn(tween(220)))
                            .togetherWith(
                                slideOutHorizontally(animationSpec = tween(260)) { -it } + fadeOut(tween(180))
                            )
                    },
                    label = "screenSlideTransition",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { _ ->
                    MatchingBoard(
                        state = state,
                        medicalFontSize = medicalFontSize,
                        isLargeScreen = isLargeScreen,
                        onSelectArabic = onSelectArabic,
                        onSelectEnglish = onSelectEnglish,
                        onDragConnect = onDragConnect,
                        onSpeakTerm = onSpeakTerm,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                AnimatedVisibility(
                    visible = state.isStageComplete,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut() + scaleOut()
                ) {
                    Button(
                        onClick = onNextScreen,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPulse,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("next_screen_button")
                    ) {
                        Text(
                            text = if (state.currentScreen >= state.totalScreens) {
                                stringResource(R.string.finish_challenge)
                            } else {
                                stringResource(R.string.next_screen)
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onSpeakSelected,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("speak_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.listen_pronunciation),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    FilledTonalButton(
                        onClick = onShowMeaning,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("show_meaning_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.show_meaning),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    FilledTonalButton(
                        onClick = onUseHint,
                        enabled = !state.isStageComplete,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(52.dp)
                            .testTag("hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.hint_action),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopClinicalHudBar(
    state: GameUiState,
    onExitClick: () -> Unit,
    onChallengeFriend: () -> Unit
) {
    val isLowTime = state.timeRemaining <= 15
    val timerColor by animateColorAsState(
        targetValue = if (isLowTime) AlertCrimson else MaterialTheme.colorScheme.primary,
        label = "timerColor"
    )
    val heartsText = buildString {
        repeat(state.hearts) { append("❤️") }
        repeat((state.maxHearts - state.hearts).coerceAtLeast(0)) { append("🤍") }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.85f),
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onExitClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("exit_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "العودة للرئيسية",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.isDailyChallengeMode) {
                            "تحدي اليوم 🩺"
                        } else {
                            stringResource(R.string.screen_progress, state.currentScreen, state.totalScreens)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "القلوب: $heartsText",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("hearts_indicator")
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onChallengeFriend)
                            .testTag("challenge_friend_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "تحدي صاحبك",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "تحدي صاحبك",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.score_label, state.score),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("score_indicator")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = timerColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.time_label, state.timeRemaining),
                        style = MaterialTheme.typography.labelLarge,
                        color = timerColor,
                        modifier = Modifier.testTag("timer_indicator")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { state.timeRemaining / 90f },
                color = timerColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun MatchingBoard(
    state: GameUiState,
    medicalFontSize: TextUnit,
    isLargeScreen: Boolean,
    onSelectArabic: (Int) -> Unit,
    onSelectEnglish: (Int) -> Unit,
    onDragConnect: (arabicId: Int, englishId: Int) -> Unit,
    onSpeakTerm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var boardCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val arabicRects = remember { mutableStateMapOf<Int, Rect>() }
    val englishRects = remember { mutableStateMapOf<Int, Rect>() }
    val arabicAnchors = remember { mutableStateMapOf<Int, Offset>() }
    val englishAnchors = remember { mutableStateMapOf<Int, Offset>() }

    var activeDrag by remember { mutableStateOf<ActiveDrag?>(null) }
    var hoveredTargetId by remember { mutableStateOf<Int?>(null) }

    val columnGap = if (isLargeScreen) 64.dp else 22.dp

    Box(
        modifier = modifier
            .onGloballyPositioned { boardCoordinates = it }
            .pointerInput(
                state.arabicTerms,
                state.englishTerms,
                state.matchedTermIds,
                state.isStageComplete
            ) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        if (state.isStageComplete) return@detectDragGestures
                        val hitArabic = arabicRects.entries.firstOrNull { (id, rect) ->
                            id !in state.matchedTermIds && rect.inflate(10f).contains(startOffset)
                        }
                        if (hitArabic != null) {
                            val anchor = arabicAnchors[hitArabic.key] ?: startOffset
                            activeDrag = ActiveDrag(
                                sourceSide = DragSourceSide.ARABIC,
                                termId = hitArabic.key,
                                startAnchor = anchor,
                                currentPointer = startOffset
                            )
                            return@detectDragGestures
                        }

                        val hitEnglish = englishRects.entries.firstOrNull { (id, rect) ->
                            id !in state.matchedTermIds && rect.inflate(10f).contains(startOffset)
                        }
                        if (hitEnglish != null) {
                            val anchor = englishAnchors[hitEnglish.key] ?: startOffset
                            activeDrag = ActiveDrag(
                                sourceSide = DragSourceSide.ENGLISH,
                                termId = hitEnglish.key,
                                startAnchor = anchor,
                                currentPointer = startOffset
                            )
                        }
                    },
                    onDrag = { change, _ ->
                        val drag = activeDrag ?: return@detectDragGestures
                        change.consume()
                        val pos = change.position
                        activeDrag = drag.copy(currentPointer = pos)

                        hoveredTargetId = when (drag.sourceSide) {
                            DragSourceSide.ARABIC ->
                                englishRects.entries.firstOrNull { (id, rect) ->
                                    id !in state.matchedTermIds && rect.inflate(24f).contains(pos)
                                }?.key
                            DragSourceSide.ENGLISH ->
                                arabicRects.entries.firstOrNull { (id, rect) ->
                                    id !in state.matchedTermIds && rect.inflate(24f).contains(pos)
                                }?.key
                        }
                    },
                    onDragEnd = {
                        val drag = activeDrag
                        val targetId = hoveredTargetId
                        if (drag != null && targetId != null) {
                            if (drag.sourceSide == DragSourceSide.ARABIC) {
                                onDragConnect(drag.termId, targetId)
                            } else {
                                onDragConnect(targetId, drag.termId)
                            }
                        }
                        activeDrag = null
                        hoveredTargetId = null
                    },
                    onDragCancel = {
                        activeDrag = null
                        hoveredTargetId = null
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(columnGap)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "المصطلح العربي 🩺",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                state.arabicTerms.forEach { term ->
                    val isMatched = term.id in state.matchedTermIds
                    val isSelected = state.selectedArabicId == term.id ||
                        (activeDrag?.sourceSide == DragSourceSide.ARABIC && activeDrag?.termId == term.id) ||
                        (activeDrag?.sourceSide == DragSourceSide.ENGLISH && hoveredTargetId == term.id)
                    val isWrongFlash = state.wrongFlashLink?.arabicTermId == term.id

                    TermCard(
                        text = term.arabic,
                        emojiBadge = term.iconEmoji,
                        isEnglish = false,
                        fontSize = medicalFontSize,
                        isMatched = isMatched,
                        isSelected = isSelected,
                        isWrongFlash = isWrongFlash,
                        onClick = { onSelectArabic(term.id) },
                        onSpeakClick = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("arabic_card_${term.id}")
                            .onGloballyPositioned { coords ->
                                val parent = boardCoordinates ?: return@onGloballyPositioned
                                val topLeft = parent.localPositionOf(coords, Offset.Zero)
                                val rect = Rect(
                                    left = topLeft.x,
                                    top = topLeft.y,
                                    right = topLeft.x + coords.size.width,
                                    bottom = topLeft.y + coords.size.height
                                )
                                arabicRects[term.id] = rect
                                arabicAnchors[term.id] = Offset(rect.left, rect.center.y)
                            }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Medical Term 🧬",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                state.englishTerms.forEach { term ->
                    val isMatched = term.id in state.matchedTermIds
                    val isSelected = state.selectedEnglishId == term.id ||
                        (activeDrag?.sourceSide == DragSourceSide.ENGLISH && activeDrag?.termId == term.id) ||
                        (activeDrag?.sourceSide == DragSourceSide.ARABIC && hoveredTargetId == term.id)
                    val isWrongFlash = state.wrongFlashLink?.englishTermId == term.id

                    TermCard(
                        text = term.english,
                        emojiBadge = null,
                        isEnglish = true,
                        fontSize = medicalFontSize,
                        isMatched = isMatched,
                        isSelected = isSelected,
                        isWrongFlash = isWrongFlash,
                        onClick = { onSelectEnglish(term.id) },
                        onSpeakClick = { onSpeakTerm(term.english) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("english_card_${term.id}")
                            .onGloballyPositioned { coords ->
                                val parent = boardCoordinates ?: return@onGloballyPositioned
                                val topLeft = parent.localPositionOf(coords, Offset.Zero)
                                val rect = Rect(
                                    left = topLeft.x,
                                    top = topLeft.y,
                                    right = topLeft.x + coords.size.width,
                                    bottom = topLeft.y + coords.size.height
                                )
                                englishRects[term.id] = rect
                                englishAnchors[term.id] = Offset(rect.right, rect.center.y)
                            }
                    )
                }
            }
        }

        // Thick, curved Medical Blue / Green / Red lines overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            state.matchedTermIds.forEach { matchedId ->
                val start = arabicAnchors[matchedId]
                val end = englishAnchors[matchedId]
                if (start != null && end != null) {
                    drawCurvedMatchLine(
                        start = start,
                        end = end,
                        color = EmeraldPulse,
                        strokeWidth = 10f
                    )
                }
            }

            val wrong = state.wrongFlashLink
            if (wrong != null) {
                val start = arabicAnchors[wrong.arabicTermId]
                val end = englishAnchors[wrong.englishTermId]
                if (start != null && end != null) {
                    drawCurvedMatchLine(
                        start = start,
                        end = end,
                        color = AlertCrimson,
                        strokeWidth = 10f
                    )
                }
            }

            val drag = activeDrag
            if (drag != null) {
                val snapEnd = when {
                    hoveredTargetId != null && drag.sourceSide == DragSourceSide.ARABIC ->
                        englishAnchors[hoveredTargetId] ?: drag.currentPointer
                    hoveredTargetId != null && drag.sourceSide == DragSourceSide.ENGLISH ->
                        arabicAnchors[hoveredTargetId] ?: drag.currentPointer
                    else -> drag.currentPointer
                }
                drawCurvedMatchLine(
                    start = drag.startAnchor,
                    end = snapEnd,
                    color = MedicalBlue,
                    strokeWidth = 10f,
                    isDashed = hoveredTargetId == null
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCurvedMatchLine(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float,
    isDashed: Boolean = false
) {
    val midX = (start.x + end.x) / 2f
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(
            midX, start.y,
            midX, end.y,
            end.x, end.y
        )
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            pathEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(18f, 12f)) else null
        )
    )
    drawCircle(color = color, radius = 11f, center = start)
    drawCircle(color = color, radius = 11f, center = end)
}

@Composable
private fun TermCard(
    text: String,
    emojiBadge: String?,
    isEnglish: Boolean,
    fontSize: TextUnit,
    isMatched: Boolean,
    isSelected: Boolean,
    isWrongFlash: Boolean,
    onClick: () -> Unit,
    onSpeakClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isWrongFlash -> AlertContainer
            isMatched -> EmeraldContainer
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isWrongFlash -> AlertCrimson
            isMatched -> EmeraldPulse
            isSelected -> MedicalBlue
            else -> MaterialTheme.colorScheme.outline
        },
        label = "cardBorder"
    )
    val borderWidth = if (isSelected || isMatched || isWrongFlash) 2.dp else 1.2.dp

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        shadowElevation = if (isSelected) 5.dp else 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = !isMatched, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            AdaptiveMedicalTermText(
                text = text,
                isEnglish = isEnglish,
                baseFontSize = fontSize,
                color = when {
                    isWrongFlash -> Color(0xFF7F1D1D)
                    isMatched -> EmeraldInk
                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (emojiBadge != null) 16.dp else 4.dp,
                        end = if (onSpeakClick != null) 28.dp else 4.dp
                    )
            )

            if (emojiBadge != null && !isMatched) {
                Text(
                    text = emojiBadge,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(1.dp)
                )
            }

            if (isMatched) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "إجابة صحيحة",
                    tint = EmeraldPulse,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(18.dp)
                )
            }

            if (onSpeakClick != null) {
                IconButton(
                    onClick = onSpeakClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "نطق $text",
                        tint = if (isMatched) EmeraldInk else MedicalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
