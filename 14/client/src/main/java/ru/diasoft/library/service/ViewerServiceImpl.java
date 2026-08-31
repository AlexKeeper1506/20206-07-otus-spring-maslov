package ru.diasoft.library.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import ru.diasoft.library.config.LibraryConfiguration;
import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.dto.general.BookDto;
import ru.diasoft.library.dto.request.HttpRequest;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.dto.response.BookResponse;
import ru.diasoft.library.exception.ExternalLibraryServiceException;
import ru.diasoft.library.exception.ServiceUnavailableException;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ViewerServiceImpl implements ViewerService {

    private static final Logger logger = LoggerFactory.getLogger(ViewerServiceImpl.class);

    private final LibraryConfiguration libraryConfiguration;
    private final HttpClientHelper httpClientHelper;
    private final TokenManager tokenManager;

    public ViewerServiceImpl(
            LibraryConfiguration libraryConfiguration,
            HttpClientHelper httpClientHelper,
            TokenManager tokenManager
    ) {
        this.libraryConfiguration = libraryConfiguration;
        this.httpClientHelper = httpClientHelper;
        this.tokenManager = tokenManager;
    }

    @Override
    public List<AuthorResponse> getAllAuthors() {
        HttpRequest httpRequest = HttpRequest.builder()
                .get()
                .url(booksUrl())
                .auth(tokenManager.getCurrentToken())
                .responseType(new ParameterizedTypeReference<List<BookResponse>>() {})
                .build();

        List<BookResponse> books = callLibraryService(httpRequest);
        return books.stream()
                .flatMap(book -> book.getAuthors().stream()
                        .map(author -> new AbstractMap.SimpleEntry<>(author, book)))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ))
                .entrySet().stream()
                .map(entry -> mapToAuthorResponse(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public AuthorDto createAuthor(AuthorDto authorDto) {
        HttpRequest httpRequest = HttpRequest.builder()
                .post()
                .body(authorDto)
                .url(authorsUrl())
                .auth(tokenManager.getCurrentToken())
                .responseType(AuthorDto.class)
                .build();

        AuthorDto author = callLibraryService(httpRequest);
        logger.info("Author has been successfully created");

        return author;
    }

    private <R> R callLibraryService(HttpRequest httpRequest) {
        try {
            return httpClientHelper.call(httpRequest);
        } catch (ServiceUnavailableException serviceUnavailableException) {
            String errorMessage = "External library service is unavailable";
            logger.error(errorMessage);
            throw new ExternalLibraryServiceException(errorMessage, serviceUnavailableException);
        }
    }

    private String booksUrl() {
        return libraryConfiguration.getUrl() + "/api/books";
    }

    private String authorsUrl() {
        return libraryConfiguration.getUrl() + "/api/authors";
    }

    private AuthorResponse mapToAuthorResponse(AuthorDto authorDto, List<BookResponse> books) {
        AuthorResponse authorResponse = new AuthorResponse();
        authorResponse.setId(authorDto.getId());
        authorResponse.setFirstName(authorDto.getFirstName());
        authorResponse.setLastName(authorDto.getLastName());
        authorResponse.setBooks(books.stream()
                .map(this::mapToBookDto)
                .collect(Collectors.toSet())
        );
        return authorResponse;
    }

    private BookDto mapToBookDto(BookResponse bookResponse) {
        BookDto bookDto = new BookDto();
        bookDto.setId(bookResponse.getId());
        bookDto.setTitle(bookResponse.getTitle());
        bookDto.setIsbn(bookResponse.getIsbn());
        bookDto.setPublicationYear(bookResponse.getPublicationYear());
        return bookDto;
    }

}
