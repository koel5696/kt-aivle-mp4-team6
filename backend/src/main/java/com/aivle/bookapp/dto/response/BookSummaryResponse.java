package com.aivle.bookapp.dto.response;

import com.aivle.bookapp.domain.Book;

import java.time.Instant;

public record BookSummaryResponse(Long id, String title, String author,
                                  String coverImageUrl, Instant createdAt) {

    public static BookSummaryResponse from(Book book) {
        return new BookSummaryResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCoverImageUrl(),
                book.getCreatedAt()
        );
    }
}
