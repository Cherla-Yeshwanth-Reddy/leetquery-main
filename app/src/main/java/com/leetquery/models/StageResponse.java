package com.leetquery.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Learning stage response model
 * 
 * Returned by: GET /stages
 * 
 * Represents a learning progression stage in the LeetQuery curriculum
 * Example stages: SELECT Basics, Joins & Aggregation, Window Functions, etc.
 * 
 * Cluster 5: Matches backend Stage entity from Cluster 4
 */
public class StageResponse {

    @SerializedName("id")
    public long id;

    @SerializedName("stageName")
    public String stageName;

    @SerializedName("description")
    public String description;

    @SerializedName("displayOrder")
    public int displayOrder; // Determines UI ordering

    @SerializedName("difficultyLevel")
    public String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED

    @SerializedName("isActive")
    public boolean isActive;

    public StageResponse() {
    }

    public StageResponse(long id, String stageName, String description, int displayOrder, String difficultyLevel) {
        this.id = id;
        this.stageName = stageName;
        this.description = description;
        this.displayOrder = displayOrder;
        this.difficultyLevel = difficultyLevel;
        this.isActive = true;
    }

    @Override
    public String toString() {
        return "StageResponse{" +
                "id=" + id +
                ", stageName='" + stageName + '\'' +
                ", description='" + description + '\'' +
                ", displayOrder=" + displayOrder +
                ", difficultyLevel='" + difficultyLevel + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}
