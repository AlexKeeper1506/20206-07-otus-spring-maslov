package ru.diasoft.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.dto.request.AuthorRequest;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.repository.AuthorRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorServiceImpl(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Transactional
    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = new Author(request.getFirstName(), request.getLastName());
        Author savedAuthor = authorRepository.save(author);
        return AuthorResponse.fromEntity(savedAuthor);
    }

    @Transactional(readOnly = true)
    public AuthorResponse getAuthorById(Long id) {
        return authorRepository.findById(id)
                .map(AuthorResponse::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("Author", id));
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAllByOrderByLastNameAscFirstNameAsc().stream()
                .map(AuthorResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AuthorResponse> getAuthorsByLastName(String lastName) {
        return authorRepository.findByLastNameContainingIgnoreCase(lastName).stream()
                .map(AuthorResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public AuthorResponse updateAuthor(Long id, AuthorRequest request) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Author", id));

        String firstName = request.getFirstName();
        if (firstName != null) {
            author.setFirstName(firstName);
        }

        String lastName = request.getLastName();
        if (lastName != null) {
            author.setLastName(lastName);
        }

        Author savedAuthor = authorRepository.save(author);
        return AuthorResponse.fromEntity(savedAuthor);
    }

    @Transactional
    public void deleteAuthor(Long id) {
        authorRepository.deleteById(id);
    }
}
