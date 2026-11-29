package sk.mpage.lumen.core.testing

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import sk.mpage.lumen.core.common.time.MonotonicClock

@OptIn(ExperimentalCoroutinesApi::class)
public class TestMonotonicClock(
    private val scheduler: TestCoroutineScheduler,
) : MonotonicClock {
    override fun elapsedRealtimeMs(): Long = scheduler.currentTime
}
