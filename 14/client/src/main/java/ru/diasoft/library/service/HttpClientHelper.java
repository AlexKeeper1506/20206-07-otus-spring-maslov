package ru.diasoft.library.service;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.diasoft.library.dto.request.HttpRequest;
import ru.diasoft.library.exception.ForbiddenOperationException;
import ru.diasoft.library.exception.HttpCallException;
import ru.diasoft.library.exception.ServiceUnavailableException;

import java.util.function.Supplier;

@Component
public class HttpClientHelper {

    private static final Logger logger = LoggerFactory.getLogger(HttpClientHelper.class);

    private final RestTemplate restTemplate;
    private final CircuitBreaker circuitBreaker;

    public HttpClientHelper(RestTemplate restTemplate,CircuitBreaker circuitBreaker) {
        this.restTemplate = restTemplate;
        this.circuitBreaker = circuitBreaker;

        this.circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        logger.info("Circuit breaker {} state changed from {} to {}",
                                event.getCircuitBreakerName(),
                                event.getStateTransition().getFromState(),
                                event.getStateTransition().getToState()
                        )
                )
                .onCallNotPermitted(event ->
                        logger.warn("Circuit breaker {} rejected call",
                                event.getCircuitBreakerName()
                        )
                )
                .onError(event ->
                        logger.error("Circuit breaker {} recorded error: {}",
                                event.getCircuitBreakerName(),
                                event.getThrowable().getMessage()
                        )
                );
    }

    @SuppressWarnings("unchecked")
    public <R> R call(HttpRequest httpRequest) {
        Supplier<R> httpCallSupplier = () -> executeHttpCall(httpRequest);
        Supplier<R> protectedSupplier = CircuitBreaker.decorateSupplier(
                circuitBreaker,
                httpCallSupplier
        );

        try {
            return protectedSupplier.get();
        } catch (CallNotPermittedException callNotPermittedException) {
            logger.warn("Circuit breaker is OPEN. Request rejected: {} {}", httpRequest.getMethod(), httpRequest.getUrl());
            throw new ServiceUnavailableException("Service temporarily unavailable: " + httpRequest.getUrl(), callNotPermittedException);
        }
    }

    @SuppressWarnings("unchecked")
    private <R> R executeHttpCall(HttpRequest httpRequest) {
        Object body = httpRequest.getBody();
        HttpHeaders headers = httpRequest.getHeaders();
        ParameterizedTypeReference<?> genericResponseType = httpRequest.getGenericResponseType();
        String url = httpRequest.getUrl();
        HttpMethod method = httpRequest.getMethod();

        try {
            HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);
            if (genericResponseType == null) {
                Class<R> responseClass = (Class<R>) httpRequest.getResponseType();
                R response = restTemplate.exchange(url, method, requestEntity, responseClass).getBody();
                logger.debug("Successfully executed {} request to {}", method, url);
                return response;
            }

            R response = restTemplate.exchange(
                    url,
                    method,
                    requestEntity,
                    (ParameterizedTypeReference<R>) genericResponseType
            ).getBody();
            logger.debug("Successfully executed {} request to {}", method, url);
            return response;
        } catch (ForbiddenOperationException forbiddenOperationException) {
            logger.warn("Forbidden operation: {} {}", method, url);
            throw forbiddenOperationException;
        } catch (Exception exception) {
            logger.error("Failed to execute {} request to {}: {}", method, url, exception.getMessage());
            throw new HttpCallException("Failed to execute " + method + " request to " + url, exception);
        }
    }
}
