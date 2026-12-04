package com.aivle.bookapp.global.exception;

import lombok.Getter;

@Getter
public class BookNotFoundException extends RuntimeException{

    public BookNotFoundException(CommonErrorCode errorCode) {
        super(errorCode.getMessage());
    }
}
