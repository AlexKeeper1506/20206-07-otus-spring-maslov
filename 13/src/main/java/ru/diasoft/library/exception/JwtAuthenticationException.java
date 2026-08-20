package ru.diasoft.library.exception;

import org.springframework.security.core.AuthenticationException;
import ru.diasoft.library.enums.JwtErrorType;

public class JwtAuthenticationException extends AuthenticationException {

    private final JwtErrorType errorType;

    private JwtAuthenticationException(JwtErrorType errorType) {
        super(errorType.getDefaultMessage());
        this.errorType = errorType;
    }

    public JwtErrorType getErrorType() {
        return errorType;
    }

    public static JwtAuthenticationException invalidToken() {
        return new JwtAuthenticationException(JwtErrorType.INVALID_TOKEN);
    }

    public static JwtAuthenticationException expiredToken() {
        return new JwtAuthenticationException(JwtErrorType.EXPIRED_TOKEN);
    }

    public static JwtAuthenticationException malformedToken() {
        return new JwtAuthenticationException(JwtErrorType.MALFORMED_TOKEN);
    }

    public static JwtAuthenticationException validationFailed() {
        return new JwtAuthenticationException(JwtErrorType.VALIDATION_FAILED);
    }

    public static JwtAuthenticationException userNotFound() {
        return new JwtAuthenticationException(JwtErrorType.USER_NOT_FOUND);
    }
}
