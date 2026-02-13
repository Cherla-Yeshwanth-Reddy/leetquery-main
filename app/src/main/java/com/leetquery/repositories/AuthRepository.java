package com.leetquery.repositories;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import com.google.gson.Gson;
import com.leetquery.models.AuthResponse;
import com.leetquery.models.LoginRequest;
import com.leetquery.models.RegisterRequest;
import com.leetquery.models.UserProfile;
import com.leetquery.network.api.AuthService;
import com.leetquery.network.config.RetrofitClient;
import com.leetquery.network.errors.NetworkException;
import retrofit2.Call;
import retrofit2.Response;
import java.io.IOException;

/**
 * Authentication Repository
 * 
 * Handles:
 * - User registration, login, token refresh
 * - Secure token storage (EncryptedSharedPreferences)
 * - Error handling and network exception conversion
 * - Automatic token refresh on 401
 * 
 * Cluster 5: Repository Pattern for network calls
 * Day 2: Token management & error handling
 * Production Readiness: Secure token lifecycle management
 */
public class AuthRepository {

    private static final String TAG = "AuthRepository";
    private static final String PREF_NAME = "leetquery_secure_auth";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_PROFILE = "user_profile";
    private static final String KEY_TOKEN_EXPIRY = "token_expiry";

    private AuthService authService;
    private SharedPreferences encryptedPrefs;
    private final Context context;
    private final Gson gson = new Gson();

    public AuthRepository(Context context) {
        this.context = context;
        this.authService = RetrofitClient.getInstance().getAuthService();
        initializeEncryptedPreferences();
    }

