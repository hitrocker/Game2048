package com.hitrocker.game2048.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.hitrocker.game2048.game.GridSize
import kotlinx.coroutines.tasks.await

/** One row of a leaderboard: a player's best score for a given board size. */
data class LeaderboardEntry(
    val uid: String,
    val name: String,
    val score: Int
)

/**
 * Reads and writes per-size global leaderboards in Cloud Firestore.
 *
 * Layout: `leaderboards/{sizeLabel}/entries/{uid}`, one document per player holding their best
 * score for that size. Storing by uid means a player only ever occupies a single row per board,
 * which is overwritten whenever they beat their own record.
 */
class LeaderboardRepository {

    private companion object {
        /** Longest display name stored; must match the limit in firestore.rules. */
        const val MAX_NAME_LENGTH = 20
    }

    private val db = FirebaseFirestore.getInstance()

    private fun entries(size: GridSize) =
        db.collection("leaderboards").document(size.label).collection("entries")

    /**
     * Records [score] as the player's best for [size] under their [uid], but never lowers it.
     *
     * Runs in a transaction so a lower local best (a reinstall, a second device, a fresh guest
     * session) can't overwrite a higher score already on the leaderboard. If the stored score is
     * already as high, only the display name is refreshed, and only when it changed. The Firestore
     * security rules (firestore.rules) enforce the same "only goes up" rule on the server.
     */
    suspend fun submitScore(size: GridSize, uid: String, name: String, score: Int) {
        val trimmedName = name.take(MAX_NAME_LENGTH)
        val doc = entries(size).document(uid)
        db.runTransaction { transaction ->
            val existing = transaction.get(doc)
            val storedScore = existing.getLong("bestScore")
            when {
                storedScore == null || score > storedScore -> transaction.set(
                    doc,
                    mapOf(
                        "name" to trimmedName,
                        "bestScore" to score,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                existing.getString("name") != trimmedName -> transaction.update(
                    doc,
                    mapOf(
                        "name" to trimmedName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                else -> Unit // Stored score is already at least this high and the name matches.
            }
            null
        }.await()
    }

    /** Deletes the player's entry for [size] (used when a user deletes their account). */
    suspend fun deleteEntry(size: GridSize, uid: String) {
        entries(size).document(uid).delete().await()
    }

    /** Fetches the top [limit] scores for [size], highest first. */
    suspend fun topScores(size: GridSize, limit: Long = 50): List<LeaderboardEntry> {
        val snapshot = entries(size)
            .orderBy("bestScore", Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .await()
        return snapshot.documents.map { doc ->
            LeaderboardEntry(
                uid = doc.id,
                name = doc.getString("name") ?: "Guest",
                score = (doc.getLong("bestScore") ?: 0L).toInt()
            )
        }
    }
}
