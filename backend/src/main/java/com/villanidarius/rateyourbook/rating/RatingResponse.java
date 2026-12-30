package com.villanidarius.rateyourbook.rating;

import com.villanidarius.rateyourbook.book.BookSummary;

import java.math.BigDecimal;

//DTO for a user's rating together with the rated book
public record RatingResponse(
        Integer id,
        BigDecimal rating,
        String comment,
        BookSummary book
) {
    public static RatingResponse from(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getRating(),
                rating.getComment(),
                BookSummary.from(rating.getBook())
        );
    }
}
