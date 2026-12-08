package com.aivle.bookapp.dto.response;

import com.aivle.bookapp.domain.Role;
import com.aivle.bookapp.domain.User;

import java.time.Instant;

/**
 * 회원 응답 (회원가입 · 로그인 · 내 정보 공통).
 * password(BCrypt 해시)는 절대 내려주지 않는다. role은 프론트가 관리자 메뉴 표시 여부를 판단할 때 쓴다.
 */
public record UserResponse(Long id, String email, String name, Role role, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
