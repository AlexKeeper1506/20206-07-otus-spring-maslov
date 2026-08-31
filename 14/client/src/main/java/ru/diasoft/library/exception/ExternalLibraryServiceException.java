package ru.diasoft.library.exception;

public class ExternalLibraryServiceException extends ServiceUnavailableException {

    public ExternalLibraryServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
