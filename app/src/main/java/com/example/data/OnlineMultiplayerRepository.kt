package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Clean backend-agnostic contract for real-time Online Multiplayer rooms.
 *
 * Server-side answer verification is intentionally enforced by the contract:
 * clients receive only revealed hints and never the secret answer before a round ends.
 * Swap [UnconfiguredOnlineMultiplayerRepository] with a Firebase Firestore + Cloud Functions
 * or Supabase Realtime implementation once cloud provisioning is enabled.
 */
enum class RoomStatus {
    WAITING,
    IN_PROGRESS,
    FINISHED
}

data class RoomPlayer(
    val uid: String,
    val displayName: String,
    val score: Int = 0,
    val isHost: Boolean = false,
    val connected: Boolean = true
)

data class OnlineRoom(
    val roomCode: String,
    val hostUid: String,
    val status: RoomStatus,
    val totalRounds: Int,
    val currentRound: Int,
    val currentTurnUid: String,
    val revealedHintCount: Int,
    val visibleHints: List<String>,
    val players: List<RoomPlayer>,
    val categoryId: String?
)

data class OnlineGuessResult(
    val correct: Boolean,
    val earnedPoints: Int,
    val revealedAnswer: String?
)

interface OnlineMultiplayerRepository {
    val isBackendConfigured: Boolean

    fun observeRoom(roomCode: String): Flow<OnlineRoom?>
    suspend fun createRoom(displayName: String, totalRounds: Int, categoryId: String?): Result<OnlineRoom>
    suspend fun joinRoom(roomCode: String, displayName: String): Result<OnlineRoom>
    suspend fun startMatch(roomCode: String): Result<Unit>
    suspend fun requestNextHint(roomCode: String): Result<Unit>
    suspend fun submitGuess(roomCode: String, guess: String): Result<OnlineGuessResult>
    suspend fun leaveRoom(roomCode: String): Result<Unit>
}

class UnconfiguredOnlineMultiplayerRepository : OnlineMultiplayerRepository {
    override val isBackendConfigured: Boolean = false

    override fun observeRoom(roomCode: String): Flow<OnlineRoom?> = emptyFlow()

    private fun unavailable(): Result<Nothing> = Result.failure(
        IllegalStateException("Online multiplayer backend is not configured yet.")
    )

    override suspend fun createRoom(
        displayName: String,
        totalRounds: Int,
        categoryId: String?
    ): Result<OnlineRoom> = unavailable()

    override suspend fun joinRoom(roomCode: String, displayName: String): Result<OnlineRoom> =
        unavailable()

    override suspend fun startMatch(roomCode: String): Result<Unit> = unavailable()

    override suspend fun requestNextHint(roomCode: String): Result<Unit> = unavailable()

    override suspend fun submitGuess(roomCode: String, guess: String): Result<OnlineGuessResult> =
        unavailable()

    override suspend fun leaveRoom(roomCode: String): Result<Unit> = unavailable()
}
