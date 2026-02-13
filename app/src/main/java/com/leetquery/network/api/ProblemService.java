package com.leetquery.network.api;

import com.leetquery.models.ProblemResponse;
import com.leetquery.models.StageResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import java.util.List;

/**
 * LeetQuery Problem & Learning Path API Service
 * 
 * Implements endpoints for retrieving learning stages, problems, and challenges
 * Matches backend JSON responses from ClusterSetup
 */
public interface ProblemService {

    /**
     * Get all learning stages
     * 
     * Returns stages ordered by display_order (BEGINNER → ADVANCED)
     * 
     * Response example:
     * ```json
     * [
     *   {"id": 1, "stageName": "SELECT Basics", "displayOrder": 1, "difficulty": "BEGINNER"},
     *   {"id": 2, "stageName": "Joins & Aggregation", "displayOrder": 2, "difficulty": "INTERMEDIATE"}
     * ]
     * ```
     * 
     * @return List of StageResponse objects
     * @throws ClientException (400) - Invalid query parameters
     * @throws ServerException (500) - Database query failed
     */
    @GET("stages")
    Call<List<StageResponse>> getStages();

    /**
     * Get problems for a specific stage
     * 
     * Returns problems ordered by display_order (difficulty: EASY → MEDIUM → HARD)
     * Includes SQL template, hints, and expected output for validation
     * 
     * Response example:
     * ```json
     * [
     *   {
     *     "id": 1,
     *     "stageId": 1,
     *     "title": "Select All Users",
     *     "description": "Write a SQL query...",
     *     "difficulty": "EASY",
     *     "sqlTemplate": "SELECT * FROM users;",
     *     "hints": ["Use SELECT *", "Try WHERE clause"],
     *     "expectedOutput": "All user records",
     *     "displayOrder": 1
     *   }
     * ]
     * ```
     * 
     * @param stageId Stage identifier (1-5 in sample data)
     * @return List of ProblemResponse objects for the stage
     * @throws ClientException (404) - Stage not found
     * @throws ServerException (500) - Database error
     */
    @GET("stages/{stageId}/problems")
    Call<List<ProblemResponse>> getProblems(@Path("stageId") long stageId);

    /**
     * Get single problem details
     * 
     * Used for problem detail view, includes solution explanation
     * 
     * @param problemId Problem identifier
     * @return ProblemResponse with full details
     * @throws ClientException (404) - Problem not found
     */
    @GET("problems/{problemId}")
    Call<ProblemResponse> getProblem(@Path("problemId") long problemId);

    /**
     * Get all problems (paginated)
     * 
     * Public endpoint, no authentication required
     * Supports pagination for performance with large problem sets
     * 
     * Query parameters:
     * - page: Results page (0-indexed, default 0)
     * - limit: Results per page (default 20, max 100)
     * - stage: Filter by stage_id (optional)
     * - difficulty: Filter by difficulty level (optional)
     * 
     * @param page Page number (0-indexed)
     * @param limit Items per page (default 20)
     * @return List of ProblemResponse objects
     */
    @GET("problems")
    Call<List<ProblemResponse>> getAllProblems(
            @Query("page") int page,
            @Query("limit") int limit
    );

    /**
     * Get all problems (public endpoint, no auth required)
     * 
     * Simplified endpoint returning all problems without pagination
     * Recommended for initial load in development
     * 
     * @return List of all ProblemResponse objects
     */
    @GET("problems")
    Call<List<ProblemResponse>> getAllProblems();
}
