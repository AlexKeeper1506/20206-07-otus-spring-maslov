package ru.diasoft.library.dto.request;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import ru.diasoft.library.exception.HttpCallException;

public final class HttpRequest {

    private final HttpMethod method;
    private final String url;
    private final HttpHeaders headers;
    private final Object body;
    private final Class<?> responseType;
    private final ParameterizedTypeReference<?> genericResponseType;

    public HttpRequest(
            HttpMethod method,
            String url,
            HttpHeaders headers,
            Object body,
            Class<?> responseType,
            ParameterizedTypeReference<?> genericResponseType
    ) {
        this.method = method;
        this.url = url;
        this.headers = headers;
        this.body = body;
        this.responseType = responseType;
        this.genericResponseType = genericResponseType;
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public HttpHeaders getHeaders() {
        return headers;
    }

    public Object getBody() {
        return body;
    }

    public Class<?> getResponseType() {
        return responseType;
    }

    public ParameterizedTypeReference<?> getGenericResponseType() {
        return genericResponseType;
    }

    public static HttpRequestBuilder builder() {
        return new HttpRequestBuilder();
    }

    public static final class HttpRequestBuilder {

        private HttpMethod method;
        private String url;
        private final HttpHeaders headers = new HttpHeaders();
        private Object body;
        private Class<?> responseType;
        private ParameterizedTypeReference<?> genericResponseType;

        public HttpRequestBuilder get() {
            this.method = HttpMethod.GET;
            return this;
        }

        public HttpRequestBuilder post() {
            this.method = HttpMethod.POST;
            headers.setContentType(MediaType.APPLICATION_JSON);
            return this;
        }

        public HttpRequestBuilder url(String url) {
            this.url = url;
            return this;
        }

        public HttpRequestBuilder auth(String token) {
            if (token != null) {
                headers.set("Authorization", "Bearer " + token);
            }

            return this;
        }

        public HttpRequestBuilder body(Object body) {
            this.body = body;
            return this;
        }

        public HttpRequestBuilder responseType(Class<?> responseType) {
            this.responseType = responseType;
            this.genericResponseType = null;
            return this;
        }

        public HttpRequestBuilder responseType(ParameterizedTypeReference<?> responseType) {
            this.genericResponseType = responseType;
            this.responseType = null;
            return this;
        }

        public HttpRequest build() {
            validateRequest();
            return new HttpRequest(method, url, headers, body, responseType, genericResponseType);
        }

        private void validateRequest() {
            if (method == null) {
                throw new HttpCallException("HTTP method must be specified");
            }

            if (url == null || url.isEmpty()) {
                throw new HttpCallException("URL must be specified");
            }

            if (method == HttpMethod.POST && body == null) {
                throw new HttpCallException("Body cannot be null");
            }

            if (responseType == null && genericResponseType == null) {
                throw new HttpCallException("Response type cannot be null");
            }
        }
    }
}
