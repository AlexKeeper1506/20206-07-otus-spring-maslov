package ru.diasoft.library.service;

import jakarta.annotation.PostConstruct;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.diasoft.library.config.LibraryConfiguration;
import ru.diasoft.library.dto.request.HttpRequest;
import ru.diasoft.library.dto.request.UserCredentials;
import ru.diasoft.library.dto.response.TokenResponse;
import ru.diasoft.library.exception.ServiceUnavailableException;

@Component
public class TokenManager {

    private static final Logger logger = LoggerFactory.getLogger(TokenManager.class);

    private final LibraryConfiguration libraryConfiguration;
    private final HttpClientHelper httpClientHelper;
    private volatile String currentToken;

    public TokenManager(LibraryConfiguration libraryConfiguration, HttpClientHelper httpClientHelper) {
        this.libraryConfiguration = libraryConfiguration;
        this.httpClientHelper = httpClientHelper;
    }

    @PostConstruct
    public void initializeToken() {
        UserCredentials userCredentials = new UserCredentials(
                libraryConfiguration.getUser(),
                libraryConfiguration.getPassword()
        );

        TokenResponse tokenResponse = getToken(userCredentials);
        String token = tokenResponse.getToken();
        if (token != null) {
            logger.info("Initial JWT token is successfully obtained");
            this.currentToken = token;
        }
    }

    private TokenResponse getToken(UserCredentials userCredentials) {
        try {
            HttpRequest httpRequest = HttpRequest.builder()
                    .post()
                    .body(userCredentials)
                    .url(getApiUrl())
                    .responseType(TokenResponse.class)
                    .build();

            return httpClientHelper.call(httpRequest);
        } catch (ServiceUnavailableException serviceUnavailableException) {
            logger.warn("External library service is unavailable. Cannot get a token");
            return new TokenResponse();
        }
    }

    public String getCurrentToken() {
        return currentToken;
    }

    private String getApiUrl() {
        return libraryConfiguration.getUrl() + "/api/auth/login";
    }
}
