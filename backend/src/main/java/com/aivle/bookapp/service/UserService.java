package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.domain.BookLike;
import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.repository.BookLikeRepository;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aivle.bookapp.domain.User;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookLikeRepository bookLikeRepository;

    //U-01 로그인한 사용자 정보
    public User getMyInfo(Long userId) {
        return findById(userId);
    }

    //U-02 내가 등록한 도서 목록
    public List<Book> getMyBooks(Long userId) {
        User user = findById(userId);
//        return bookRepository.findByUser(user, Sort.by("created_at").descending());
        return bookRepository.findByUser(user);
    }

    // U-03 내가 좋아요한 도서목록
    public List<Book> getMyLikedBooks(Long userId) {
        User user = findById(userId);
//        return bookLikeRepository.findByLikesUser(user, Sort.by("created_at").descending());
        return bookLikeRepository.findByUser(user).stream().map(BookLike::getBook).toList();
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(()-> new UserException(UserErrorCode.UNAUTHORIZED));
    }


    // for user deletion
//    public User findByEmail(String email) {
//        return userRepository.findByEmail(email).orElseThrow(()->new UserException(UserErrorCode.UNAUTHORIZED));
//    }

//    @Transactional
//    public void delete(String email){
//        User user = findByEmail(email);
//        userRepository.delete(user);
//    }

}
