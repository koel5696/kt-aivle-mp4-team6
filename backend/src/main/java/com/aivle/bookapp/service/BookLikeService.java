package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.domain.BookLike;
import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.exception.*;
import com.aivle.bookapp.repository.BookLikeRepository;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookLikeService {
    private final BookLikeRepository bookLikeRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    // L-01 좋아요
    @Transactional
    public void like(Long userId, Long bookId){
        Book book = bookRepository.findById(bookId).orElseThrow(()->new BookException(BookErrorCode.BOOK_NOT_FOUND));
        User user = userRepository.findById(userId).orElseThrow(()->new UserException(UserErrorCode.UNAUTHORIZED));
        if(bookLikeRepository.existsByUserAndBook(user,book)){
            throw new BookLikeException(BookLikeErrorCode.ALREADY_LIKED);
        }
        BookLike like = new BookLike(user, book);
        bookLikeRepository.save(like);
    }

    // L-02 좋아요 취소
    @Transactional
    public void cancelLike(Long userId, Long bookId){
        Book book = bookRepository.findById(bookId).orElseThrow(()->new BookException(BookErrorCode.BOOK_NOT_FOUND));
        User user = userRepository.findById(userId).orElseThrow(()->new UserException(UserErrorCode.UNAUTHORIZED));
        BookLike bookLike = bookLikeRepository.findByUserAndBook(user, book).orElseThrow(
                ()->new BookLikeException(BookLikeErrorCode.LIKE_NOT_FOUND));
        bookLikeRepository.delete(bookLike);
    }

    public long countLikes(Long bookId){
        return bookLikeRepository.countByBook(
                bookRepository.findById(bookId).orElseThrow(()->new BookException(BookErrorCode.BOOK_NOT_FOUND)));
    }

    // 책 id → 좋아요 수 (좋아요가 없는 책은 Map에 없음)
    public Map<Long, Long> countLikesByBook(){
        return bookLikeRepository.countGroupByBook().stream()
                .collect(Collectors.toMap(BookLikeRepository.BookLikeCount::getBookId,
                        BookLikeRepository.BookLikeCount::getLikeCount));
    }

    // 로그인한 사용자가 이 책에 좋아요를 눌렀는지 (로그인 안 했으면 false)
    public boolean isLiked(Long userId, Long bookId){
        if (userId == null) {
            return false;
        }
        Book book = bookRepository.findById(bookId).orElseThrow(()->new BookException(BookErrorCode.BOOK_NOT_FOUND));
        return userRepository.findById(userId)
                .map(user -> bookLikeRepository.existsByUserAndBook(user, book))
                .orElse(false);
    }
}
