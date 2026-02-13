package com.leetquery.network.interceptors;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

/**
 * JWT Token Authentication Interceptor
 * 
 * Automatically adds Authorization header with Bearer token to all outgoing requests
 * 
 * Flow:
 * 1. Retrieve access_token from EncryptedSharedPreferences
 * 2. Add "Authorization: Bearer {token}" header to request
 * 3. Send request
 * 4. If 401 Unauthorized returned, trigger token refresh
 * 5. Retry request with new token
 * 6. Otherwise, return response
 * 
 * Cluster 5: Android Token Management Implementation
 * Production Readiness: Secure token storage + automatic refresh
 */
public class AuthTokenInterceptor implements Interceptor {

    private static final String TAG = "AuthTokenInterceptor";
    private static final String PREF_NAME = "leetquery_secure_auth";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String TOKEN_TYPE = "Bearer";

    private final Context context;
    private final TokenRefreshListener refreshListener;

    /**
     * Callback interface for token refresh events
     * 
     * Used by application to handle token refresh logic
     * Called when 401 received (token expired)
     */
    public interface TokenRefreshListener {
        /**
         * Called when access token is expired and needs refresh
         * 
         * Implementation should:
         * 1. Call backend /auth/refresh endpoint with refresh_token
         * 2. Store new access_token in EncryptedSharedPreferences
         * 3. Return new access_token or null if refresh failed
         * 
         * @param refreshToken Current refresh token
         * @return New access token, or null if refresh failed
         */
        String onTokenExpired(String refreshToken);
    }

    public AuthTokenInterceptor(Context context, TokenRefreshListener refreshListener) {
        this.context = context;
        this.refreshListener = refreshListener;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        // Get current access token
        String accessToken = getAccessToken();
        
        // Build request with Authorization header if token exists
        Request.Builder requestBuilder = chain.request().newBuilder();
        if (accessToken != null && !accessToken.isEmpty()) {
            requestBuilder.addHeader(HEADER_AUTHORIZATION, TOKEN_TYPE + " " + accessToken);
        }
        
        Request newRequest = requestBuilder.build();
        Response response = chain.proceed(newRequest);
        
        // If 401 Unauthorized, try to refresh token and retry
        if (response.code() == 401 && refreshListener != null) {
            String refreshToken = getRefreshToken();
            if (refreshToken != null) {
                // Attempt token refresh
                String newAccessToken = refreshListener.onTokenExpired(refreshToken);
                
                if (newAccessToken != null) {
                    // Retry original request with new token
                    Request retryRequest = chain.request()
                            .newBuilder()
                            .header(HEADER_AUTHORIZATION, TOKEN_TYPE + " " + newAccessToken)
                            .build();
                    
                    response.close(); // Close failed response
                    return chain.proceed(retryRequest); // Retry request
                }
            }
        }
        
        return response;
    }

    /**
     * Retrieve encrypted access token from secure storage
     * 
     * @return Access token string, or null if not stored
     */
    private String getAccessToken() {
        try {
            SharedPreferences prefs = getEncryptedPreferences();
            return prefs.getString(KEY_ACCESS_TOKEN, null);
        } catch (Exception e) {
            android.util.Log.e(TAG, "Failed to retrieve access token", e);
            return null;
        }
    }

    /**
     * Retrieve encrypted refresh token from secure storage
     * 
     * @return Refresh token string, or null if not stored
     */
    private String getRefreshToken() {
        try {
            SharedPreferences prefs = getEncryptedPreferences();
            return prefs.getString(KEY_REFRESH_TOKEN, null);
        } catch (Exception e) {
            android.util.Log.e(TAG, "Failed to retrieve refresh token", e);
            return null;
        }
    }

    /**
     * Get EncryptedSharedPreferences instance
     * 
     * Uses Android Security library for encryption at rest
     * Automatically encrypts/decrypts key-value pairs
     * 
     * @return EncryptedSharedPreferences instance
     */
    private SharedPreferences getEncryptedPreferences() throws Exception {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        return EncryptedSharedPreferences.create(
                context,
                PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }
}
