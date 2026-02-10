package com.leetquery.repositories

import com.leetquery.models.Challenge
import com.leetquery.models.QueryExecutionRequest
import com.leetquery.models.QueryExecutionResponse
import com.leetquery.models.SchemaInfo
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TutorialRepository(private val client: HttpClient) {
    
    private val baseUrl = "https://web-production-913cf.up.railway.app"
    
    
    suspend fun getChallenges(levelId: Int = 0): Result<List<Challenge>> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl/levels/$levelId/challenges"
            android.util.Log.d("TutorialRepository", "Fetching challenges from: $url")
            
            val response = client.get(url)
            val challenges = response.body<List<Challenge>>()
            
            android.util.Log.d("TutorialRepository", "Received ${challenges.size} challenges")
            Result.success(challenges)
        } catch (e: Exception) {
            android.util.Log.e("TutorialRepository", "Error fetching challenges", e)
            Result.failure(e)
        }
    }
    
    suspend fun getSchema(levelId: Int = 0): Result<SchemaInfo> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl/levels/$levelId/schema"
            android.util.Log.d("TutorialRepository", "Fetching schema from: $url")
            
            val response = client.get(url)
            val schema = response.body<SchemaInfo>()
            
            android.util.Log.d("TutorialRepository", "Schema received: ${schema.schemaInfo.take(100)}...")
            Result.success(schema)
        } catch (e: Exception) {
            android.util.Log.e("TutorialRepository", "Error fetching schema", e)
            Result.failure(e)
        }
    }
    
    suspend fun executeQuery(
        weekNumber: Int,
        challengeId: Long,
        userQuery: String
    ): Result<QueryExecutionResponse> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl/executeQuery"
            android.util.Log.d("TutorialRepository", "Executing query at: $url")
            android.util.Log.d("TutorialRepository", "Query: $userQuery")
            
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(QueryExecutionRequest(weekNumber, challengeId, userQuery))
            }
            
            val result = response.body<QueryExecutionResponse>()
            android.util.Log.d("TutorialRepository", "Query execution response: ${result.status}")
            Result.success(result)
        } catch (e: Exception) {
            android.util.Log.e("TutorialRepository", "Error executing query", e)
            Result.failure(e)
        }
    }
    
    suspend fun resetProgress(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.post("$baseUrl/levels/reset")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
