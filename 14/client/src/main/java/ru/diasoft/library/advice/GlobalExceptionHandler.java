package ru.diasoft.library.advice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.diasoft.library.dto.response.ErrorResponse;
import ru.diasoft.library.exception.ForbiddenOperationException;
import ru.diasoft.library.exception.HttpCallException;
import ru.diasoft.library.exception.ServiceUnavailableException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleServiceUnavailableException(ServiceUnavailableException serviceUnavailableException) {
        return new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Service unavailable: " + serviceUnavailableException.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleForbiddenOperationException(ForbiddenOperationException forbiddenOperationException) {
        return new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                forbiddenOperationException.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(HttpCallException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorResponse handleHttpCallException(HttpCallException httpCallException) {
        return new ErrorResponse(
                HttpStatus.BAD_GATEWAY.value(),
                "Error during an http call: " + httpCallException.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGenericException(Exception exception) {
        return new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred: " + exception.getMessage(),
                LocalDateTime.now()
        );
    }
}
