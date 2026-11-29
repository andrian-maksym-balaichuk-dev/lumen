package sk.mpage.lumen.feature.history.list

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import sk.mpage.lumen.core.designsystem.theme.LumoraTheme
import sk.mpage.lumen.core.model.Difficulty
import sk.mpage.lumen.core.model.EndReason
import sk.mpage.lumen.core.model.GameMode
import sk.mpage.lumen.core.model.HistoryFilter
import sk.mpage.lumen.core.model.QuestionType
import sk.mpage.lumen.core.model.QuizConfig
import sk.mpage.lumen.core.model.QuizSession
import java.time.Instant
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class HistoryScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `an empty history links to a new quiz`() {
        var started = false
        compose.setContent {
            LumoraTheme(darkTheme = false) {
                HistoryScreen(
                    state = HistoryUiState.Empty,
                    onAction = {},
                    onStartQuiz = { started = true },
                    onOpenSession = {},
                )
            }
        }

        compose.onNodeWithText("No quizzes yet").assertIsDisplayed()
        compose.onNodeWithText("Start a quiz").performClick()

        assertTrue(started)
    }

    @Test
    fun `the newest game sits under today and opens its detail`() {
        val opened = mutableListOf<Long>()
        val today = LocalDate.of(2026, 11, 26)
        compose.setContent {
            LumoraTheme(darkTheme = false) {
                HistoryScreen(
                    state =
                        HistoryUiState.Content(
                            HistoryFilter.Default,
                            persistentListOf(),
                            persistentListOf(
                                HistoryListItem.DayHeader(today, DayLabel.TODAY),
                                HistoryListItem.Session(session(42, today)),
                            ),
                        ),
                    onAction = {},
                    onStartQuiz = {},
                    onOpenSession = { opened += it },
                )
            }
        }

        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithText("8/10").performClick()

        assertEquals(listOf(42L), opened)
    }

    private fun session(
        id: Long,
        date: LocalDate,
    ) = QuizSession(
        id = id,
        config = QuizConfig(GameMode.CLASSIC, null, "", Difficulty.ANY, QuestionType.MULTIPLE_CHOICE),
        startedAt = Instant.EPOCH,
        finishedAt = Instant.EPOCH,
        localDate = date,
        durationSeconds = 60,
        answerTimeMs = 30_000,
        totalQuestions = 10,
        correctCount = 8,
        wrongCount = 2,
        timeoutCount = 0,
        scorePercent = 80,
        averageAnswerMs = 3_000,
        endReason = EndReason.COMPLETED,
    )
}
