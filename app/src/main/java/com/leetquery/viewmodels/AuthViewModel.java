package com.leetquery.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.LiveData;
import com.leetquery.models.AuthResponse;
import com.leetquery.models.UserProfile;
import com.leetquery.network.errors.NetworkException;
import com.leetquery.repositories.AuthRepository;
import android.util.Log;

/**
 * Authentication ViewModel
 * 
 * Manages user authentication state and operations
 * Provides LiveData for UI observation
 * Handles:
 * - User registration
 * - User login
 * - Token refresh
 * - Logout
 * - Loading state
 * - Error state
 * 
 * Cluster 5: MVVM Pattern Implementation
 * Day 3: State Management & ViewModel
 * Production Readiness: Reactive UI updates with LiveData
 */
public class AuthViewModel extends AndroidViewModel {

    private static final String TAG = "AuthViewModel";

    private AuthRepository authRepository;

    // Loading state
    public MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    // Current user (null if not logged in)
    public MutableLiveData<UserProfile> currentUser = new MutableLiveData<>(null);

    // Error messages (show toast/snackbar)
    public MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    // Login/registration success callback
    public MutableLiveData<Boolean> authSuccess = new MutableLiveData<>(false);

    // Login state
    public MutableLiveData<Boolean> isLoggedIn = new MutableLiveData<>(false);

    public AuthViewModel(Application application) {
        super(application);
        this.authRepository = new AuthRepository(application.getApplicationContext());
        
        // Check if already logged in
        isLoggedIn.setValue(authRepository.isLoggedIn());
        if (authRepository.isLoggedIn()) {
            currentUser.setValue(authRepository.getCachedUserProfile());
        }
    }

    /**
     * Register new user
     * 
     * Async callback-based approach
     * 
     * @param email User email
     * @param username User username
     * @param password User password
     */
    public void register(String email, String username, String password) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        new Thread(() -> {
            try {
                AuthResponse response = authRepository.register(email, username, password);
                
                // Update UI on main thread
                currentUser.postValue(response.user);
                isLoggedIn.postValue(true);
                authSuccess.postValue(true);
                
                Log.d(TAG, "Registration successful for: " + email);
            } catch (NetworkException e) {
                Log.e(TAG, "Registration failed: " + e.getMessage());
                errorMessage.postValue(e.getMessage());
                authSuccess.postValue(false);
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    /**
     * Login user
     * 
     * @param usernameOrEmail Username or email
     * @param password User password
     */
    public void login(String usernameOrEmail, String password) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        new Thread(() -> {
            try {
                AuthResponse response = authRepository.login(usernameOrEmail, password);
                
                currentUser.postValue(response.user);
                isLoggedIn.postValue(true);
                authSuccess.postValue(true);
                
                Log.d(TAG, "Login successful for: " + usernameOrEmail);
            } catch (NetworkException e) {
                Log.e(TAG, "Login failed: " + e.getMessage());
                errorMessage.postValue(e.getMessage());
                authSuccess.postValue(false);
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    /**
     * Refresh access token
     * 
     * Called internally when token expires
     * Can also be called manually
     * 
     * @return New access token, or null if refresh failed
     */
    public String refreshToken() {
        try {
            String newToken = authRepository.refreshToken();
            Log.d(TAG, "Token refreshed successfully");
            return newToken;
        } catch (NetworkException e) {
            Log.e(TAG, "Token refresh failed: " + e.getMessage());
            errorMessage.postValue("Session expired. Please login again.");
            logout();
            return null;
        }
    }

    /**
     * Logout user
     * Clears local tokens and user data
     */
    public void logout() {
        authRepository.logout();
        currentUser.setValue(null);
        isLoggedIn.setValue(false);
        errorMessage.setValue(null);
        Log.d(TAG, "User logged out");
    }

    /**
     * Get current access token (for manual API calls)
     */
    public String getAccessToken() {
        return authRepository.getAccessToken();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedInSync() {
        return authRepository.isLoggedIn();
    }
}
