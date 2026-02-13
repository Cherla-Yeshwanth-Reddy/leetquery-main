package com.leetquery.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * SQL problem/exercise response model
 * 
 * Returned by:
 * - GET /stages/{stageId}/problems
 * - GET /problems/{problemId}
 * - GET /problems (all problems)
 * 
 * Represents a single SQL learning exercise
 * Example: "Select All Users" (EASY), "Join Two Tables" (MEDIUM), etc.
 * 
 * Cluster 5: Matches backend Problem entity from Cluster 4
 */
public class ProblemResponse {

    @SerializedName("id")
    public long id;

    @SerializedName("stageId")
    public long stageId; // Foreign key to stage

    @SerializedName("title")
    public String title; // Problem title

    @SerializedName("description")
    public String description; // Problem statement/requirements

    @SerializedName("difficulty")
    public String difficulty; // EASY, MEDIUM, HARD

    @SerializedName("sqlTemplate")
    public String sqlTemplate; // Template code shown to user

    @SerializedName("expectedOutput")
    public String expectedOutput; // Expected query result for validation

    @SerializedName("hints")
    public List<String> hints; // Helpful hints (JSON array)

    @SerializedName("solutionExplanation")
    public String solutionExplanation; // How to solve explanation

    @SerializedName("displayOrder")
    public int displayOrder; // UI ordering within stage

    @SerializedName("isActive")
    public boolean isActive; // Availability flag

    public ProblemResponse() {
    }

    public ProblemResponse(long id, long stageId, String title, String description, String difficulty, int displayOrder) {
        this.id = id;
        this.stageId = stageId;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.displayOrder = displayOrder;
        this.isActive = true;
    }

    /**
     * Get difficulty level as integer for sorting
     * 
     * @return 1 for EASY, 2 for MEDIUM, 3 for HARD
     */
    public int getDifficultyLevel() {
        if ("EASY".equals(difficulty)) return 1;
        if ("MEDIUM".equals(difficulty)) return 2;
        if ("HARD".equals(difficulty)) return 3;
        return 0;
    }

    /**
     * Check if problem is available for user
     * 
     * @return true if problem is marked active
     */
    public boolean isAvailable() {
        return isActive;
    }

    @Override
    public String toString() {
        return "ProblemResponse{" +
                "id=" + id +
                ", stageId=" + stageId +
                ", title='" + title + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", displayOrder=" + displayOrder +
                ", isActive=" + isActive +
                '}';
    }
}
