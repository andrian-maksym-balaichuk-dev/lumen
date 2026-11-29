package sk.mpage.lumen.feature.game.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import sk.mpage.lumen.core.designsystem.component.AnswerOptionCard
import sk.mpage.lumen.core.designsystem.component.AnswerState
import sk.mpage.lumen.core.designsystem.component.GlassSurface
import sk.mpage.lumen.core.designsystem.icon.LumoraIcons
import sk.mpage.lumen.core.designsystem.layout.LumoraFlex
import sk.mpage.lumen.core.designsystem.layout.LumoraWindow
import sk.mpage.lumen.core.designsystem.theme.Lumora
import sk.mpage.lumen.core.model.Difficulty
import sk.mpage.lumen.core.model.QuestionType
import sk.mpage.lumen.core.ui.categoryDisplayName
import sk.mpage.lumen.feature.game.R
import sk.mpage.lumen.feature.game.play.Feedback
import sk.mpage.lumen.feature.game.play.GameUiState
import sk.mpage.lumen.feature.game.play.OptionUi

@Composable
internal fun QuestionContent(
    state: GameUiState.Playing,
    onOptionTapped: (String) -> Unit,
    onShown: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = Lumora.motion
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(state.feedback) {
        when (state.feedback) {
            Feedback.Correct -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            is Feedback.Wrong, is Feedback.TimedOut -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
            null -> Unit
        }
    }
    val currentOnShown by rememberUpdatedState(onShown)
    LaunchedEffect(state.presentationId) {
        if (!motion.isReduced) delay(motion.optionStaggerMs.toLong() * (state.options.size - 1) + ENTER_SETTLE_MS)
        withFrameNanos {}
        currentOnShown()
    }
    FeedbackAnnouncement(state.feedback)
    val compact = LumoraWindow.isCompactHeight
    LumoraFlex(
        itemsFor = { columns ->
            val sideBySide = compact && columns >= 2
            listOf(
                {
                    Column(verticalArrangement = Arrangement.spacedBy(Lumora.spacing.lg)) {
                        QuestionText(state)
                        if (sideBySide) state.feedback?.let { FeedbackRow(it, onNext) }
                    }
                },
                { Options(state, onOptionTapped, onNext, grid = compact, showFeedback = !sideBySide) },
            )
        },
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Lumora.spacing.gutterCompact, vertical = Lumora.spacing.lg),
    )
}

@Composable
private fun FeedbackAnnouncement(feedback: Feedback?) {
    val text =
        when (feedback) {
            null -> {
                ""
            }

            Feedback.Correct -> {
                stringResource(R.string.game_feedback_correct_title)
            }

            is Feedback.Wrong -> {
                stringResource(R.string.game_feedback_wrong_title) + ". " +
                    stringResource(R.string.game_feedback_answer, feedback.correctAnswer)
            }

            is Feedback.TimedOut -> {
                stringResource(R.string.game_feedback_timeout_title) + ". " +
                    stringResource(R.string.game_feedback_answer, feedback.correctAnswer)
            }
        }
    Box(
        Modifier.size(Lumora.spacing.xxs).clearAndSetSemantics {
            contentDescription = text
            liveRegion = LiveRegionMode.Assertive
        },
    )
}

@Composable
private fun QuestionText(state: GameUiState.Playing) {
    val motion = Lumora.motion
    AnimatedContent(
        targetState = state,
        contentKey = { it.presentationId },
        transitionSpec = {
            (fadeIn(motion.questionChange()) + slideInHorizontally(motion.questionChange()) { it / 4 })
                .togetherWith(fadeOut(motion.questionChange()))
        },
        label = "Question",
    ) { shown -> QuestionTextContent(shown) }
}

