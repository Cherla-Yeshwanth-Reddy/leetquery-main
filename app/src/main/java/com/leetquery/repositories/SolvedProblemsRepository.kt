package com.leetquery.repositories

import com.leetquery.services.SupabaseService
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import kotlinx.serialization.Serializable

/**
 * FIXED: Thread-safe repository for tracking solved SQL problems.
 */
object SolvedProblemsRepository {
    
    private val solvedProblems = ConcurrentHashMap.newKeySet<String>()
    private val problemMetadata = ConcurrentHashMap<String, SolvedProblemMetadata>()
    private val writeMutex = Mutex()
    
    private val _solvedProblemsFlow = MutableStateFlow<Set<String>>(emptySet())
    val solvedProblemsFlow: StateFlow<Set<String>> = _solvedProblemsFlow.asStateFlow()
    
    private val _solvedCountFlow = MutableStateFlow(0)
    val solvedCountFlow: StateFlow<Int> = _solvedCountFlow.asStateFlow()
    
    private val pendingSyncs = ConcurrentHashMap.newKeySet<String>()
    
    suspend fun markProblemSolved(
        problemId: String,
        solveTimeMs: Long = 0L,
        attempts: Int = 1
    ): Boolean {
        return writeMutex.withLock {
            try {
                val wasNew = solvedProblems.add(problemId)
                
                val metadata = SolvedProblemMetadata(
                    problemId = problemId,
                    solvedAt = System.currentTimeMillis(),
                    solveTimeMs = solveTimeMs,
                    attempts = attempts
                )
                problemMetadata[problemId] = metadata
                emitSolvedProblemsUpdate()
                
                val userId = SupabaseService.client.auth.currentUserOrNull()?.id
                    ?: return@withLock wasNew
                
                SupabaseService.client.from("solved_problems").upsert(
                    mapOf(
                        "user_id" to userId,
                        "problem_id" to problemId,
                        "solved_at" to metadata.solvedAt,
                        "solve_time_ms" to metadata.solveTimeMs,
                        "attempts" to metadata.attempts
                    )
                )
                
                pendingSyncs.remove(problemId)
                wasNew
            } catch (e: Exception) {
                pendingSyncs.add(problemId)
                true
            }
        }
    }
    
    fun isProblemSolved(problemId: String): Boolean = solvedProblems.contains(problemId)
    
    fun getSolvedProblems(): Set<String> = solvedProblems.toSet()
    
    fun getProblemMetadata(problemId: String): SolvedProblemMetadata? = problemMetadata[problemId]
    
    fun getAllMetadata(): Map<String, SolvedProblemMetadata> = problemMetadata.toMap()
    
    fun getSolvedCount(): Int = solvedProblems.size
    
    suspend fun loadSolvedProblems(): Result<Unit> {
        return writeMutex.withLock {
            try {
                val userId = SupabaseService.client.auth.currentUserOrNull()?.id
                    ?: return@withLock Result.failure(Exception("User not authenticated"))
                
                val response = SupabaseService.client.from("solved_problems")
                    .select {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<SolvedProblemRecord>()
                
                solvedProblems.clear()
                problemMetadata.clear()
                
                response.forEach { record ->
                    solvedProblems.add(record.problem_id)
                    problemMetadata[record.problem_id] = SolvedProblemMetadata(
                        problemId = record.problem_id,
                        solvedAt = record.solved_at,
                        solveTimeMs = record.solve_time_ms ?: 0L,
                        attempts = record.attempts ?: 1
                    )
                }
                
                emitSolvedProblemsUpdate()
                syncPendingProblems()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun syncPendingProblems() {
        val toSync = pendingSyncs.toList()
        toSync.forEach { problemId ->
            try {
                val userId = SupabaseService.client.auth.currentUserOrNull()?.id ?: return
                val metadata = problemMetadata[problemId] ?: return
                
                SupabaseService.client.from("solved_problems").upsert(
                    mapOf(
                        "user_id" to userId,
                        "problem_id" to problemId,
                        "solved_at" to metadata.solvedAt,
                        "solve_time_ms" to metadata.solveTimeMs,
                        "attempts" to metadata.attempts
                    )
                )
                pendingSyncs.remove(problemId)
            } catch (e: Exception) {}
        }
    }
    
    suspend fun clearAllSolved() {
        writeMutex.withLock {
            solvedProblems.clear()
            problemMetadata.clear()
            pendingSyncs.clear()
            emitSolvedProblemsUpdate()
        }
    }
    
    fun getStats(): SolvedProblemsStats {
        val metadata = problemMetadata.values
        return SolvedProblemsStats(
            totalSolved = solvedProblems.size,
            averageSolveTimeMs = if (metadata.isNotEmpty()) metadata.map { it.solveTimeMs }.average().toLong() else 0L,
            averageAttempts = if (metadata.isNotEmpty()) metadata.map { it.attempts }.average() else 0.0,
            fastestSolveMs = metadata.minOfOrNull { it.solveTimeMs } ?: 0L,
            slowestSolveMs = metadata.maxOfOrNull { it.solveTimeMs } ?: 0L,
            firstSolvedAt = metadata.minOfOrNull { it.solvedAt } ?: 0L,
            lastSolvedAt = metadata.maxOfOrNull { it.solvedAt } ?: 0L
        )
    }
    
    private fun emitSolvedProblemsUpdate() {
        _solvedProblemsFlow.value = solvedProblems.toSet()
        _solvedCountFlow.value = solvedProblems.size
    }
}

data class SolvedProblemMetadata(
    val problemId: String,
    val solvedAt: Long,
    val solveTimeMs: Long,
    val attempts: Int
)

@Serializable
data class SolvedProblemRecord(
    val user_id: String,
    val problem_id: String,
    val solved_at: Long,
    val solve_time_ms: Long? = null,
    val attempts: Int? = null
)

data class SolvedProblemsStats(
    val totalSolved: Int,
    val averageSolveTimeMs: Long,
    val averageAttempts: Double,
    val fastestSolveMs: Long,
    val slowestSolveMs: Long,
    val firstSolvedAt: Long,
    val lastSolvedAt: Long
)
