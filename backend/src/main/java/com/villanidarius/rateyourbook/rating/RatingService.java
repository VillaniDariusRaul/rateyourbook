package com.villanidarius.rateyourbook.rating;

import com.villanidarius.rateyourbook.book.Book;
import com.villanidarius.rateyourbook.book.BookRepository;
import com.villanidarius.rateyourbook.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class RatingService {

    private static final BigDecimal STEP = new BigDecimal("0.5");

    private final RatingRepository ratingRepository;
    private final BookRepository bookRepository;

    //a user has one rating per book, so rating it again replaces the old one
    @Transactional
    public RatingResponse rate(User user, Integer bookId, RatingRequest request) {
        if (request.rating().remainder(STEP).signum() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be in steps of 0.5");
        }
        //the lock makes ratings of the same book wait for each other, which keeps the average correct
        Book book = bookRepository.findLockedById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book doesn't exist"));

        Rating rating = ratingRepository.findByUserIdAndBookId(user.getId(), bookId)
                .orElseGet(() -> Rating.builder().user(user).book(book).build());
        rating.setRating(request.rating().setScale(1, RoundingMode.UNNECESSARY));
        rating.setComment(request.comment());
        ratingRepository.saveAndFlush(rating);

        book.setAvgRating(BigDecimal.valueOf(ratingRepository.averageForBook(bookId))
                .setScale(2, RoundingMode.HALF_UP));
        return RatingResponse.from(rating);
    }

    //recalculates every book's average, returns how many books changed
    @Transactional
    public int recalculateAverages() {
        return bookRepository.updateAverageRatings();
    }
}
