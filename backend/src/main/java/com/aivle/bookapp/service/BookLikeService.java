package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.domain.BookLike;
import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.exception.BookErrorCode;
import com.aivle.bookapp.exception.BookException;
import com.aivle.bookapp.exception.BookLikeErrorCode;
import com.aivle.bookapp.exception.BookLikeException;
import com.aivle.bookapp.repository.BookLikeRepository;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
        User user = userRepository.findById(userId).orElseThrow(()->new UserException(UserErrorCode.USER_NOT_FOUND));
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
        User user = userRepository.findById(userId).orElseThrow(()->new UserException(UserErrorCode.USER_NOT_FOUND));
        BookLike bookLike = bookLikeRepository.findByUserAndBook(user, book).orElseThrow(
                ()->new BookLikeException(BookLikeErrorCode.LIKE_NOT_FOUND));
        bookLikeRepository.delete(bookLike);
    }

    public long countLikes(Long bookId){
        return bookLikeRepository.countByBook(
                bookRepository.findById(bookId).orElseThrow(()->new BookException(BookErrorCode.BOOK_NOT_FOUND)));
    }
}
