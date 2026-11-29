package sk.mpage.lumen.core.domain.game

import kotlinx.serialization.Serializable

@Serializable
public data class ActiveGame(
    val state: QuizState,
    val feed: FeedSnapshot,
)

public sealed interface ActiveGameLoad {
    public data object None : ActiveGameLoad

    public data class Found(
        val game: ActiveGame,
    ) : ActiveGameLoad

    public data object Unreadable : ActiveGameLoad
}
