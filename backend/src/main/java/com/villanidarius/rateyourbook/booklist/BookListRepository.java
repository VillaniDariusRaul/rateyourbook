package com.villanidarius.rateyourbook.booklist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookListRepository extends JpaRepository<BookList, Integer> {
    List<BookList> findAllByUserId(Integer userId);
}
