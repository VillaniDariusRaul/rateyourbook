package com.villanidarius.rateyourbook.rating;

//DTO for a recalculation: how many books had an outdated average
public record AverageRatingResponse(int updatedBooks) {
}
