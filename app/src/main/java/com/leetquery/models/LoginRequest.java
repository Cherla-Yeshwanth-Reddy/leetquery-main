package com.leetquery.models;

import com.google.gson.annotations.SerializedName;

/**
 * User login request model
 * 
 * Sent to: POST /auth/login
 * 
 * The 'username' field accepts either:
 * - Actual username (e.g., "john_learner")
 * - Email address (e.g., "john@leetquery.local")
 * 
 * Backend validation (Cluster 3):
 * - Checks if username exists as User.username or User.email
 * - Compares password with BCrypt hash
 * - Returns 401 if either doesn't match
 * 
 * Cluster 5: Matches backend LoginRequest DTO from Cluster 3
 */
public class LoginRequest {

    @SerializedName("username")
    public String username; // Can be username OR email

    @SerializedName("password")
    public String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public String toString() {
        return "LoginRequest{" +
                "username='" + username + '\'' +
                ", password='***REDACTED***'" +
                '}';
    }
}
