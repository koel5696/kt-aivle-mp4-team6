package com.aivle.bookapp.controller;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.dto.response.BookSummaryResponse;
import com.aivle.bookapp.dto.response.UserResponse;
import com.aivle.bookapp.service.UserService;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

    private static final int DEFAULT_PAGE_SIZE = 8;

    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserResponse> getMyInfo(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(UserResponse.from(userService.getMyInfo(userId)));
    }

    @GetMapping("/books")
    public ResponseEntity<List<BookSummaryResponse>> getMyBooks(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) @Min(1) Integer page,
            @RequestParam(required = false) @Min(1) Integer limit
    ) {
        return bookList(userService.getMyBooks(userId), page, limit);
    }

    @GetMapping("/liked-books")
    public ResponseEntity<List<BookSummaryResponse>> getMyLikedBooks(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) @Min(1) Integer page,
            @RequestParam(required = false) @Min(1) Integer limit
    ) {
        return bookList(userService.getMyLikedBooks(userId), page, limit);
    }

    private ResponseEntity<List<BookSummaryResponse>> bookList(
            List<Book> books, Integer page, Integer limit
    ) {
        List<Book> pageBooks = books;
        if (page != null || limit != null) {
            int pageNumber = page == null ? 1 : page;
            int pageSize = limit == null ? DEFAULT_PAGE_SIZE : limit;
            long offset = (pageNumber - 1L) * pageSize;
            int from = (int) Math.min(offset, books.size());
            int to = (int) Math.min(offset + pageSize, books.size());
            pageBooks = books.subList(from, to);
        }

        List<BookSummaryResponse> response = pageBooks.stream()
                .map(BookSummaryResponse::from)
                .toList();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(response);
    }
}
