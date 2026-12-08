package com.aivle.bookapp.repository;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.domain.BookLike;
import com.aivle.bookapp.domain.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookLikeRepository extends JpaRepository<BookLike, Long> {
    Optional<BookLike> findByUserAndBook(User user, Book book);
    boolean existsByUserAndBook(User user, Book book);
    long countByBook(Book book);
    void deleteByBook(Book book);

    @EntityGraph(attributePaths = "book")
    List<BookLike> findByUser(User user, Sort sort);

    // 책별 좋아요 수를 쿼리 한 번으로 (목록에서 책마다 count 쿼리가 나가지 않게)
    @Query("select bl.book.id as bookId, count(bl) as likeCount from BookLike bl group by bl.book.id")
    List<BookLikeCount> countGroupByBook();

    interface BookLikeCount {
        Long getBookId();
        Long getLikeCount();
    }
}