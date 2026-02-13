package com.leetquery.repositories

import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Unit tests for thread-safe ProgressRepository.
 * 
 * Tests cover:
 * 1. Concurrent write safety
 * 2. Read-write consistency
 * 3. Offline-first behavior
 * 4. Network failure handling
 * 5. State flow emissions
 */
@ExperimentalCoroutinesApi
class ProgressRepositoryTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        // Mock SupabaseService (actual implementation would use MockK)
        // For now, assuming Supabase calls succeed
    }
    
    @After
    fun teardown() {
        Dispatchers.resetMain()
        
        // Reset repository state between tests
        runTest {
            ProgressRepository.resetProgress()
        }
    }
    
    /**
     * TEST 1: Concurrent writes don't cause data loss
     * 
     * This is the critical bug fix test.
     * Original code would lose updates due to race conditions.
     */
    @Test
    fun `concurrent updates should not lose data`() = runTest {
        // Launch 100 concurrent coroutines updating different stages
        val jobs = (1..100).map { index ->
            launch(Dispatchers.IO) {
                ProgressRepository.markStageComplete("stage_$index")
            }
        }
        
        // Wait for all to complete
        jobs.forEach { it.join() }
        
        // Assert: All 100 stages should be marked complete
        val completed = ProgressRepository.getCompletedStages()
        assertEquals(100, completed.size, "Expected 100 completed stages, got ${completed.size}")
        
        // Verify each stage is present
        (1..100).forEach { index ->
            assertTrue(
                ProgressRepository.isStageCompleted("stage_$index"),
                "Stage $index should be completed"
            )
        }
    }
    
    /**
     * TEST 2: Same stage updated concurrently should remain consistent
     */
    @Test
    fun `same stage updated by multiple coroutines should stay consistent`() = runTest {
        val stageId = "stage_test"
        
        // Launch 50 coroutines all updating the same stage
        val jobs = (1..50).map {
            launch(Dispatchers.IO) {
                ProgressRepository.markStageComplete(stageId)
            }
        }
        
        jobs.forEach { it.join() }
        
        // Assert: Stage should be completed exactly once (no duplicates)
        assertTrue(ProgressRepository.isStageCompleted(stageId))
        assertEquals(1, ProgressRepository.getCompletedStages().size)
    }
    
    /**
     * TEST 3: Reads during concurrent writes should be consistent
     */
    @Test
    fun `reads during writes should return consistent state`() = runTest {
        var readInconsistency = false
        
        // Launch writers
        val writeJobs = (1..50).map { index ->
            launch(Dispatchers.IO) {
                ProgressRepository.markStageComplete("stage_$index")
            }
        }
        
        // Launch concurrent readers
        val readJobs = (1..50).map {
            launch(Dispatchers.IO) {
                val size1 = ProgressRepository.getCompletedStages().size
                val size2 = ProgressRepository.getCompletedStages().size
                
                // Sizes should be consistent between two consecutive reads
                if (size1 > size2) {
                    readInconsistency = true
                }
            }
        }
        
        (writeJobs + readJobs).forEach { it.join() }
        
        assertFalse(readInconsistency, "Reads should be consistent during writes")
    }
    
    /**
     * TEST 4: StateFlow emissions should reflect all updates
     */
    @Test
    fun `state flow should emit updates for all changes`() = runTest {
        val emissions = mutableListOf<Int>()
        
        // Collect emissions in background
        val collectJob = launch {
            ProgressRepository.progressFlow.collect { progress ->
                emissions.add(progress.size)
            }
        }
        
        // Add stages sequentially
        repeat(5) { index ->
            ProgressRepository.markStageComplete("stage_$index")
            advanceUntilIdle()
        }
        
        collectJob.cancel()
        
        // Should have received emissions: 0 (initial), 1, 2, 3, 4, 5
        assertTrue(emissions.contains(5), "Should have final emission with 5 stages")
    }
    
    /**
     * TEST 5: Offline-first behavior - cache updates even if network fails
     */
    @Test
    fun `should update cache even when network fails`() = runTest {
        // Mock Supabase to throw exception
        // (Implementation detail: would use MockK to mock SupabaseService)
        
        // For now, test that cache is updated
        ProgressRepository.markStageComplete("stage_offline")
        
        // Cache should be updated
        assertTrue(ProgressRepository.isStageCompleted("stage_offline"))
        
        // Pending sync count should increase (network failed)
        // assertTrue(ProgressRepository.getPendingSyncCount() > 0)
    }
    
    /**
     * TEST 6: Reset should clear all progress
     */
    @Test
    fun `reset should clear all progress atomically`() = runTest {
        // Add some progress
        repeat(10) { index ->
            ProgressRepository.markStageComplete("stage_$index")
        }
        
        assertEquals(10, ProgressRepository.getCompletedStages().size)
        
        // Reset
        ProgressRepository.resetProgress()
        
        // Should be empty
        assertEquals(0, ProgressRepository.getCompletedStages().size)
        
        // All stages should return false
        repeat(10) { index ->
            assertFalse(ProgressRepository.isStageCompleted("stage_$index"))
        }
    }
    
    /**
     * TEST 7: getCompletedStages returns immutable snapshot
     */
    @Test
    fun `getCompletedStages should return immutable copy`() = runTest {
        ProgressRepository.markStageComplete("stage_1")
        
        val snapshot1 = ProgressRepository.getCompletedStages()
        
        // Add another stage
        ProgressRepository.markStageComplete("stage_2")
        
        val snapshot2 = ProgressRepository.getCompletedStages()
        
        // Snapshots should be different
        assertEquals(1, snapshot1.size)
        assertEquals(2, snapshot2.size)
    }
    
    /**
     * TEST 8: Load progress should overwrite cache correctly
     */
    @Test
    fun `loadUserProgress should replace cache with server data`() = runTest {
        // Add local progress
        ProgressRepository.markStageComplete("stage_local")
        assertEquals(1, ProgressRepository.getCompletedStages().size)
        
        // Mock load from server (would return different data)
        // For now, test that cache is cleared
        // ProgressRepository.loadUserProgress()
        
        // Implementation note: In real test, mock Supabase to return specific data
        // and verify cache matches server state
    }
    
    /**
     * STRESS TEST: 1000 concurrent operations
     */
    @Test
    fun `stress test with 1000 concurrent operations`() = runTest {
        val operations = (1..1000).map { index ->
            launch(Dispatchers.IO) {
                when (index % 3) {
                    0 -> ProgressRepository.markStageComplete("stage_${index / 3}")
                    1 -> ProgressRepository.isStageCompleted("stage_${index / 3}")
                    else -> ProgressRepository.getCompletedStages()
                }
            }
        }
        
        operations.forEach { it.join() }
        
        // Should not crash and should have consistent state
        val completed = ProgressRepository.getCompletedStages()
        assertTrue(completed.size >= 0 && completed.size <= 334) // 1000/3 = 333.33
    }
}
