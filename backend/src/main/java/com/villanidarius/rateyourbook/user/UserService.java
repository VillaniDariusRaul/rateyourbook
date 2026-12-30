package com.villanidarius.rateyourbook.user;

import com.villanidarius.rateyourbook.booklist.BookListRepository;
import com.villanidarius.rateyourbook.booklist.BookListResponse;
import com.villanidarius.rateyourbook.rating.RatingRepository;
import com.villanidarius.rateyourbook.rating.RatingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//every method returns an empty optional if the user doesn't exist
@Service
@RequiredArgsConstructor
public class UserService {

    private final UsersRepository usersRepository;
    private final BookListRepository bookListRepository;
    private final RatingRepository ratingRepository;

    public Optional<UserProfile> getProfile(String username) {
        return usersRepository.findByUsername(username).map(UserProfile::from);
    }

    public Optional<List<BookListResponse>> getBookLists(String username) {
        return usersRepository.findByUsername(username)
                .map(user -> bookListRepository.findAllByUserIdOrderById(user.getId())
                        .stream()
                        .map(BookListResponse::from)
                        .toList());
    }

    public Optional<List<RatingResponse>> getRatings(String username) {
        return usersRepository.findByUsername(username)
                .map(user -> ratingRepository.findAllByUserIdOrderByIdDesc(user.getId())
                        .stream()
                        .map(RatingResponse::from)
                        .toList());
    }

    public Optional<UserPhoto> getPhoto(String username) {
        return usersRepository.findByUsername(username).map(UserPhoto::from);
    }
}
