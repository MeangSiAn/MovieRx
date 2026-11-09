package com.mosstis.movierx.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataBaseStateResponse(
    @SerialName("movies") val moviesCount: Int,
    @SerialName("movies_pending") val moviesPendingCount: Int,
    @SerialName("movies_with_ott") val moviesWithOttCount: Int,
    @SerialName("providers") val providersCount: Int,
    @SerialName("sync") val sync: SyncResponse,
)

@Serializable
data class SyncResponse(
    @SerialName("running") val isRunning: Boolean,
    @SerialName("last_started") val lastStarted: String? = null,
    @SerialName("last_finished") val lastFinished: String? = null,
    @SerialName("last_stats") val lastStats: SyncStatsResponse? = null,
    @SerialName("last_error") val lastError: String? = null,
)

@Serializable
data class SyncStatsResponse(
    @SerialName("failed") val failedCount: Int,
    @SerialName("cleaned") val cleanedCount: Int,
    @SerialName("removed") val removedCount: Int,
    @SerialName("seconds") val durationSeconds: Int,
    @SerialName("detailed") val detailedCount: Int,
    @SerialName("discovered") val discoveredCount: Int,
)
