package com.aivle.bookapp.dto.response;

import com.aivle.bookapp.domain.Book;

import java.time.Instant;

/**
 * 도서 상세 응답. likeCount(좋아요 수)와 liked(로그인한 사용자가 눌렀는지),
 * editable(로그인한 사용자가 수정·삭제할 수 있는지)을 함께 내려준다.
 */
public record BookResponse(Long id, String title, String author, String content,
                           String coverImageUrl, long likeCount, boolean liked, boolean editable,
                           Instant createdAt, Instant updatedAt) {

    // 등록 · 수정 응답 — 좋아요 0개, 안 누름. 방금 등록·수정한 사람이므로 수정 가능
    public static BookResponse from(Book book) {
        return from(book, 0, false, true);
    }

    // 상세 조회 — 좋아요 수, 눌렀는지, 수정·삭제 가능 여부를 함께
    public static BookResponse from(Book book, long likeCount, boolean liked, boolean editable) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContent(),
                book.getCoverImageUrl(),
                likeCount,
                liked,
                editable,
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
