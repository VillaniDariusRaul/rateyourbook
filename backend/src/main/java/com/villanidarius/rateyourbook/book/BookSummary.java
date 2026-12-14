package com.villanidarius.rateyourbook.book;

//DTO for the paginated book list: only what a list/grid of books needs
public record BookSummary(
        Integer id,
        String title,
        String author,
        String imgLink
) {
    public static BookSummary from(Book book) {
        return new BookSummary(book.getId(), book.getTitle(), book.getAuthor(), book.getImgLink());
    }
}
