package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.User;
import com.aivle.bookapp.dto.request.BookCreateRequest;
import com.aivle.bookapp.dto.request.BookUpdateRequest;
import com.aivle.bookapp.exception.BookErrorCode;
import com.aivle.bookapp.exception.BookException;
import com.aivle.bookapp.exception.UserErrorCode;
import com.aivle.bookapp.exception.UserException;
import com.aivle.bookapp.repository.BookLikeRepository;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aivle.bookapp.domain.Book;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService{
    private final BookRepository bookRepository;
    private final BookLikeRepository bookLikeRepository;
    private final UserRepository userRepository;

    //B-01 도서 목록 조회
    public List<Book> findAll(){
        return bookRepository.findAll(Sort.by("id").descending());  // 최신 등록순
    }

    public Page<Book> getPage(int page, int limit, String sortBy){
        Sort sort = Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, limit, sort);
        return bookRepository.findAll(pageable);
    }

    //B-02 도서 상세 조회
    public Book findById(Long id){
        return bookRepository.findById(id).orElseThrow(()->new BookException(BookErrorCode.BOOK_NOT_FOUND));
    }

    // B-03 도서 등록
    @Transactional
    public Book create(Long id, BookCreateRequest request){
        User curUser = userRepository.getReferenceById(id);
        Book newBook = new Book(request.title(), request.author(), request.content(), request.coverImageUrl(), curUser);
        return bookRepository.save(newBook);
    }

    // B-04 도서 수정
    @Transactional
    public Book update(Long id, Long loginUserId, BookUpdateRequest request){
        Book existing = findById(id);
        checkEditable(existing, loginUserId);
        existing.update(request.title(), request.author(), request.content(), request.coverImageUrl());
        bookRepository.flush();
        return bookRepository.save(existing);
    }

    // B-05 도서 삭제
    @Transactional
    public void deleteById(Long id, Long loginUserId){
        Book book = findById(id);
        checkEditable(book, loginUserId);
        try{
            bookLikeRepository.deleteByBook(book);
            bookRepository.delete(book);
            bookRepository.flush();
        }catch(DataIntegrityViolationException e){
            throw new BookException(BookErrorCode.BOOK_DELETE_CONFLICT);
        }catch(EmptyResultDataAccessException e){
            throw new BookException(BookErrorCode.BOOK_DELETE_GONE);
        }

    }

    // 도서 검색
    public List<Book> search(String keyword){
        return bookRepository.findByTitleContaining(keyword);
    }


    // 상세 화면의 수정·삭제 버튼 표시용 — 로그인 안 했거나 권한이 없으면 false
    public boolean isEditable(Book book, Long loginUserId) {
        if (loginUserId == null) {
            return false;
        }
        return userRepository.findById(loginUserId)
                .map(book::isEditableBy)
                .orElse(false);
    }

    private void checkEditable(Book book, Long loginUserId) {
        User loginUser = userRepository.findById(loginUserId)
                .orElseThrow(() -> new UserException(UserErrorCode.UNAUTHORIZED));
        if (!book.isEditableBy(loginUser)) {
            throw new BookException(BookErrorCode.BOOK_FORBIDDEN);
        }
    }


}