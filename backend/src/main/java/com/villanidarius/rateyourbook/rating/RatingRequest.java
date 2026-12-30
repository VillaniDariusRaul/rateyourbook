package com.villanidarius.rateyourbook.rating;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

//body for rating a book: 0 to 5 in steps of 0.5, comment is optional
public record RatingRequest(
        @NotNull @DecimalMin("0") @DecimalMax("5") BigDecimal rating,
        @Size(max = 2000) String comment
) {
}
