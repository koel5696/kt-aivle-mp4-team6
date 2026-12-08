package com.aivle.bookapp.controller;

import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.dto.response.BookSummaryResponse;
import com.aivle.bookapp.dto.response.UserResponse;
import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.global.session.SessionConst;
import com.aivle.bookapp.service.BookLikeService;
import com.aivle.bookapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/me")
public class UserController {

    private final UserService userService;
    private final BookLikeService bookLikeService;

    @GetMapping()
    public ResponseEntity<UserResponse> getMyInfo(
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId) {
        signInValidate(loginUserId);
        User profile = userService.getMyInfo(loginUserId);
        return ResponseEntity.ok(UserResponse.from(profile));
    }

    @GetMapping("/books")
    public ResponseEntity<List<BookSummaryResponse>> getMyBooks(
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId) {
        signInValidate(loginUserId);
        Map<Long, Long> likeCounts = bookLikeService.countLikesByBook();
        List<BookSummaryResponse> books =  userService.getMyBooks(loginUserId).stream()
                .map(book -> BookSummaryResponse.from(book, likeCounts))
                .toList();
        return ResponseEntity.ok(books);
    }


    @GetMapping("/liked-books")
    public ResponseEntity<List<BookSummaryResponse>> getMyLikedBooks(
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId
    ) {
        signInValidate(loginUserId);
        Map<Long, Long> likeCounts = bookLikeService.countLikesByBook();
        List<BookSummaryResponse> likeBooks =  userService.getMyLikedBooks(loginUserId).stream()
                .map(book -> BookSummaryResponse.from(book, likeCounts))
                .toList();
        return ResponseEntity.ok(likeBooks);
    }

    private void signInValidate(Long loginUserId) {
        if (loginUserId == null) {
            throw new UserException(UserErrorCode.UNAUTHORIZED);
        }
    }
}
