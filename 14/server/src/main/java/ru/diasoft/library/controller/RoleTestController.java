package ru.diasoft.library.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/role-test")
public class RoleTestController {

    @GetMapping("/admin-only")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> adminOnly(Authentication authentication) {
        return createResponse(authentication, "Admin access granted");
    }

    @GetMapping("/librarian-and-above")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public Map<String, Object> librarianAndAbove(Authentication authentication) {
        return createResponse(authentication, "Librarian access granted");
    }

    @GetMapping("/book-write")
    @PreAuthorize("hasAuthority('BOOK_WRITE')")
    public Map<String, Object> bookWriteAccess(Authentication authentication) {
        return createResponse(authentication, "Book write access granted");
    }

    @GetMapping("/comment-moderator")
    @PreAuthorize("hasAnyAuthority('COMMENT_WRITE', 'COMMENT_DELETE')")
    public Map<String, Object> commentModerator(Authentication authentication) {
        return createResponse(authentication, "Comment moderation access granted");
    }

    @GetMapping("/my-permissions")
    public Map<String, Object> myPermissions(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("username", authentication.getName());
        response.put("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .collect(Collectors.toList()));
        response.put("permissions", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> !authority.startsWith("ROLE_"))
                .collect(Collectors.toList()));

        return response;
    }

    private Map<String, Object> createResponse(Authentication authentication, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("username", authentication.getName());
        response.put("authorities", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        return response;
    }
}