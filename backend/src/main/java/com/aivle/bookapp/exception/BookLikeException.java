package com.aivle.bookapp.exception;

import lombok.Getter;

@Getter
public class BookLikeException extends RuntimeException{

    private final BookLikeErrorCode errorCode;
    public BookLikeException(BookLikeErrorCode errorCode){
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
