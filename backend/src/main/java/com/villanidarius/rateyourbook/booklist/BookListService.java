package com.villanidarius.rateyourbook.booklist;

import com.villanidarius.rateyourbook.book.Book;
import com.villanidarius.rateyourbook.book.BookRepository;
import com.villanidarius.rateyourbook.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookListService {

    private final BookListRepository bookListRepository;
    private final BookRepository bookRepository;

    @Transactional
    public BookListResponse create(User user, BookListRequest request) {
        Set<Integer> bookIds = request.bookIds() == null ? Set.of() : request.bookIds();
        Set<Book> books = new HashSet<>(bookRepository.findAllById(bookIds));
        if (books.size() != bookIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more books don't exist");
        }

        BookList list = BookList.builder()
                .name(request.name().trim())
                .description(request.description())
                .user(user)
                .books(books)
                .build();
        return BookListResponse.from(bookListRepository.save(list));
    }

    //deletes the list and its links to books, the books themselves stay
    @Transactional
    public void delete(User user, Integer listId) {
        bookListRepository.delete(findOwnList(user, listId));
    }

    //adding a book that is already in the list changes nothing
    @Transactional
    public BookListResponse addBook(User user, Integer listId, Integer bookId) {
        BookList list = findOwnList(user, listId);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book doesn't exist"));
        list.getBooks().add(book);
        return BookListResponse.from(list);
    }

    //removing a book that isn't in the list changes nothing
    @Transactional
    public BookListResponse removeBook(User user, Integer listId, Integer bookId) {
        BookList list = findOwnList(user, listId);
        list.getBooks().removeIf(book -> book.getId().equals(bookId));
        return BookListResponse.from(list);
    }

    //someone else's list is treated as missing
    private BookList findOwnList(User user, Integer listId) {
        return bookListRepository.findLockedByIdAndUserId(listId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "List doesn't exist"));
    }
}
