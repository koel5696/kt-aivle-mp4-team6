package com.aivle.bookapp.dto.response;

import com.aivle.bookapp.domain.Book;

import java.time.Instant;

/**
 * 도서 상세 응답. likeCount(좋아요 수)와 liked(로그인한 사용자가 눌렀는지)를 함께 내려준다.
 */
public record BookResponse(Long id, String title, String author, String content,
                           String coverImageUrl, long likeCount, boolean liked,
                           Instant createdAt, Instant updatedAt) {

    // 좋아요 정보 없이 만들 때 (등록 · 수정 응답) — 0개, 안 누름
    public static BookResponse from(Book book) {
        return from(book, 0, false);
    }

    // 상세 조회 — 좋아요 수와 눌렀는지 여부를 함께
    public static BookResponse from(Book book, long likeCount, boolean liked) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContent(),
                book.getCoverImageUrl(),
                likeCount,
                liked,
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
