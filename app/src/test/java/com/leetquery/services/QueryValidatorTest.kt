package com.leetquery.services

import com.leetquery.models.QueryType
import org.junit.Test
import org.junit.Assert.*

/**
 * Test suite for QueryValidator - the brain of Tutorial Mode.
 * These tests ensure the validation engine works correctly before building UI.
 */
class QueryValidatorTest {

    private val validator = QueryValidator()

    @Test
    fun `test query type detection`() {
        assertEquals(QueryType.SELECT, QueryType.fromQuery("SELECT * FROM students"))
        assertEquals(QueryType.INSERT, QueryType.fromQuery("INSERT INTO students VALUES (1, 'John')"))
        assertEquals(QueryType.UPDATE, QueryType.fromQuery("UPDATE students SET name = 'Jane'"))
        assertEquals(QueryType.DELETE, QueryType.fromQuery("DELETE FROM students WHERE id = 1"))
        assertEquals(QueryType.CREATE, QueryType.fromQuery("CREATE TABLE students (id INT)"))
        assertEquals(QueryType.DROP, QueryType.fromQuery("DROP TABLE students"))
    }

    @Test
    fun `test UPPERCASE keyword enforcement`() {
        val query = "select * from students where id = 1"
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT
        )
        
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.message.contains("SELECT") })
        assertTrue(result.errors.any { it.message.contains("FROM") })
        assertTrue(result.errors.any { it.message.contains("WHERE") })
    }

    @Test
    fun `test correct UPPERCASE query passes`() {
        val query = "SELECT * FROM students WHERE id = 1"
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT
        )
        
        assertTrue(result.isValid)
        assertEquals(0, result.errors.size)
    }

    @Test
    fun `test wrong query type detection`() {
        val query = "SELECT * FROM students"
        val result = validator.validate(
            query = query,
            expectedType = QueryType.INSERT
        )
        
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.message.contains("Expected a INSERT") })
    }

    @Test
    fun `test table name casing`() {
        val query = "SELECT * FROM STUDENTS"
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT
        )
        
        // Should detect wrong table case
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.message.contains("students") })
    }

    @Test
    fun `test result matching`() {
        val query = "SELECT * FROM students"
        val expectedResult = "id,name\n1,John\n2,Jane"
        val actualResult = "id,name\n1,John\n2,Jane"
        
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT,
            expectedResult = expectedResult,
            actualResult = actualResult
        )
        
        assertTrue(result.isValid)
    }

    @Test
    fun `test result mismatch`() {
        val query = "SELECT * FROM students"
        val expectedResult = "id,name\n1,John\n2,Jane"
        val actualResult = "id,name\n1,John"
        
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT,
            expectedResult = expectedResult,
            actualResult = actualResult
        )
        
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.message.contains("doesn't match") })
    }

    @Test
    fun `test multiple errors are caught`() {
        val query = "select * from STUDENTS where id = 1"
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT
        )
        
        assertFalse(result.isValid)
        // Should have multiple errors: lowercase keywords + wrong table case
        assertTrue(result.errors.size > 1)
    }

    @Test
    fun `test feedback message generation`() {
        val query = "select * from students"
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT
        )
        
        assertFalse(result.isValid)
        assertTrue(result.feedback.contains("issue"))
        assertTrue(result.feedback.contains("💡 Tip:"))
    }

    @Test
    fun `test success includes relational algebra`() {
        val query = "SELECT * FROM students"
        val ra = "π[*](students)"
        
        val result = validator.validate(
            query = query,
            expectedType = QueryType.SELECT,
            relationalAlgebra = ra
        )
        
        assertTrue(result.isValid)
        assertEquals(ra, result.relationalAlgebra)
    }
}
