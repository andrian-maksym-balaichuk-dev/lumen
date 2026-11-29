package sk.mpage.lumen.core.testing.repository

import sk.mpage.lumen.core.common.result.AppResult
import sk.mpage.lumen.core.domain.game.ActiveGame
import sk.mpage.lumen.core.domain.game.ActiveGameLoad
import sk.mpage.lumen.core.domain.repository.ActiveGameRepository

public class FakeActiveGameRepository(
    public var stored: ActiveGame? = null,
    public var unreadable: Boolean = false,
) : ActiveGameRepository {
    public var saves: Int = 0
        private set

    override suspend fun load(): ActiveGameLoad =
        when {
            unreadable -> ActiveGameLoad.Unreadable
            else -> stored?.let(ActiveGameLoad::Found) ?: ActiveGameLoad.None
        }

    override suspend fun save(game: ActiveGame): AppResult<Unit> {
        saves++
        stored = game
        return AppResult.Success(Unit)
    }

    override suspend fun clear() {
        stored = null
        unreadable = false
    }
}
