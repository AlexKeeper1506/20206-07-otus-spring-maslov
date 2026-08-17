package ru.diasoft.library.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import ru.diasoft.library.dto.response.ErrorResponse;
import ru.diasoft.library.exception.JwtAuthenticationException;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErrorResponse errorResponse = authException instanceof JwtAuthenticationException jwtException
                ? createJwtErrorResponse(jwtException)
                : createGeneralErrorResponse();

        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }

    private ErrorResponse createJwtErrorResponse(JwtAuthenticationException jwtAuthenticationException) {
        return new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                jwtAuthenticationException.getMessage(),
                LocalDateTime.now()
        );
    }

    private ErrorResponse createGeneralErrorResponse() {
        return new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Authentication failed",
                LocalDateTime.now()
        );
    }
}