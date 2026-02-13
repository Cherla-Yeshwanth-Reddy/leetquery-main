package com.leetquery.repositories;

import android.util.Log;
import com.leetquery.models.ProblemResponse;
import com.leetquery.models.StageResponse;
import com.leetquery.network.api.ProblemService;
import com.leetquery.network.config.RetrofitClient;
import com.leetquery.network.errors.NetworkException;
import retrofit2.Call;
import retrofit2.Response;
import java.io.IOException;
import java.util.List;

/**
 * Problem Repository
 * 
 * Handles:
 * - Fetching learning stages
 * - Fetching problems for a stage
 * - Fetching individual problem details
 * - Error handling and network exception conversion
 * 
 * These are public endpoints (no authentication required)
 * 
 * Cluster 5: Repository Pattern for public API calls
 * Day 2: Problem data fetching
 * Production Readiness: Efficient data retrieval with error handling
 */
public class ProblemRepository {

    private static final String TAG = "ProblemRepository";
    private ProblemService problemService;

    public ProblemRepository() {
        this.problemService = RetrofitClient.getInstance().getProblemService();
    }

    /**
     * Fetch all learning stages
     * 
     * Returns stages in order: BEGINNER → INTERMEDIATE → ADVANCED
     * Ordered by displayOrder field
     * 
     * Public endpoint, no authentication required
     * 
     * @return List of StageResponse objects
     * @throws NetworkException on error
     */
    public List<StageResponse> getStages() throws NetworkException {
        try {
            Call<List<StageResponse>> call = problemService.getStages();
            Response<List<StageResponse>> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                Log.d(TAG, "Fetched " + response.body().size() + " stages");
                return response.body();
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to fetch stages: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error fetching stages", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Fetch all problems for a specific stage
     * 
     * Problems ordered by displayOrder (EASY → MEDIUM → HARD within stage)
     * Includes SQL template, hints, expected output
     * 
     * Public endpoint, no authentication required
     * 
     * @param stageId Stage identifier (1-5 in sample data)
     * @return List of ProblemResponse objects for the stage
     * @throws NetworkException on error (404 if stage not found)
     */
    public List<ProblemResponse> getProblems(long stageId) throws NetworkException {
        try {
            Call<List<ProblemResponse>> call = problemService.getProblems(stageId);
            Response<List<ProblemResponse>> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                Log.d(TAG, "Fetched " + response.body().size() + " problems for stage " + stageId);
                return response.body();
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to fetch problems for stage " + stageId + ": " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error fetching problems", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Fetch single problem details
     * 
     * Used for problem detail view with full solution explanation
     * 
     * Public endpoint, no authentication required
     * 
     * @param problemId Problem identifier
     * @return ProblemResponse with full details
     * @throws NetworkException on error (404 if not found)
     */
    public ProblemResponse getProblem(long problemId) throws NetworkException {
        try {
            Call<ProblemResponse> call = problemService.getProblem(problemId);
            Response<ProblemResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                Log.d(TAG, "Fetched problem: " + response.body().title);
                return response.body();
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to fetch problem " + problemId + ": " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error fetching problem", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Fetch all problems (paginated)
     * 
     * Public endpoint, supports pagination for large datasets
     * 
     * @param page Page number (0-indexed)
     * @param limit Results per page (default 20, max 100)
     * @return List of ProblemResponse objects
     * @throws NetworkException on error
     */
    public List<ProblemResponse> getAllProblems(int page, int limit) throws NetworkException {
        try {
            Call<List<ProblemResponse>> call = problemService.getAllProblems(page, limit);
            Response<List<ProblemResponse>> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                Log.d(TAG, "Fetched " + response.body().size() + " problems (page " + page + ")");
                return response.body();
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to fetch problems: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error fetching all problems", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Fetch all problems (non-paginated)
     * 
     * For initial load in development/small datasets
     * 
     * @return List of all ProblemResponse objects
     * @throws NetworkException on error
     */
    public List<ProblemResponse> getAllProblems() throws NetworkException {
        try {
            Call<List<ProblemResponse>> call = problemService.getAllProblems();
            Response<List<ProblemResponse>> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                Log.d(TAG, "Fetched all " + response.body().size() + " problems");
                return response.body();
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to fetch all problems: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error fetching problems", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Convert Retrofit error response to NetworkException
     */
    private NetworkException handleErrorResponse(Response<?> response) {
        int code = response.code();
        String message = response.message();

        NetworkException.ErrorType errorType;
        switch (code) {
            case 400:
                errorType = NetworkException.ErrorType.HTTP_400;
                break;
            case 404:
                errorType = NetworkException.ErrorType.HTTP_404;
                break;
            case 429:
                errorType = NetworkException.ErrorType.HTTP_429;
                break;
            case 500:
            default:
                errorType = NetworkException.ErrorType.HTTP_500;
        }

        return new NetworkException(errorType, code, message);
    }
}
