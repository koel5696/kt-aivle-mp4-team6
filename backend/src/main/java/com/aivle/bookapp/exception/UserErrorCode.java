package com.aivle.bookapp.exception;

import com.aivle.bookapp.global.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {
    UNAUTHORIZED("UNAUTHORIZED", HttpStatus.UNAUTHORIZED, "로그인이 필요해요."),
    LOGIN_FAILED("LOGIN_FAILED", HttpStatus.UNAUTHORIZED, "로그인 실패, 이메일 또는 비밀번호가 올바르지 않아요."),
    DUPLICATE_EMAIL("DUPLICATE_EMAIL", HttpStatus.CONFLICT,"이미 사용 중인 이메일이에요."),
    PASSWORD_MISMATCH("INVALID_INPUT", HttpStatus.BAD_REQUEST, "패스워드 불일치, 입력을 다시 확인해 주세요." );

    private final String code;
    private final HttpStatus status;
    private final String message;
}
