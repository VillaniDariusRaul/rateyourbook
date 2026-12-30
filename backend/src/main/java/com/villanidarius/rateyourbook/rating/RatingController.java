package com.villanidarius.rateyourbook.rating;

import com.villanidarius.rateyourbook.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/books/{bookId}/rating")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService service;

    //adds the logged in user's rating, or replaces it if they already rated the book
    @PutMapping
    public ResponseEntity<RatingResponse> rate(
            @AuthenticationPrincipal User user,
            @PathVariable("bookId") Integer bookId,
            @Valid @RequestBody RatingRequest request
    ){
        return ResponseEntity.ok(service.rate(user, bookId, request));
    }
}
