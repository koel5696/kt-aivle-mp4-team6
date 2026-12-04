package com.aivle.bookapp.global.exception;

import lombok.Getter;

@Getter
public class BookNotFoundException extends RuntimeException{
    private final CommonErrorCode errorCode;

    public BookNotFoundException(CommonErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