    /**
     * Initialize encrypted shared preferences
     * Uses Android Security library for encryption at rest
     */
    private void initializeEncryptedPreferences() {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            encryptedPrefs = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize encrypted preferences", e);
        }
    }

    /**
     * Register new user account
     * 
     * @param email User email address
     * @param username User username (3-50 alphanumeric + special)
     * @param password Password (8+ chars, mixed case, special char)
     * @return AuthResponse with tokens and user profile
     * @throws NetworkException on error
     */
    public AuthResponse register(String email, String username, String password) throws NetworkException {
        try {
            RegisterRequest request = new RegisterRequest(email, username, password);
            Call<AuthResponse> call = authService.register(request);
            Response<AuthResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                AuthResponse authResponse = response.body();
                saveTokens(authResponse);
                return authResponse;
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Registration failed: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error during registration", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * User login
     * 
     * Username field accepts both username and email
     * 
     * @param usernameOrEmail Username or email address
     * @param password User password
     * @return AuthResponse with tokens and user profile
     * @throws NetworkException on error (401 for invalid credentials)
     */
    public AuthResponse login(String usernameOrEmail, String password) throws NetworkException {
        try {
            LoginRequest request = new LoginRequest(usernameOrEmail, password);
            Call<AuthResponse> call = authService.login(request);
            Response<AuthResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                AuthResponse authResponse = response.body();
                saveTokens(authResponse);
                return authResponse;
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Login failed: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error during login", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Refresh expired access token
     * 
     * Called when access token expires (401 response)
     * Uses stored refresh token to get new access token
     * 
     * @return New access token string
     * @throws NetworkException if refresh fails
     */
    public String refreshToken() throws NetworkException {
        try {
            String refreshToken = getRefreshToken();
            if (refreshToken == null) {
                throw new NetworkException(NetworkException.ErrorType.HTTP_401, 401, "Refresh token not found");
            }

            String authHeader = "Bearer " + refreshToken;
            Call<AuthResponse> call = authService.refreshToken(authHeader);
            Response<AuthResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                AuthResponse authResponse = response.body();
                saveTokens(authResponse);
                return authResponse.accessToken;
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Token refresh failed: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error during token refresh", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Get current user profile
     * 
     * Requires valid access token
     * Can be called after login to verify authentication
     * 
     * @return UserProfile with id, username, email, name
     * @throws NetworkException on error
     */
    public UserProfile getCurrentUser() throws NetworkException {
        try {
            Call<UserProfile> call = authService.getCurrentUser();
            Response<UserProfile> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                UserProfile userProfile = response.body();
                saveUserProfile(userProfile);
                return userProfile;
            } else {
                throw handleErrorResponse(response);
            }
        } catch (IOException e) {
            Log.e(TAG, "Get current user failed: " + e.getMessage(), e);
            throw new NetworkException(NetworkException.ErrorType.NETWORK_UNAVAILABLE, 0, e.getMessage());
        } catch (NetworkException e) {
            throw e;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error getting current user", e);
            throw new NetworkException(NetworkException.ErrorType.UNKNOWN, 0, e.getMessage());
        }
    }

    /**
     * Logout (client-side token discard)
     * 
     * Removes tokens from secure storage
     * Server-side token blacklist (if implemented) can be called separately
     */
    public void logout() {
        try {
            // Call backend logout endpoint for audit logging (optional)
            String accessToken = getAccessToken();
            if (accessToken != null) {
                String authHeader = "Bearer " + accessToken;
                authService.logout(authHeader).execute();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calling logout endpoint", e);
        } finally {
            // Clear tokens locally regardless of endpoint success
            clearTokens();
        }
    }

    /**
     * Check if user is logged in
     * 
     * @return true if access token exists
     */
    public boolean isLoggedIn() {
        return getAccessToken() != null;
    }

    /**
     * Save tokens to encrypted storage
     * 
     * @param authResponse AuthResponse with tokens
     */
    private void saveTokens(AuthResponse authResponse) {
        try {
            if (encryptedPrefs != null) {
                SharedPreferences.Editor editor = encryptedPrefs.edit();
                editor.putString(KEY_ACCESS_TOKEN, authResponse.accessToken);
                editor.putString(KEY_REFRESH_TOKEN, authResponse.refreshToken);
                editor.putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() + (authResponse.expiresIn * 1000));
                editor.apply();
                Log.d(TAG, "Tokens saved successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to save tokens", e);
        }
    }

    /**
     * Save user profile to encrypted storage
     */
    private void saveUserProfile(UserProfile profile) {
        try {
            if (encryptedPrefs != null) {
                String profileJson = gson.toJson(profile);
                SharedPreferences.Editor editor = encryptedPrefs.edit();
                editor.putString(KEY_USER_PROFILE, profileJson);
                editor.apply();
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to save user profile", e);
        }
    }

    /**
     * Get stored access token
     */
    public String getAccessToken() {
        try {
            if (encryptedPrefs != null) {
                return encryptedPrefs.getString(KEY_ACCESS_TOKEN, null);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to retrieve access token", e);
        }
        return null;
    }

    /**
     * Get stored refresh token
     */
    public String getRefreshToken() {
        try {
            if (encryptedPrefs != null) {
                return encryptedPrefs.getString(KEY_REFRESH_TOKEN, null);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to retrieve refresh token", e);
        }
        return null;
    }

    /**
     * Get cached user profile
     */
    public UserProfile getCachedUserProfile() {
        try {
            if (encryptedPrefs != null) {
                String profileJson = encryptedPrefs.getString(KEY_USER_PROFILE, null);
                if (profileJson != null) {
                    return gson.fromJson(profileJson, UserProfile.class);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to retrieve user profile", e);
        }
        return null;
    }

    /**
     * Clear all tokens
     * Called on logout
     */
    private void clearTokens() {
        try {
            if (encryptedPrefs != null) {
                SharedPreferences.Editor editor = encryptedPrefs.edit();
                editor.remove(KEY_ACCESS_TOKEN);
                editor.remove(KEY_REFRESH_TOKEN);
                editor.remove(KEY_USER_PROFILE);
                editor.remove(KEY_TOKEN_EXPIRY);
                editor.apply();
                Log.d(TAG, "Tokens cleared");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to clear tokens", e);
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
            case 401:
                errorType = NetworkException.ErrorType.HTTP_401;
                break;
            case 403:
                errorType = NetworkException.ErrorType.HTTP_403;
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
