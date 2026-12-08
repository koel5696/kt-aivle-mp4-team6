package com.aivle.bookapp.global.session;

/**
 * 세션에 저장하는 값의 이름표(키) 모음.
 * 로그인(AuthController)에서 넣고, 각 컨트롤러가 @SessionAttribute로 꺼낼 때 같은 키를 쓴다.
 */
public final class SessionConst {

    // 로그인한 회원 id (Long)
    public static final String LOGIN_USER_ID = "LOGIN_USER_ID";

    private SessionConst() {
    }
}
