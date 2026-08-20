package ru.diasoft.library.enums;

public enum JwtErrorType {
    INVALID_TOKEN("Invalid JWT token"),
    EXPIRED_TOKEN("JWT token has expired"),
    MALFORMED_TOKEN("Malformed JWT token"),
    VALIDATION_FAILED("JWT token validation failed"),
    USER_NOT_FOUND("User not found for token");

    private final String defaultMessage;

    JwtErrorType(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
