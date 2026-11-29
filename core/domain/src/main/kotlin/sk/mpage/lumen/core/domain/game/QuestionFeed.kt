package sk.mpage.lumen.core.domain.game

import kotlinx.serialization.Serializable
import sk.mpage.lumen.core.common.result.DataError
import sk.mpage.lumen.core.model.Question

public interface QuestionFeed {
    public suspend fun next(): FeedResult

    public suspend fun snapshot(): FeedSnapshot

    public fun close()
}

@Serializable
public data class FeedSnapshot(
    val buffered: List<Question> = emptyList(),
    val seenIds: List<String> = emptyList(),
)

public sealed interface FeedResult {
    public data class Next(
        val question: Question,
    ) : FeedResult

    public data class Failed(
        val error: DataError,
    ) : FeedResult

    public data object Exhausted : FeedResult
}
