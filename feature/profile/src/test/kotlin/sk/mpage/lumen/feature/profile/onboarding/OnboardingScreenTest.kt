package sk.mpage.lumen.feature.profile.onboarding

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import sk.mpage.lumen.core.designsystem.theme.LumoraTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class OnboardingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val actions = mutableListOf<OnboardingAction>()

    @Test
    fun `get started stays disabled until a name is valid`() {
        show(OnboardingUiState())
        compose.onNodeWithText("Get started").assertIsNotEnabled()

        compose.onNodeWithText("Your name").performTextInput("Ada")

        assertEquals(OnboardingAction.NameChanged("Ada"), actions.last())
    }

    @Test
    fun `a valid name can be submitted`() {
        show(OnboardingUiState(name = "Ada"))

        compose
            .onNodeWithText("Get started")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()

        assertEquals(OnboardingAction.Submit, actions.last())
    }

    @Test
    fun `not now on the reminder step leaves reminders off`() {
        show(OnboardingUiState(step = OnboardingStep.REMINDERS))

        compose.onNodeWithText("Not now").performScrollTo().performClick()

        assertEquals(OnboardingAction.RemindersAnswered(allowed = false), actions.last())
    }

    private fun show(state: OnboardingUiState) {
        compose.setContent {
            LumoraTheme(darkTheme = false) {
                OnboardingScreen(state = state, onAction = { actions += it })
            }
        }
    }
}
