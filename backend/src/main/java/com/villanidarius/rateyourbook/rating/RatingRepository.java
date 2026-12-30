package com.villanidarius.rateyourbook.rating;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
    List<Rating> findAllByBookId(Integer bookId);

    List<Rating> findAllByUserId(Integer userId);

    //newest first, loads the books in the same query
    @EntityGraph(attributePaths = "book")
    List<Rating> findAllByUserIdOrderByIdDesc(Integer userId);

    Optional<Rating> findByUserIdAndBookId(Integer userId, Integer bookId);

    //null if the book has no ratings
    @Query("select avg(r.rating) from Rating r where r.book.id = :bookId")
    Double averageForBook(@Param("bookId") Integer bookId);
}
