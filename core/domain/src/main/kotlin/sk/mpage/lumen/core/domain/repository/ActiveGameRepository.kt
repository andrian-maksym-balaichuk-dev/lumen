package sk.mpage.lumen.core.domain.repository

import sk.mpage.lumen.core.common.result.AppResult
import sk.mpage.lumen.core.domain.game.ActiveGame
import sk.mpage.lumen.core.domain.game.ActiveGameLoad

public interface ActiveGameRepository {
    public suspend fun load(): ActiveGameLoad

    public suspend fun save(game: ActiveGame): AppResult<Unit>

    public suspend fun clear()
}
