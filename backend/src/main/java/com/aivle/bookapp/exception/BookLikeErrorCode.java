package com.aivle.bookapp.exception;

import com.aivle.bookapp.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BookLikeErrorCode implements ErrorCode {
    LIKE_NOT_FOUND("LIKE_NOT_FOUND", HttpStatus.NOT_FOUND, "좋아요를 찾을 수 없어요."),//To check
    ALREADY_LIKED("ALREADY_LIKED", HttpStatus.CONFLICT, "이미 좋아요를 눌렀습니다.");
    private final String code;
    private final HttpStatus status;
    private final String message;
}
