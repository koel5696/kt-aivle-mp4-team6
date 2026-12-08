package com.aivle.bookapp.dto.response;

import com.aivle.bookapp.domain.Book;

import java.time.Instant;
import java.util.Map;

public record BookSummaryResponse(Long id, String title, String author,
                                  String coverImageUrl, long likeCount, Instant createdAt) {

    // likeCounts: 책 id → 좋아요 수 (BookLikeService.countLikesByBook). 없으면 0
    public static BookSummaryResponse from(Book book, Map<Long, Long> likeCounts) {
        return new BookSummaryResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCoverImageUrl(),
                likeCounts.getOrDefault(book.getId(), 0L),
                book.getCreatedAt()
        );
    }
}
