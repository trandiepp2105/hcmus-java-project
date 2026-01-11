package com.hotello.androidclient.model.user;

import com.google.gson.annotations.SerializedName;

/**
 * Request model for creating a new user
 * This DTO is sent to the backend API when creating a user account
 * 
 * @author Hotello Android Team
 * @version 1.0
 */
public class CreateUserRequest {
    
    @SerializedName("username")
    private String username;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("password")
    private String password;
    
    /**
     * Default constructor
     */
    public CreateUserRequest() {
    }
    
    /**
     * Constructor with all fields
     * 
     * @param username the username (3-50 characters, unique)
     * @param email the email address (must be valid format, unique)
     * @param password the password (minimum 6 characters)
     */
    public CreateUserRequest(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    // Getters and Setters
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    @Override
    public String toString() {
        return "CreateUserRequest{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}
