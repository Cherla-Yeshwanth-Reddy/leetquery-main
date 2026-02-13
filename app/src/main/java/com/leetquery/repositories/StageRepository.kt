package com.leetquery.repositories

import com.leetquery.models.SqlStage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * FIXED: Thread-safe repository for managing SQL learning stages.
 */
object StageRepository {
    
    private val stages = CopyOnWriteArrayList<SqlStage>()
    private val stageIndex = ConcurrentHashMap<String, SqlStage>()
    private val weekIndex = ConcurrentHashMap<Int, List<SqlStage>>()
    private val writeMutex = Mutex()
    
    private val _stagesFlow = MutableStateFlow<List<SqlStage>>(emptyList())
    val stagesFlow: StateFlow<List<SqlStage>> = _stagesFlow.asStateFlow()
    
    private var isInitialized = false
    
    suspend fun initialize() {
        writeMutex.withLock {
            if (isInitialized) return@withLock
            
            val defaultStages = createDefaultStages()
            stages.addAll(defaultStages)
            rebuildIndexes()
            emitStagesUpdate()
            
            isInitialized = true
        }
    }
    
    fun getAllStages(): List<SqlStage> {
        return stages.toList()
    }
    
    fun getStagesByWeek(weekNumber: Int): List<SqlStage> {
        return weekIndex[weekNumber] ?: emptyList()
    }
    
    fun getStageById(stageId: String): SqlStage? {
        return stageIndex[stageId]
    }
    
    suspend fun addStage(stage: SqlStage): Boolean {
        return writeMutex.withLock {
            if (stageIndex.containsKey(stage.id)) return@withLock false
            stages.add(stage)
            stageIndex[stage.id] = stage
            rebuildWeekIndex(stage.weekNumber)
            emitStagesUpdate()
            true
        }
    }
    
    suspend fun updateStage(stage: SqlStage): Boolean {
        return writeMutex.withLock {
            val existingStage = stageIndex[stage.id] ?: return@withLock false
            stages.remove(existingStage)
            stages.add(stage)
            stageIndex[stage.id] = stage
            rebuildWeekIndex(stage.weekNumber)
            if (existingStage.weekNumber != stage.weekNumber) {
                rebuildWeekIndex(existingStage.weekNumber)
            }
            emitStagesUpdate()
            true
        }
    }

    suspend fun unlockStage(stageId: String): Boolean {
        val stage = getStageById(stageId) ?: return false
        return updateStage(stage.copy(isLocked = false))
    }
    
    suspend fun removeStage(stageId: String): Boolean {
        return writeMutex.withLock {
            val stage = stageIndex[stageId] ?: return@withLock false
            stages.remove(stage)
            stageIndex.remove(stageId)
            rebuildWeekIndex(stage.weekNumber)
            emitStagesUpdate()
            true
        }
    }
    
    fun getStageCount(): Int = stages.size
    fun getWeekCount(): Int = weekIndex.keys.maxOrNull() ?: 0
    
    suspend fun clearAllStages() {
        writeMutex.withLock {
            stages.clear()
            stageIndex.clear()
            weekIndex.clear()
            emitStagesUpdate()
            isInitialized = false
        }
    }
    
    private fun rebuildIndexes() {
        stageIndex.clear()
        weekIndex.clear()
        stages.forEach { stage -> stageIndex[stage.id] = stage }
        val weeks = stages.groupBy { it.weekNumber }
        weeks.forEach { (week, stagesInWeek) ->
            weekIndex[week] = stagesInWeek.toList()
        }
    }
    
    private fun rebuildWeekIndex(weekNumber: Int) {
        val stagesInWeek = stages.filter { it.weekNumber == weekNumber }
        weekIndex[weekNumber] = stagesInWeek.toList()
    }
    
    private fun emitStagesUpdate() {
        _stagesFlow.value = stages.toList()
    }
    
    private fun createDefaultStages(): List<SqlStage> {
        return listOf(
            SqlStage(
                id = "week1_stage1", weekNumber = 1, stageNumber = 1,
                title = "SELECT All Columns", description = "Learn to retrieve all columns from a table",
                difficulty = "Easy", sqlQuery = "SELECT * FROM users", expectedOutput = "...",
                hints = listOf("Use *"), isLocked = false
            ),
            SqlStage(
                id = "week1_stage2", weekNumber = 1, stageNumber = 2,
                title = "SELECT Specific Columns", description = "Select only the columns you need",
                difficulty = "Easy", sqlQuery = "SELECT name, email FROM users", expectedOutput = "...",
                hints = listOf("Comma separated names"), isLocked = true
            ),
            SqlStage(
                id = "week2_stage1", weekNumber = 2, stageNumber = 1,
                title = "Filter with WHERE", description = "Filter rows based on conditions",
                difficulty = "Easy", sqlQuery = "SELECT * FROM users WHERE age > 18", expectedOutput = "...",
                hints = listOf("Use WHERE"), isLocked = true
            )
            // ... more stages can be added here
        )
    }
}

fun StageRepository.getStageByWeekAndNumber(weekNumber: Int, stageNumber: Int): SqlStage? {
    return getStagesByWeek(weekNumber).find { it.stageNumber == stageNumber }
}

fun StageRepository.isWeekUnlocked(weekNumber: Int): Boolean {
    val stages = getStagesByWeek(weekNumber)
    return stages.isNotEmpty() && stages.any { !it.isLocked }
}

fun StageRepository.getNextUnlockedStage(currentStageId: String): SqlStage? {
    val currentStage = getStageById(currentStageId) ?: return null
    val allStages = getAllStages().sortedWith(compareBy({ it.weekNumber }, { it.stageNumber }))
    val currentIndex = allStages.indexOfFirst { it.id == currentStageId }
    if (currentIndex == -1) return null
    for (i in (currentIndex + 1) until allStages.size) {
        if (!allStages[i].isLocked) return allStages[i]
    }
    return null
}
