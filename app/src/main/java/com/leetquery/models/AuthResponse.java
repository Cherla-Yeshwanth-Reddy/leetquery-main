package com.leetquery.models;

import com.google.gson.annotations.SerializedName;

/**
 * User authentication response model
 * 
 * Returned by:
 * - POST /auth/register
 * - POST /auth/login
 * - POST /auth/refresh
 * 
 * Cluster 5: Matches backend AuthResponse DTO from Cluster 3
 */
public class AuthResponse {

    @SerializedName("access_token")
    public String accessToken;

    @SerializedName("refresh_token")
    public String refreshToken;

    @SerializedName("token_type")
    public String tokenType; // "Bearer"

    @SerializedName("expires_in")
    public long expiresIn; // seconds (86400 = 24 hours)

    @SerializedName("user")
    public UserProfile user;

    public AuthResponse() {
    }

    public AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UserProfile user) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    @Override
    public String toString() {
        return "AuthResponse{" +
                "accessToken='" + (accessToken != null ? accessToken.substring(0, Math.min(20, accessToken.length())) + "..." : "null") + '\'' +
                ", tokenType='" + tokenType + '\'' +
                ", expiresIn=" + expiresIn +
                ", user=" + user +
                '}';
    }
}
