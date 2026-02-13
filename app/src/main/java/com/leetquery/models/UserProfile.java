package com.leetquery.models;

import com.google.gson.annotations.SerializedName;

/**
 * User profile model
 * 
 * Returned by:
 * - GET /auth/me (authenticated endpoint)
 * - Embedded in AuthResponse
 * 
 * Represents user identity information
 * 
 * Cluster 5: Matches backend User entity from Cluster 3
 */
public class UserProfile {

    @SerializedName("id")
    public long id;

    @SerializedName("username")
    public String username;

    @SerializedName("email")
    public String email;

    @SerializedName("firstName")
    public String firstName;

    @SerializedName("lastName")
    public String lastName;

    public UserProfile() {
    }

    public UserProfile(long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public UserProfile(long id, String username, String email, String firstName, String lastName) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getDisplayName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return username;
    }

    @Override
    public String toString() {
        return "UserProfile{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}
