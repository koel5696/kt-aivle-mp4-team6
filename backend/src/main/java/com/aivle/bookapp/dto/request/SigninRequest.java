package com.aivle.bookapp.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * 로그인 요청. 형식 검사는 비어 있는지만 본다 (틀린 값은 로그인 실패 401로 처리).
 */
public record SigninRequest(
        @NotBlank(message = "이메일을 입력해 주세요.")
        String email,

        @NotBlank(message = "비밀번호를 입력해 주세요.")
        String password) {}
