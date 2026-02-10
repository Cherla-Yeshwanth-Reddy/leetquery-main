package com.leetquery.repositories

import android.util.Log
import com.leetquery.services.SupabaseService
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class SolvedProblem(
    val user_id: String,
    val problem_id: Int,
    val solved_at: String? = null
)

/**
 * Repository for tracking solved problems from the Problem Solving page.
 */
class SolvedProblemsRepository {
    
    companion object {
        private const val TAG = "SolvedProblemsRepository"
    }
    
    /**
     * Mark a problem as solved for the current user.
     */
    suspend fun markProblemSolved(userId: String, problemId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val client = SupabaseService.client ?: run {
                    Log.e(TAG, "Supabase client not initialized")
                    return@withContext false
                }
                
                val solvedProblem = SolvedProblem(
                    user_id = userId,
                    problem_id = problemId
                )
                
                // Insert or ignore if already exists
                client.postgrest["solved_problems"].insert(solvedProblem)
                Log.d(TAG, "Marked problem $problemId as solved for user $userId")
                true
                
            } catch (e: Exception) {
                Log.e(TAG, "Error marking problem as solved", e)
                false
            }
        }
    }
    
    /**
     * Get count of solved problems for a user.
     */
    suspend fun getSolvedProblemsCount(userId: String): Int {
        return withContext(Dispatchers.IO) {
            try {
                val client = SupabaseService.client ?: run {
                    Log.e(TAG, "Supabase client not initialized")
                    return@withContext 0
                }
                
                val result = client.postgrest["solved_problems"]
                    .select()
                    .decodeList<SolvedProblem>()
                    .filter { it.user_id == userId }
                
                Log.d(TAG, "User $userId has solved ${result.size} problems")
                result.size
                
            } catch (e: Exception) {
                Log.e(TAG, "Error getting solved problems count", e)
                0
            }
        }
    }
    
    /**
     * Get list of solved problem IDs for a user.
     */
    suspend fun getSolvedProblemIds(userId: String): List<Int> {
        return withContext(Dispatchers.IO) {
            try {
                val client = SupabaseService.client ?: run {
                    Log.e(TAG, "Supabase client not initialized")
                    return@withContext emptyList()
                }
                
                val result = client.postgrest["solved_problems"]
                    .select()
                    .decodeList<SolvedProblem>()
                    .filter { it.user_id == userId }
                    .map { it.problem_id }
                
                Log.d(TAG, "User $userId solved problems: $result")
                result
                
            } catch (e: Exception) {
                Log.e(TAG, "Error getting solved problem IDs", e)
                emptyList()
            }
        }
    }
    
    /**
     * Check if a specific problem is solved by the user.
     */
    suspend fun isProblemSolved(userId: String, problemId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val client = SupabaseService.client ?: return@withContext false
                
                val result = client.postgrest["solved_problems"]
                    .select()
                    .decodeList<SolvedProblem>()
                    .any { it.user_id == userId && it.problem_id == problemId }
                
                result
                
            } catch (e: Exception) {
                Log.e(TAG, "Error checking if problem is solved", e)
                false
            }
        }
    }
}
