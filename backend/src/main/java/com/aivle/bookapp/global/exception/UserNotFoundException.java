package com.aivle.bookapp.global.exception;


public class UserNotFoundException extends RuntimeException{

    public UserNotFoundException(String email){
        super("사용자를 찾을 수 없습니다. "+ email);
    }

    public UserNotFoundException(Long id){
        super("사용자를 찾을 수 없습니다. "+ id);
    }
}
