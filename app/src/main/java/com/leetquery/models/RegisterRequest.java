package com.leetquery.models;

import com.google.gson.annotations.SerializedName;

/**
 * User registration request model
 * 
 * Sent to: POST /auth/register
 * 
 * Validation rules (enforced by backend):
 * - email: Valid email format, must be unique
 * - username: 3-50 alphanumeric + underscore/hyphen, must be unique
 * - password: 8+ characters, must include uppercase, lowercase, special character
 * 
 * Cluster 5: Matches backend RegisterRequest DTO from Cluster 3
 */
public class RegisterRequest {

    @SerializedName("email")
    public String email;

    @SerializedName("username")
    public String username;

    @SerializedName("password")
    public String password;

    public RegisterRequest() {
    }

    public RegisterRequest(String email, String username, String password) {
        this.email = email;
        this.username = username;
        this.password = password;
    }

    @Override
    public String toString() {
        return "RegisterRequest{" +
                "email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", password='***REDACTED***'" +
                '}';
    }
}
