package com.aivle.bookapp.exception;

import lombok.Getter;

@Getter
public class BookException extends RuntimeException{
    private final BookErrorCode errorCode;

    public BookException(BookErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

}
