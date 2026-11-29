package sk.mpage.lumen.feature.game.play

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import sk.mpage.lumen.core.designsystem.component.AnswerState
import sk.mpage.lumen.core.designsystem.theme.LumoraTheme
import sk.mpage.lumen.core.model.Difficulty
import sk.mpage.lumen.core.model.QuestionType
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class GameScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<GameAction>()

    @Test
    fun `tapping an option sends it with the presentation id`() {
        show(playing())

        compose.onNodeWithText("Question 1?").assertIsDisplayed()
        compose
            .onNodeWithContentDescription("Option B, Paris")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assert(hasClickAction())
            .performClick()

        assertEquals(GameAction.OptionTapped("Paris", 7), actions.filterIsInstance<GameAction.OptionTapped>().single())
    }

    @Test
    fun `a wrong answer is announced with the correct one`() {
        show(
            playing(
                acceptsAnswers = false,
                feedback = Feedback.Wrong("Paris"),
                states = listOf(AnswerState.WRONG, AnswerState.REVEALED_CORRECT, AnswerState.DISABLED),
            ),
        )

        compose.onNodeWithContentDescription("Wrong. Correct answer: Paris").assertExists()
        compose.onNodeWithContentDescription("Option A, Rome").assertIsNotEnabled()
    }

    @Test
    fun `the close button asks to quit`() {
        var closed = false
        show(playing(), onClose = { closed = true })

        compose.onNodeWithContentDescription("Close game").performClick()

        assertEquals(true, closed)
    }

    private fun show(
        state: GameUiState,
        onClose: () -> Unit = {},
    ) {
        compose.setContent {
            LumoraTheme(darkTheme = false, reduceMotion = true) {
                GameScreen(state = state, remainingMs = { 9_000 }, onAction = { actions += it }, onClose = onClose)
            }
        }
    }

    private fun playing(
        acceptsAnswers: Boolean = true,
        feedback: Feedback? = null,
        states: List<AnswerState> = List(3) { AnswerState.IDLE },
    ) = GameUiState.Playing(
        position = 1,
        total = 10,
        categoryName = "Geography",
        difficulty = Difficulty.EASY,
        type = QuestionType.MULTIPLE_CHOICE,
        text = "Question 1?",
        presentationId = 7,
        options =
            persistentListOf(
                OptionUi("Rome", states[0]),
                OptionUi("Paris", states[1]),
                OptionUi("Oslo", states[2]),
            ),
        acceptsAnswers = acceptsAnswers,
        feedback = feedback,
    )
}
