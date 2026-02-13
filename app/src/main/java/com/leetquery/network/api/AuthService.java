package com.leetquery.network.api;

import com.leetquery.models.AuthResponse;
import com.leetquery.models.LoginRequest;
import com.leetquery.models.RegisterRequest;
import com.leetquery.models.UserProfile;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * LeetQuery Authentication API Service
 * 
 * Implements JWT-based authentication endpoints from Cluster 3
 * 
 * Endpoints (relative to base URL):
 * - POST /auth/login - Authenticate with username/email + password
 * - POST /auth/register - Create new user account
 * - POST /auth/refresh - Refresh expired access token
 * - POST /auth/logout - Invalidate tokens (client-side)
 * - GET /auth/me - Get current user profile
 */
public interface AuthService {

    /**
     * User registration endpoint
     * 
     * @param request RegisterRequest with email, username, password validation
     * @return AuthResponse with access_token, refresh_token, user details
     * @throws ClientException (400) - Validation failed (weak password, duplicate email/username)
     * @throws ServerException (500) - Database error
     */
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    /**
     * User login endpoint
     * 
     * Request body accepts:
     * - username: "john_learner" or "john@leetquery.local" (flexible)
     * - password: "Learn@123"
     * 
     * @param request LoginRequest with username (email or username) + password
     * @return AuthResponse with tokens and user profile
     * @throws ClientException (401) - Invalid credentials
     * @throws ClientException (404) - User not found
     */
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    /**
     * Token refresh endpoint
     * 
     * Uses the refresh_token from Authorization header to issue new access_token
     * Called automatically when access_token expires (status 401)
     * 
     * @param refreshToken Bearer token from previous login/refresh response
     * @return AuthResponse with new access_token (refresh_token unchanged)
     * @throws ClientException (401) - Refresh token invalid/expired
     */
    @POST("auth/refresh")
    Call<AuthResponse> refreshToken(@Header("Authorization") String refreshToken);

    /**
     * Logout endpoint (for backend token blacklist, if implemented)
     * 
     * On Android side: Discard tokens from EncryptedSharedPreferences
     * On backend side (future): Add token to blacklist to prevent refresh token reuse
     * 
     * @param authToken Bearer token (for audit logging)
     * @return Generic response with success message
     */
    @POST("auth/logout")
    Call<Void> logout(@Header("Authorization") String authToken);

    /**
     * Get current user profile
     * 
     * Requires valid access token in Authorization header
     * Used to verify authentication is working after login
     * 
     * @return UserProfile with id, username, email, first/last name
     * @throws ClientException (401) - Token invalid/expired
     * @throws ClientException (403) - Insufficient permissions
     */
    @GET("auth/me")
    Call<UserProfile> getCurrentUser();
}
