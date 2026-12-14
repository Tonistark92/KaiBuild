package tech.techouse.kaibuild.core.domain.util.coroutine

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.EmptyCoroutineContext

interface CoroutineExecutor {
    val coroutineScope: CoroutineScope

    fun launchCoroutine(
        dispatcher: CoroutineDispatcher? = null,
        start: CoroutineStart = CoroutineStart.DEFAULT,
        block: suspend CoroutineScope.() -> Unit,
    ): Job =
        coroutineScope.launch(
            context = dispatcher ?: EmptyCoroutineContext,
            start = start,
            block = block,
        )
}