package com.kaitech.core.presentation.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

/**
 * Created by Mahmoud Mousa on 12/03/2026
 */
interface CoroutineExecutor {
    val coroutineScope: CoroutineScope
    
    fun launchCoroutine(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        block: suspend CoroutineScope.() -> Unit
    ): Job = coroutineScope.launch(context = dispatcher, block = block)
    
    fun <T> execute(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        operation: suspend () -> T,
        onResult: (T) -> Unit
    ) {
        launchCoroutine(dispatcher) {
            val result = operation()
            onResult(result)
        }
    }
    
    fun <T> executeWithErrorHandling(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        operation: suspend () -> T,
        onSuccess: (T) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        launchCoroutine(dispatcher) {
            try {
                val result = operation()
                onSuccess(result)
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    suspend fun <T, R> parallel(
        operation1: suspend () -> T,
        operation2: suspend () -> R
    ): Pair<T, R> {
        val deferred1 = coroutineScope.async { operation1() }
        val deferred2 = coroutineScope.async { operation2() }
        return deferred1.await() to deferred2.await()
    }

    suspend fun <T> parallelAll(
        operations: List<suspend () -> T>
    ): List<T> {
        return operations.map { operation ->
            coroutineScope.async { operation() }
        }.awaitAll()
    }
}