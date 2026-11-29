package sk.mpage.lumen.core.data.game

import androidx.core.util.AtomicFile
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import sk.mpage.lumen.core.common.result.AppResult
import sk.mpage.lumen.core.domain.game.ActiveGame
import sk.mpage.lumen.core.domain.game.ActiveGameLoad
import sk.mpage.lumen.core.domain.game.FeedSnapshot
import sk.mpage.lumen.core.domain.game.QuizPhase
import sk.mpage.lumen.core.domain.game.QuizState
import sk.mpage.lumen.core.model.GameMode
import sk.mpage.lumen.core.model.QuestionAttempt
import sk.mpage.lumen.core.testing.data.TestData
import java.io.File
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@RunWith(RobolectricTestRunner::class)
class FileActiveGameRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private var boot = 7

    private fun TestScope.repository() =
        FileActiveGameRepository(
            { AtomicFile(File(folder.root, "active_game.json")) },
            { boot },
            StandardTestDispatcher(testScheduler),
        )

    @Test
    fun `nothing is stored before the first save`() =
        runTest {
            assertEquals(ActiveGameLoad.None, repository().load())
        }

    @Test
    fun `a marathon with more than 300 answers comes back complete`() =
        runTest {
            val game = marathon(attempts = 320)

            assertEquals(AppResult.Success(Unit), repository().save(game))
            val loaded = assertIs<ActiveGameLoad.Found>(repository().load()).game

            assertEquals(game, loaded)
            assertEquals(320, loaded.state.attempts.size)
            assertEquals(
                game.state.attempts.map { it.question.options },
                loaded.state.attempts.map { it.question.options },
            )
            assertEquals(game.state.attempts.map { it.timeSpentMs }, loaded.state.attempts.map { it.timeSpentMs })
        }

    @Test
    fun `a checkpoint from another boot is not trusted`() =
        runTest {
            repository().save(marathon(attempts = 3))
            boot = 8

            assertEquals(ActiveGameLoad.Unreadable, repository().load())
        }

    @Test
    fun `a corrupt file is reported instead of crashing`() =
        runTest {
            File(folder.root, "active_game.json").writeText("{not json")

            assertEquals(ActiveGameLoad.Unreadable, repository().load())
        }

    @Test
    fun `clearing removes the checkpoint`() =
        runTest {
            val repository = repository()
            repository.save(marathon(attempts = 1))

            repository.clear()

            assertEquals(ActiveGameLoad.None, repository.load())
        }

    private fun marathon(attempts: Int): ActiveGame {
        val questions = TestData.questions(attempts + 1)
        return ActiveGame(
            state =
                QuizState(
                    config = TestData.classicConfig.copy(mode = GameMode.MARATHON),
                    gameUuid = "game-1",
                    attempts =
                        questions.take(attempts).mapIndexed { index, question ->
                            QuestionAttempt(
                                position = index + 1,
                                question = question,
                                selectedAnswer = question.correctAnswer,
                                isCorrect = true,
                                timeSpentMs = 1_000L + index,
                                answeredAt = Instant.EPOCH.plusSeconds(index.toLong()),
                            )
                        },
                    firstShownAtMs = 100,
                    phase = QuizPhase.Answering(questions.last(), attempts + 1, 5_000, 20_000),
                ),
            feed = FeedSnapshot(questions.takeLast(1), questions.map { it.id }),
        )
    }
}
