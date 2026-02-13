package com.leetquery.repositories

import com.leetquery.models.SqlStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.*

/**
 * Unit tests for thread-safe StageRepository.
 */
@ExperimentalCoroutinesApi
class StageRepositoryTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }
    
    @After
    fun teardown() {
        Dispatchers.resetMain()
        runTest {
            StageRepository.clearAllStages()
        }
    }
    
    @Test
    fun `concurrent initialization should only initialize once`() = runTest {
        val jobs = (1..10).map {
            launch(Dispatchers.IO) {
                StageRepository.initialize()
            }
        }
        jobs.forEach { it.join() }
        
        // The default stages in my updated implementation are 3
        val stageCount = StageRepository.getStageCount()
        assertEquals(3, stageCount, "Should initialize exactly once despite 10 concurrent calls")
    }
    
    @Test
    fun `concurrent stage additions should not lose data`() = runTest {
        StageRepository.initialize()
        val originalCount = StageRepository.getStageCount()
        
        val jobs = (1..100).map { index ->
            launch(Dispatchers.IO) {
                val stage = createTestStage(
                    id = "concurrent_$index",
                    weekNumber = index % 10 + 1,
                    stageNumber = index
                )
                StageRepository.addStage(stage)
            }
        }
        jobs.forEach { it.join() }
        
        assertEquals(originalCount + 100, StageRepository.getStageCount())
    }
    
    @Test
    fun `week index should remain consistent during concurrent adds`() = runTest {
        StageRepository.initialize()
        val week1 = 1
        
        val jobs = (1..20).map { index ->
            launch(Dispatchers.IO) {
                val stage = createTestStage(
                    id = "week1_extra_$index",
                    weekNumber = week1,
                    stageNumber = index + 500
                )
                StageRepository.addStage(stage)
            }
        }
        jobs.forEach { it.join() }
        
        val week1Stages = StageRepository.getStagesByWeek(week1)
        assertTrue(week1Stages.size >= 20)
        week1Stages.forEach { assertEquals(week1, it.weekNumber) }
    }

    @Test
    fun `unlocking stage should update isLocked state correctly`() = runTest {
        StageRepository.initialize()
        val stageId = "week1_stage2" // Locked by default in my implementation
        
        val stageBefore = StageRepository.getStageById(stageId)
        assertNotNull(stageBefore)
        assertTrue(stageBefore.isLocked)
        
        StageRepository.unlockStage(stageId)
        
        val stageAfter = StageRepository.getStageById(stageId)
        assertNotNull(stageAfter)
        assertFalse(stageAfter.isLocked)
    }

    private fun createTestStage(id: String, weekNumber: Int, stageNumber: Int): SqlStage {
        return SqlStage(
            id = id,
            weekNumber = weekNumber,
            stageNumber = stageNumber,
            title = "Test",
            description = "Test",
            difficulty = "Easy",
            sqlQuery = "SELECT 1",
            expectedOutput = "1",
            hints = emptyList(),
            isLocked = true
        )
    }
}
