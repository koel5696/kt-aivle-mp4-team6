package com.aivle.bookapp.controller;

import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.global.session.SessionConst;
import com.aivle.bookapp.service.BookLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;


@RestController
@RequiredArgsConstructor
@RequestMapping("/books/{id}/likes")
public class BookLikeController {

    private final BookLikeService bookLikeService;

    //좋아요 — 201, 이미 눌렀으면 409, 도서 없으면 404
    @PostMapping
    public ResponseEntity<Void> like(
            @PathVariable Long id,
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId
    ) {
        bookLikeService.like(requireLogin(loginUserId), id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    //좋아요 취소 — 204, 누른 적 없으면 404
    @DeleteMapping
    public ResponseEntity<Void> cancelLike(
            @PathVariable Long id,
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId
    ) {
        bookLikeService.cancelLike(requireLogin(loginUserId), id);
        return ResponseEntity.noContent().build();
    }

    // 로그인하지 않았으면 401
    private Long requireLogin(Long loginUserId) {
        if (loginUserId == null) {
            throw new UserException(UserErrorCode.UNAUTHORIZED);
        }
        return loginUserId;
    }
}
