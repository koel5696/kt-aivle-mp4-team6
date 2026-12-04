package com.aivle.bookapp.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 특정 도메인에 속하지 않는 공통 오류.
 * 문구는 프론트(src/api/books.js)가 상태 코드별로 보여주던 문구와 맞췄다.
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INVALID_INPUT("INVALID_INPUT", HttpStatus.BAD_REQUEST, "입력값을 다시 확인해 주세요."),
    INVALID_JSON("INVALID_JSON", HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않아요."),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND, "요청한 대상을 찾을 수 없어요."),
    METHOD_NOT_ALLOWED("METHOD_NOT_ALLOWED", HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식이에요."),
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, "서버에 문제가 생겼어요. 잠시 후 다시 시도해 주세요."),
    BOOK_NOT_FOUND("BOOK_NOT_FOUND", HttpStatus.NOT_FOUND, "요청하신 책을 찾을 수 없어요.");

    private final String code;
    private final HttpStatus status;
    private final String message;
}
