package ru.diasoft.library.enums;

import ru.diasoft.library.util.Permissions;

import java.util.Set;

public enum Role {
    ADMIN(Set.of(
            Permissions.ADMIN_ACCESS,
            Permissions.AUTHOR_READ,
            Permissions.AUTHOR_WRITE,
            Permissions.AUTHOR_DELETE,
            Permissions.BOOK_READ,
            Permissions.BOOK_WRITE,
            Permissions.BOOK_DELETE,
            Permissions.COMMENT_READ,
            Permissions.COMMENT_WRITE,
            Permissions.COMMENT_DELETE,
            Permissions.GENRE_READ,
            Permissions.GENRE_WRITE,
            Permissions.GENRE_DELETE
    )),
    LIBRARIAN(Set.of(
            Permissions.AUTHOR_READ,
            Permissions.AUTHOR_WRITE,
            Permissions.BOOK_READ,
            Permissions.BOOK_WRITE,
            Permissions.BOOK_DELETE,
            Permissions.COMMENT_READ,
            Permissions.COMMENT_WRITE,
            Permissions.COMMENT_DELETE,
            Permissions.GENRE_READ,
            Permissions.GENRE_WRITE
    )),
    EDITOR(Set.of(
            Permissions.AUTHOR_READ,
            Permissions.BOOK_READ,
            Permissions.COMMENT_READ,
            Permissions.COMMENT_WRITE,
            Permissions.COMMENT_DELETE,
            Permissions.GENRE_READ
    )),
    VIEWER(Set.of(
            Permissions.AUTHOR_READ,
            Permissions.BOOK_READ,
            Permissions.COMMENT_READ,
            Permissions.GENRE_READ
    ));

    private final Set<String> permissions;

    Role(Set<String> permissions) {
        this.permissions = permissions;
    }

    public Set<String> getPermissions() {
        return permissions;
    }
}