@Composable
private fun QuestionTextContent(state: GameUiState.Playing) {
    Column(verticalArrangement = Arrangement.spacedBy(Lumora.spacing.sm)) {
        Text(
            text =
                "${categoryDisplayName(
                    state.categoryName,
                    LocalResources.current,
                )} · ${difficultyLabel(state.difficulty)}".uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = state.text,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun Options(
    state: GameUiState.Playing,
    onOptionTapped: (String) -> Unit,
    onNext: () -> Unit,
    grid: Boolean,
    showFeedback: Boolean,
) {
    val gap = if (grid) Lumora.spacing.sm else Lumora.spacing.md
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        val perRow = if (state.type == QuestionType.TRUE_FALSE || grid) 2 else 1
        state.options.withIndex().chunked(perRow).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { (index, option) ->
                    Option(
                        state = state,
                        index = index,
                        option = option,
                        onOptionTapped = onOptionTapped,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        compact = grid,
                        minHeight =
                            when {
                                grid -> Lumora.sizes.md
                                state.type == QuestionType.TRUE_FALSE -> Lumora.sizes.huge
                                else -> Lumora.sizes.xl
                            },
                    )
                }
            }
        }
        if (showFeedback) state.feedback?.let { FeedbackRow(it, onNext) }
    }
}

@Composable
private fun Option(
    state: GameUiState.Playing,
    index: Int,
    option: OptionUi,
    onOptionTapped: (String) -> Unit,
    modifier: Modifier,
    minHeight: Dp,
    compact: Boolean,
) {
    val motion = Lumora.motion
    val entrance = remember(state.presentationId) { Animatable(if (motion.isReduced) 1f else 0f) }
    LaunchedEffect(state.presentationId) {
        delay(motion.optionStaggerMs.toLong() * index)
        entrance.animateTo(1f, motion.optionEnter())
    }
    val letter = ('A' + index).toString()
    AnswerOptionCard(
        letter = letter,
        text = option.text,
        state = option.state,
        onClick = { onOptionTapped(option.text) },
        enabled = state.acceptsAnswers,
        description = stringResource(R.string.game_option_description, letter, option.text),
        stateDescription =
            when (option.state) {
                AnswerState.CORRECT -> stringResource(R.string.game_option_correct)
                AnswerState.WRONG -> stringResource(R.string.game_option_wrong)
                AnswerState.REVEALED_CORRECT -> stringResource(R.string.game_option_revealed)
                AnswerState.IDLE, AnswerState.DISABLED -> null
            },
        minHeight = minHeight,
        compact = compact,
        modifier =
            modifier.graphicsLayer {
                alpha = entrance.value
                translationY = (1f - entrance.value) * ENTER_OFFSET.toPx()
            },
    )
}

@Composable
private fun FeedbackRow(
    feedback: Feedback,
    onNext: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val (icon, tint) =
        when (feedback) {
            Feedback.Correct -> LumoraIcons.CheckCircle to Lumora.colors.success
            is Feedback.Wrong -> LumoraIcons.Cancel to scheme.error
            is Feedback.TimedOut -> LumoraIcons.TimerOff to Lumora.colors.warning
        }
    val title =
        when (feedback) {
            Feedback.Correct -> stringResource(R.string.game_feedback_correct_title)
            is Feedback.Wrong -> stringResource(R.string.game_feedback_wrong_title)
            is Feedback.TimedOut -> stringResource(R.string.game_feedback_timeout_title)
        }
    val answer =
        when (feedback) {
            Feedback.Correct -> null
            is Feedback.Wrong -> feedback.correctAnswer
            is Feedback.TimedOut -> feedback.correctAnswer
        }
    GlassSurface(material = Lumora.glass.frost, shape = MaterialTheme.shapes.large) {
        Row(
            modifier = Modifier.padding(Lumora.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Lumora.spacing.md),
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(Lumora.sizes.sm),
            )
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
                if (answer != null) {
                    Text(
                        text = stringResource(R.string.game_feedback_answer, answer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurface,
                    )
                }
            }
            FilledTonalButton(onClick = onNext) {
                Text(stringResource(R.string.game_next))
                Icon(
                    painter = painterResource(LumoraIcons.ArrowForward),
                    contentDescription = null,
                    modifier = Modifier.padding(start = Lumora.spacing.xs).size(Lumora.sizes.xxs),
                )
            }
        }
    }
}

@Composable
private fun difficultyLabel(difficulty: Difficulty): String =
    when (difficulty) {
        Difficulty.EASY -> stringResource(R.string.game_difficulty_easy)
        Difficulty.MEDIUM -> stringResource(R.string.game_difficulty_medium)
        Difficulty.HARD -> stringResource(R.string.game_difficulty_hard)
        Difficulty.ANY -> ""
    }

private const val ENTER_SETTLE_MS = 300L
private val ENTER_OFFSET = 24.dp
