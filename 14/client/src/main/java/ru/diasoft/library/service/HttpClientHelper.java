package ru.diasoft.library.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.diasoft.library.dto.request.HttpRequest;
import ru.diasoft.library.exception.ForbiddenOperationException;
import ru.diasoft.library.exception.HttpCallException;

@Component
public class HttpClientHelper {

    private final RestTemplate restTemplate;

    public HttpClientHelper(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @SuppressWarnings("unchecked")
    public <R> R call(HttpRequest httpRequest) {
        Object body = httpRequest.getBody();
        HttpHeaders headers = httpRequest.getHeaders();
        ParameterizedTypeReference<?> genericResponseType = httpRequest.getGenericResponseType();
        String url = httpRequest.getUrl();
        HttpMethod method = httpRequest.getMethod();

        try {
            HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);

            if (genericResponseType == null) {
                Class<R> responseClass = (Class<R>) httpRequest.getResponseType();
                return restTemplate.exchange(url, method, requestEntity, responseClass).getBody();
            }

            return restTemplate.exchange(url, method, requestEntity, (ParameterizedTypeReference<R>) genericResponseType).getBody();
        } catch (ForbiddenOperationException forbiddenOperationException) {
            throw forbiddenOperationException;
        } catch (Exception exception) {
            throw new HttpCallException("Failed to execute " + method + " request to " + url, exception);
        }
    }
}
