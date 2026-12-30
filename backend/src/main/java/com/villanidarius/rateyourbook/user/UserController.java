package com.villanidarius.rateyourbook.user;

import com.villanidarius.rateyourbook.booklist.BookListResponse;
import com.villanidarius.rateyourbook.rating.RatingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//all routes need a logged in user and return 404 if the username doesn't exist
@RestController
@RequestMapping("/api/v1/users/{username}")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    //username and photo link
    @GetMapping
    public ResponseEntity<UserProfile> getProfile(@PathVariable("username") String username){
        return ResponseEntity.of(service.getProfile(username));
    }

    //every list of the user with the books in it
    @GetMapping("/booklists")
    public ResponseEntity<List<BookListResponse>> getBookLists(@PathVariable("username") String username){
        return ResponseEntity.of(service.getBookLists(username));
    }

    //every rating of the user with the rated book, newest first
    @GetMapping("/userRatings")
    public ResponseEntity<List<RatingResponse>> getRatings(@PathVariable("username") String username){
        return ResponseEntity.of(service.getRatings(username));
    }

    //only the photo link
    @GetMapping("/photo")
    public ResponseEntity<UserPhoto> getPhoto(@PathVariable("username") String username){
        return ResponseEntity.of(service.getPhoto(username));
    }
}
