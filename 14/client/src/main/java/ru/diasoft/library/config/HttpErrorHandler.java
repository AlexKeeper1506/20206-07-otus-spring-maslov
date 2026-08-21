package ru.diasoft.library.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResponseErrorHandler;
import ru.diasoft.library.exception.ForbiddenOperationException;
import ru.diasoft.library.exception.HttpCallException;

import java.io.IOException;

@Component
public class HttpErrorHandler implements ResponseErrorHandler {

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        HttpStatusCode statusCode = response.getStatusCode();
        return statusCode.is4xxClientError() || statusCode.is5xxServerError();
    }

    @Override
    public void handleError(ClientHttpResponse response) throws IOException {
        HttpStatusCode statusCode = response.getStatusCode();

        if (statusCode.equals(HttpStatus.FORBIDDEN)) {
            throw new ForbiddenOperationException("This operation is forbidden");
        } else if (statusCode.is5xxServerError()) {
            throw new HttpCallException("External system returned an internal server error");
        }
    }
}
