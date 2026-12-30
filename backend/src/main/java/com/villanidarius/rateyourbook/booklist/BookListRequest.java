package com.villanidarius.rateyourbook.booklist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

//body for creating a list, description and bookIds are optional
public record BookListRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 1000) String description,
        Set<@NotNull Integer> bookIds
) {
}
