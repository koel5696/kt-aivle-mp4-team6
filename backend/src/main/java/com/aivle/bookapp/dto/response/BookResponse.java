package com.aivle.bookapp.dto.response;

import com.aivle.bookapp.domain.Book;

import java.time.Instant;

public record BookResponse(Long id, String title, String author, String content,
                           String coverImageUrl, Instant createdAt, Instant updatedAt) {

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContent(),
                book.getCoverImageUrl(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
