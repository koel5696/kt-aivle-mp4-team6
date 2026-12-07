package com.aivle.bookapp.exception;

import com.aivle.bookapp.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BookErrorCode implements ErrorCode {
    BOOK_NOT_FOUND("BOOK_NOT_FOUND", HttpStatus.NOT_FOUND, "요청하신 책을 찾을 수 없어요."),
    BOOK_DELETE_CONFLICT("BOOK_DELETE_FAILED", HttpStatus.CONFLICT, "도서 삭제 실패. 다시 시도 해 주세요."),
    BOOK_DELETE_FORBIDDEN("BOOK_DELETE_FORBIDDEN", HttpStatus.FORBIDDEN,"도서 삭제 권한이 없습니다."),
    BOOK_DELETE_GONE("BOOK_DELETE_GONE", HttpStatus.GONE,"도서가 이미 삭제되었습니다.");

    private final String code;
    private final HttpStatus status;
    private final String message;
}
