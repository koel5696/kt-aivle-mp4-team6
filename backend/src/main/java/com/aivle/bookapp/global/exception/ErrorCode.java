package com.aivle.bookapp.global.exception;

import org.springframework.http.HttpStatus;

// 오류 하나를 설명하는 세 가지 정보.

public interface ErrorCode {

    //프론트·로그에서 오류 종류를 구분하는 코드 (예: BOOK_NOT_FOUND)
    String getCode();

    // 응답에 실을 HTTP 상태 코드
    HttpStatus getStatus();

    //사용자에게 보여줄 문구 (응답의 detail)
    String getMessage();
}
