package com.villanidarius.rateyourbook.rating;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Integer> {
    List<Rating> findAllByBookId(Integer bookId);

    List<Rating> findAllByUserId(Integer userId);

    Optional<Rating> findByUserIdAndBookId(Integer userId, Integer bookId);
}
