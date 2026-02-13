package com.leetquery.viewmodels

import com.leetquery.models.*
import com.leetquery.repositories.*
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import kotlin.test.*

/**
 * Unit tests for SqlExecutionViewModel.
 * 
 * Tests cover:
 * 1. Mode switching (Problem, Tutorial, Free Lab)
 * 2. Query validation
 * 3. Query execution in each mode
 * 4. Progress tracking
 * 5. Hint management
 * 6. State reset on mode switch
 */
@ExperimentalCoroutinesApi
class SqlExecutionViewModelTest {
    
    private lateinit var viewModel: SqlExecutionViewModel
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = SqlExecutionViewModel()
    }
    
    @After
    fun teardown() {
        Dispatchers.resetMain()
    }
    
    // ========================================
    // MODE SWITCHING TESTS
    // ========================================
    
    @Test
    fun `enterProblemMode sets correct mode`() = runTest {
        viewModel.enterProblemMode("problem_123")
        advanceUntilIdle()
        
        val mode = viewModel.executionMode.value
        assertTrue(mode is SqlExecutionViewModel.ExecutionMode.Problem)
        assertEquals("problem_123", (mode as SqlExecutionViewModel.ExecutionMode.Problem).problemId)
    }
    
    @Test
    fun `enterTutorialMode sets correct mode`() = runTest {
        viewModel.enterTutorialMode(weekNumber = 1, challengeId = 5L)
        advanceUntilIdle()
        
        val mode = viewModel.executionMode.value
        assertTrue(mode is SqlExecutionViewModel.ExecutionMode.Tutorial)
        assertEquals(1, (mode as SqlExecutionViewModel.ExecutionMode.Tutorial).weekNumber)
        assertEquals(5L, mode.challengeId)
    }
    
    @Test
    fun `enterFreeLabMode sets correct mode`() = runTest {
        viewModel.enterFreeLabMode()
        
        val mode = viewModel.executionMode.value
        assertTrue(mode is SqlExecutionViewModel.ExecutionMode.FreeLab)
    }
    
    @Test
    fun `switching modes resets state`() = runTest {
        // Start in problem mode
        viewModel.enterProblemMode("p1")
        advanceUntilIdle()
        viewModel.updateQuery("SELECT * FROM users")
        
        // Switch to tutorial mode
        viewModel.enterTutorialMode(1, 1L)
        advanceUntilIdle()
        
        // State should be reset
        assertEquals("", viewModel.currentQuery.value)
        assertNull(viewModel.currentProblem.value)
        assertNotNull(viewModel.currentChallenge.value)
        assertEquals(0, viewModel.attemptCount.value)
        assertFalse(viewModel.isCompleted.value)
    }
    
    // ========================================
    // QUERY EDITING TESTS
    // ========================================
    
    @Test
    fun `updateQuery sets current query`() = runTest {
        val query = "SELECT * FROM users"
        viewModel.updateQuery(query)
        
        assertEquals(query, viewModel.currentQuery.value)
    }
    
    @Test
    fun `clearQuery resets query and errors`() = runTest {
        viewModel.updateQuery("SELECT * FROM users")
        viewModel.clearQuery()
        
        assertEquals("", viewModel.currentQuery.value)
        assertTrue(viewModel.validationErrors.value.isEmpty())
    }
    
    // ========================================
    // QUERY EXECUTION TESTS
    // ========================================
    
    @Test
    fun `executeQuery with empty query shows error`() = runTest {
        viewModel.executeQuery()
        advanceUntilIdle()
        
        assertNotNull(viewModel.errorMessage.value)
        assertTrue(viewModel.errorMessage.value!!.contains("enter a SQL query"))
    }
    
    @Test
    fun `executeQuery increments attempt count`() = runTest {
        viewModel.enterProblemMode("test")
        advanceUntilIdle()
        
        viewModel.updateQuery("SELECT * FROM users")
        viewModel.executeQuery()
        advanceUntilIdle()
        
        assertEquals(1, viewModel.attemptCount.value)
        
        viewModel.executeQuery()
        advanceUntilIdle()
        
        assertEquals(2, viewModel.attemptCount.value)
    }
    
    // ========================================
    // HINT MANAGEMENT TESTS
    // ========================================
    
    @Test
    fun `revealNextHint reveals hints sequentially`() = runTest {
        viewModel.enterProblemMode("test")
        advanceUntilIdle()
        
        // Initially no hints revealed
        assertEquals(-1, viewModel.revealedHintIndex.value)
        
        // Reveal first hint
        viewModel.revealNextHint()
        assertEquals(0, viewModel.revealedHintIndex.value)
    }
    
    @Test
    fun `resetHints resets revealed index`() = runTest {
        viewModel.enterProblemMode("test")
        advanceUntilIdle()
        
        viewModel.revealNextHint()
        viewModel.revealNextHint()
        
        viewModel.resetHints()
        
        assertEquals(-1, viewModel.revealedHintIndex.value)
    }
}
