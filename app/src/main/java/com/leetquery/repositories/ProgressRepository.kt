package com.leetquery.repositories

import android.util.Log
import com.leetquery.models.UserProgress
import com.leetquery.services.SupabaseService
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class StageProgress(
    val user_id: String,
    val stage_id: Int,
    val unlocked_at: String? = null
)

/**
 * Repository for managing user progress in Supabase.
 * Handles saving and loading tutorial progress.
 * 
 * Note: This is a simplified version that stores progress locally.
 * For full Supabase integration, implement the actual API calls.
 */
class ProgressRepository(private val supabase: SupabaseClient? = null) {
    
    companion object {
        private const val TAG = "ProgressRepository"
    }
    
    // In-memory storage for now (replace with actual Supabase calls)
    private val progressCache = mutableMapOf<String, UserProgress>()
    
    /**
     * Load user progress for a specific scenario.
     */
    suspend fun loadProgress(userId: String, scenarioId: String): UserProgress? {
        return withContext(Dispatchers.IO) {
            try {
                // For now, return from cache
                // TODO: Implement actual Supabase query when ready
                val key = "$userId-$scenarioId"
                progressCache[key]
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
    
    /**
     * Save or update user progress.
     */
    suspend fun saveProgress(progress: UserProgress): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // For now, save to cache
                // TODO: Implement actual Supabase upsert when ready
                val key = "${progress.userId}-${progress.scenarioId}"
                progressCache[key] = progress
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
    
    /**
     * Mark a stage as completed.
     */
    suspend fun markStageComplete(
        userId: String,
        scenarioId: String,
        stageId: Int
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val existing = loadProgress(userId, scenarioId)
                
                val completedStages = existing?.completedStages?.toMutableList() ?: mutableListOf()
                if (!completedStages.contains(stageId)) {
                    completedStages.add(stageId)
                }
                
                val newProgress = UserProgress(
                    userId = userId,
                    scenarioId = scenarioId,
                    currentStage = stageId + 1,
                    completedStages = completedStages.sorted(),
                    lastUpdated = System.currentTimeMillis()
                )
                
                saveProgress(newProgress)
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
    
    /**
     * Reset progress for a scenario.
     */
    suspend fun resetProgress(userId: String, scenarioId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // For now, remove from cache
                // TODO: Implement actual Supabase delete when ready
                val key = "$userId-$scenarioId"
                progressCache.remove(key)
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
    
    /**
     * Save stage unlock progress to Supabase.
     */
    suspend fun saveStageProgress(userId: String, stageId: Int) {
        return withContext(Dispatchers.IO) {
            try {
                val client = SupabaseService.client ?: run {
                    Log.e(TAG, "Supabase client not initialized")
                    return@withContext
                }
                
                val progress = StageProgress(
                    user_id = userId,
                    stage_id = stageId
                )
                
                client.postgrest["stage_progress"].insert(progress)
                Log.d(TAG, "Saved stage progress: userId=$userId, stageId=$stageId")
                
            } catch (e: Exception) {
                Log.e(TAG, "Error saving stage progress", e)
            }
        }
    }
    
    /**
     * Load all unlocked stages for a user from Supabase.
     */
    suspend fun loadUserProgress(userId: String): List<Int> {
        return withContext(Dispatchers.IO) {
            try {
                val client = SupabaseService.client ?: run {
                    Log.e(TAG, "Supabase client not initialized")
                    return@withContext emptyList()
                }
                
                val result = client.postgrest["stage_progress"]
                    .select()
                    .decodeList<StageProgress>()
                    .filter { it.user_id == userId }
                    .map { it.stage_id }
                
                Log.d(TAG, "Loaded progress for user $userId: $result")
                result
                
            } catch (e: Exception) {
                Log.e(TAG, "Error loading user progress", e)
                emptyList()
            }
        }
    }
}

/* 
 * TODO: Full Supabase Implementation
 * 
 * When ready to implement full Supabase integration, use this pattern:
 * 
 * suspend fun loadProgress(userId: String, scenarioId: String): UserProgress? {
 *     return try {
 *         supabase?.postgrest?.from("user_progress")
 *             ?.select()
 *             ?.eq("user_id", userId)
 *             ?.eq("scenario_id", scenarioId)
 *             ?.decodeSingleOrNull<UserProgress>()
 *     } catch (e: Exception) {
 *         null
 *     }
 * }
 * 
 * suspend fun saveProgress(progress: UserProgress): Boolean {
 *     return try {
 *         supabase?.postgrest?.from("user_progress")
 *             ?.upsert(progress)
 *         true
 *     } catch (e: Exception) {
 *         false
 *     }
 * }
 */
