package com.leetquery.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.LiveData;
import com.leetquery.models.ProblemResponse;
import com.leetquery.models.StageResponse;
import com.leetquery.network.errors.NetworkException;
import com.leetquery.repositories.ProblemRepository;
import android.util.Log;
import java.util.List;

/**
 * Problem ViewModel
 * 
 * Manages learning stages and problem data
 * Provides LiveData for UI observation
 * Handles:
 * - Fetching stages
 * - Fetching problems by stage
 * - Fetching problem details
 * - Loading state
 * - Error state
 * 
 * Cluster 5: MVVM Pattern Implementation
 * Day 3: State Management & ViewModel
 * Production Readiness: Reactive UI updates with LiveData
 */
public class ProblemViewModel extends AndroidViewModel {

    private static final String TAG = "ProblemViewModel";

    private ProblemRepository problemRepository;

    // Loading state
    public MutableLiveData<Boolean> isLoadingStages = new MutableLiveData<>(false);
    public MutableLiveData<Boolean> isLoadingProblems = new MutableLiveData<>(false);
    public MutableLiveData<Boolean> isLoadingProblemDetail = new MutableLiveData<>(false);

    // Data
    public MutableLiveData<List<StageResponse>> stages = new MutableLiveData<>(null);
    public MutableLiveData<List<ProblemResponse>> problems = new MutableLiveData<>(null);
    public MutableLiveData<ProblemResponse> problemDetail = new MutableLiveData<>(null);

    // Error messages
    public MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    // Selected stage/problem
    public MutableLiveData<Long> selectedStageId = new MutableLiveData<>(null);
    public MutableLiveData<Long> selectedProblemId = new MutableLiveData<>(null);

    public ProblemViewModel(Application application) {
        super(application);
        this.problemRepository = new ProblemRepository();
    }

    /**
     * Fetch all learning stages
     * 
     * Stages ordered by displayOrder (BEGINNER → ADVANCED)
     * Called on app startup or refresh
     */
    public void fetchStages() {
        isLoadingStages.setValue(true);
        errorMessage.setValue(null);

        new Thread(() -> {
            try {
                List<StageResponse> stageList = problemRepository.getStages();
                stages.postValue(stageList);
                Log.d(TAG, "Fetched " + stageList.size() + " stages");
            } catch (NetworkException e) {
                Log.e(TAG, "Failed to fetch stages: " + e.getMessage());
                errorMessage.postValue(e.getMessage());
            } finally {
                isLoadingStages.postValue(false);
            }
        }).start();
    }

    /**
     * Fetch problems for a specific stage
     * 
     * @param stageId Stage identifier
     */
    public void fetchProblems(long stageId) {
        selectedStageId.setValue(stageId);
        isLoadingProblems.setValue(true);
        errorMessage.setValue(null);

        new Thread(() -> {
            try {
                List<ProblemResponse> problemList = problemRepository.getProblems(stageId);
                problems.postValue(problemList);
                Log.d(TAG, "Fetched " + problemList.size() + " problems for stage " + stageId);
            } catch (NetworkException e) {
                Log.e(TAG, "Failed to fetch problems: " + e.getMessage());
                errorMessage.postValue(e.getMessage());
            } finally {
                isLoadingProblems.postValue(false);
            }
        }).start();
    }

    /**
     * Fetch single problem detail
     * 
     * Used for problem detail view with solution explanation
     * 
     * @param problemId Problem identifier
     */
    public void fetchProblemDetail(long problemId) {
        selectedProblemId.setValue(problemId);
        isLoadingProblemDetail.setValue(true);
        errorMessage.setValue(null);

        new Thread(() -> {
            try {
                ProblemResponse problem = problemRepository.getProblem(problemId);
                problemDetail.postValue(problem);
                Log.d(TAG, "Fetched problem detail: " + problem.title);
            } catch (NetworkException e) {
                Log.e(TAG, "Failed to fetch problem detail: " + e.getMessage());
                errorMessage.postValue(e.getMessage());
            } finally {
                isLoadingProblemDetail.postValue(false);
            }
        }).start();
    }

    /**
     * Fetch all problems (useful for search/filter)
     */
    public void fetchAllProblems() {
        isLoadingProblems.setValue(true);
        errorMessage.setValue(null);

        new Thread(() -> {
            try {
                List<ProblemResponse> allProblems = problemRepository.getAllProblems();
                problems.postValue(allProblems);
                Log.d(TAG, "Fetched all " + allProblems.size() + " problems");
            } catch (NetworkException e) {
                Log.e(TAG, "Failed to fetch all problems: " + e.getMessage());
                errorMessage.postValue(e.getMessage());
            } finally {
                isLoadingProblems.postValue(false);
            }
        }).start();
    }

    /**
     * Refresh stages and problems
     * Called on pull-to-refresh
     */
    public void refresh() {
        fetchStages();
        Long stageId = selectedStageId.getValue();
        if (stageId != null) {
            fetchProblems(stageId);
        }
    }

    /**
     * Clear error message
     */
    public void clearError() {
        errorMessage.setValue(null);
    }
}
