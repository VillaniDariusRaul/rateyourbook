package com.villanidarius.rateyourbook.booklist;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface BookListRepository extends JpaRepository<BookList, Integer> {
    List<BookList> findAllByUserId(Integer userId);

    //loads the books in the same query
    @EntityGraph(attributePaths = "books")
    List<BookList> findAllByUserIdOrderById(Integer userId);

    //finds the list only if it belongs to the user, and locks its row until the transaction ends
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BookList> findLockedByIdAndUserId(Integer id, Integer userId);
}
