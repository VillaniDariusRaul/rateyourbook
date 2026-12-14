package com.villanidarius.rateyourbook.book;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private static final int MAX_PAGE_SIZE = 100;

    private final BookRepository bookRepository;

    public Page<BookSummary> getBookPage(int page, int size) {
        PageRequest request = PageRequest.of(
                Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by("id")
        );
        return bookRepository.findAll(request).map(BookSummary::from);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll(Sort.by("id"));
    }
}
