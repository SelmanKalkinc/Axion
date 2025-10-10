package com.axion.user.exception;

//AI Generated

public enum UserErrorCode {
    USER_NOT_FOUND(404, "User not found"),
    EMAIL_ALREADY_EXISTS(400, "Email already in use"),
    INVALID_FULL_NAME(400, "Full name must contain only letters and spaces"),
    INVALID_EMAIL(400, "Email cannot be null or empty"),
    UNAUTHORIZED_UPDATE(403, "USER can only update their own record"),
    UNAUTHORIZED_MANAGER_UPDATE(403, "MANAGER can only update USER status"),
    ONLY_ADMIN_CAN_DELETE(403, "Only ADMIN can delete users"),
    PASSWORD_EMPTY(400, "Password cannot be null or empty"),
    INTERNAL_ERROR(500, "Internal server error");

    private final int code;
    private final String message;

    UserErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
