package com.villanidarius.rateyourbook.booklist;

import com.villanidarius.rateyourbook.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/booklists")
@RequiredArgsConstructor
public class BookListController {

    private final BookListService service;

    //creates a list for the logged in user
    @PostMapping
    public ResponseEntity<BookListResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody BookListRequest request
    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(user, request));
    }

    //deletes one of the logged in user's lists, the books in it are not deleted
    @DeleteMapping("/{listId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable("listId") Integer listId
    ){
        service.delete(user, listId);
        return ResponseEntity.noContent().build();
    }

    //adds a book to one of the logged in user's lists, returns the updated list
    @PutMapping("/{listId}/books/{bookId}")
    public ResponseEntity<BookListResponse> addBook(
            @AuthenticationPrincipal User user,
            @PathVariable("listId") Integer listId,
            @PathVariable("bookId") Integer bookId
    ){
        return ResponseEntity.ok(service.addBook(user, listId, bookId));
    }

    //removes a book from one of the logged in user's lists, returns the updated list
    @DeleteMapping("/{listId}/books/{bookId}")
    public ResponseEntity<BookListResponse> removeBook(
            @AuthenticationPrincipal User user,
            @PathVariable("listId") Integer listId,
            @PathVariable("bookId") Integer bookId
    ){
        return ResponseEntity.ok(service.removeBook(user, listId, bookId));
    }
}
