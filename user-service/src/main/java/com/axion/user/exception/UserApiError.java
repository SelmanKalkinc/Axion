package com.axion.user.exception;

import java.time.Instant;

// AI Generated

public class UserApiError {
    private String timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    public UserApiError(int status, String error, String message, String path) {
        this.timestamp = Instant.now().toString();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    // Getters
    public String getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
}
