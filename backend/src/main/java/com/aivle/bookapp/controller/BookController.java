package com.aivle.bookapp.controller;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.dto.request.BookCreateRequest;
import com.aivle.bookapp.dto.request.BookUpdateRequest;
import com.aivle.bookapp.dto.response.BookResponse;
import com.aivle.bookapp.dto.response.BookSummaryResponse;
import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.global.session.SessionConst;
import com.aivle.bookapp.service.BookLikeService;
import com.aivle.bookapp.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BookLikeService bookLikeService;

    // 도서 목록 — page가 없으면 전체(프론트가 화면에서 검색·정렬·페이지 처리), 있으면 해당 페이지
    @GetMapping
    public ResponseEntity<List<BookSummaryResponse>> getBooks(
            @RequestParam(required = false) @Min(1) Integer page,
            @RequestParam(defaultValue = "8") @Min(1) int limit
    ) {
        List<Book> books = (page == null)
                ? bookService.findAll()
                : bookService.getPage(page - 1, limit, "id").getContent();

        Map<Long, Long> likeCounts = bookLikeService.countLikesByBook();
        List<BookSummaryResponse> response = books.stream()
                .map(book -> BookSummaryResponse.from(book, likeCounts))
                .toList();

        return ResponseEntity.ok(response);
    }

    // 도서 상세 — 좋아요 수, 눌렀는지, 수정·삭제 가능 여부를 함께 (로그인 안 했으면 liked·editable=false)
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(
            @PathVariable Long id,
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId
    ) {
        Book book = bookService.findById(id);
        long likeCount = bookLikeService.countLikes(id);
        boolean liked = bookLikeService.isLiked(loginUserId, id);
        boolean editable = bookService.isEditable(book, loginUserId);
        return ResponseEntity.ok(BookResponse.from(book, likeCount, liked, editable));
    }

    // 도서 등록 — 등록자는 로그인 세션에서 (요청 본문으로 받지 않음), 로그인 안 했으면 401
    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookCreateRequest request,
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId
    ) {
        if (loginUserId == null) {
            throw new UserException(UserErrorCode.UNAUTHORIZED);
        }
        Book savedBook = bookService.create(loginUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BookResponse.from(savedBook));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookUpdateRequest request,
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId
    ) {
        Book updatedBook = bookService.update(id, loginUserId, request);
        return ResponseEntity.ok(BookResponse.from(updatedBook));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id,
            @SessionAttribute(name = SessionConst.LOGIN_USER_ID, required = false) Long loginUserId) {
        bookService.deleteById(id, loginUserId);
        return ResponseEntity.noContent().build();
    }

    // 좋아요 API는 BookLikeController (/books/{id}/likes)
}
