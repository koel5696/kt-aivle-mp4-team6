package com.aivle.bookapp.service;

import com.aivle.bookapp.global.exception.BookNotFoundException;
import com.aivle.bookapp.global.exception.CommonErrorCode;
import com.aivle.bookapp.repository.BookLikeRepository;
import com.aivle.bookapp.repository.BookRepository;
import lombok.RequiredArgsConstructor;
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
@Transactional
public class BookService{
    private final BookRepository bookRepository;
    private final BookLikeRepository bookLikeRepository;

    //B-01 도서 목록 조회
    @Transactional(readOnly=true)
    public List<Book> findAll(){
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Book> getPage(int page, int size, String sortBy){
        Sort sort = Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return bookRepository.findAll(pageable);
    }

    //B-02 도서 상세 조회
    @Transactional(readOnly=true)
    public Book findById(Long id){
        return bookRepository.findById(id).orElseThrow(()->new BookNotFoundException(CommonErrorCode.BOOK_NOT_FOUND));
    }

    // B-03 도서 등록
    public Book create(Book book){
        return bookRepository.save(book);
    }

    // B-04 도서 수정
    public Book update(Long id, Book book){
        Book existing = findById(id);

        if(book.getTitle()!=null) existing.setTitle(book.getTitle());
        if(book.getAuthor()!=null) existing.setAuthor(book.getAuthor());
        if(book.getContent()!=null) existing.setContent(book.getContent());
        if(book.getCoverImageUrl()!=null &&
                !book.getCoverImageUrl().equals(existing.getCoverImageUrl())) {
            existing.setImageUrl(book.getCoverImageUrl());
        }

        return bookRepository.save(existing);
    }

    // B-05 도서 삭제
    public void deleteById(Long id){
        Book book = bookRepository.findById(id).orElseThrow(()->new BookNotFoundException(CommonErrorCode.BOOK_NOT_FOUND));

        bookLikeRepository.deleteByBook(book);
        bookRepository.deleteById(id);
    }

    // 도서 검색
    @Transactional(readOnly=true)
    public List<Book> search(String keyword){
        return bookRepository.findByNameContaining(keyword);
    }




}