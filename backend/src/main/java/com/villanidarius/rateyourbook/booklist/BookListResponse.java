package com.villanidarius.rateyourbook.booklist;

import com.villanidarius.rateyourbook.book.Book;
import com.villanidarius.rateyourbook.book.BookSummary;

import java.util.Comparator;
import java.util.List;

//DTO for a user's list together with the books in it
public record BookListResponse(
        Integer id,
        String name,
        String description,
        List<BookSummary> books
) {
    public static BookListResponse from(BookList list) {
        return new BookListResponse(
                list.getId(),
                list.getName(),
                list.getDescription(),
                list.getBooks().stream()
                        .sorted(Comparator.comparing(Book::getId))
                        .map(BookSummary::from)
                        .toList()
        );
    }
}
