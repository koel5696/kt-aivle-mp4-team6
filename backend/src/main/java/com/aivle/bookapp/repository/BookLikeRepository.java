package com.aivle.bookapp.repository;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.domain.BookLike;
import com.aivle.bookapp.domain.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookLikeRepository extends JpaRepository<BookLike, Long> {
    Optional<BookLike> findByUserAndBook(User user, Book book);
    boolean existsByUserAndBook(User user, Book book);
    long countByBook(Book book);
    void deleteByBook(Book book);

    @EntityGraph(attributePaths = "book")
    List<BookLike> findByUser(User user, Sort sort);

}