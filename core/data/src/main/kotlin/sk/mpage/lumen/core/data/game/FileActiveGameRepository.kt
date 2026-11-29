package sk.mpage.lumen.core.data.game

import android.content.Context
import android.provider.Settings
import androidx.core.util.AtomicFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import sk.mpage.lumen.core.common.dispatcher.Dispatcher
import sk.mpage.lumen.core.common.dispatcher.LumenDispatcher
import sk.mpage.lumen.core.common.result.AppResult
import sk.mpage.lumen.core.common.result.DataError
import sk.mpage.lumen.core.domain.game.ActiveGame
import sk.mpage.lumen.core.domain.game.ActiveGameLoad
import sk.mpage.lumen.core.domain.repository.ActiveGameRepository
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class FileActiveGameRepository(
    fileProvider: () -> AtomicFile,
    private val bootCount: () -> Int,
    private val io: CoroutineDispatcher,
) : ActiveGameRepository {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @Dispatcher(LumenDispatcher.IO) io: CoroutineDispatcher,
    ) : this(
        fileProvider = { AtomicFile(File(context.filesDir, FILE_NAME)) },
        bootCount = { Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0) },
        io = io,
    )

    private val file by lazy(fileProvider)
    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun load(): ActiveGameLoad =
        withContext(io) {
            mutex.withLock {
                val bytes =
                    try {
                        file.readFully()
                    } catch (_: FileNotFoundException) {
                        return@withLock ActiveGameLoad.None
                    } catch (_: IOException) {
                        return@withLock ActiveGameLoad.Unreadable
                    }
                val checkpoint =
                    try {
                        json.decodeFromString(Checkpoint.serializer(), bytes.decodeToString())
                    } catch (_: SerializationException) {
                        return@withLock ActiveGameLoad.Unreadable
                    } catch (_: IllegalArgumentException) {
                        return@withLock ActiveGameLoad.Unreadable
                    }
                if (checkpoint.version != VERSION || checkpoint.bootCount != bootCount()) {
                    ActiveGameLoad.Unreadable
                } else {
                    ActiveGameLoad.Found(checkpoint.game)
                }
            }
        }

    override suspend fun save(game: ActiveGame): AppResult<Unit> =
        withContext(io) {
            mutex.withLock {
                val bytes = json.encodeToString(Checkpoint.serializer(), Checkpoint(VERSION, bootCount(), game))
                val stream =
                    try {
                        file.startWrite()
                    } catch (_: IOException) {
                        return@withLock AppResult.Failure(DataError.Storage)
                    }
                try {
                    stream.write(bytes.encodeToByteArray())
                    file.finishWrite(stream)
                    AppResult.Success(Unit)
                } catch (_: IOException) {
                    file.failWrite(stream)
                    AppResult.Failure(DataError.Storage)
                }
            }
        }

    override suspend fun clear() {
        withContext(io) { mutex.withLock { file.delete() } }
    }

    @Serializable
    private data class Checkpoint(
        val version: Int,
        val bootCount: Int,
        val game: ActiveGame,
    )

    private companion object {
        const val FILE_NAME = "active_game.json"
        const val VERSION = 1
    }
}
