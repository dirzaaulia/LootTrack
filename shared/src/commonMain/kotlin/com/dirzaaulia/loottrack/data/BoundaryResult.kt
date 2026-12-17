package com.dirzaaulia.loottrack.data

import kotlinx.coroutines.CancellationException

// This repository boundary returns failures while preserving structured cancellation.
@Suppress("TooGenericExceptionCaught")
internal suspend inline fun <T> boundaryResult(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: Exception) {
    Result.failure(error)
}
