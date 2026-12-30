package com.villanidarius.rateyourbook.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface UsersRepository extends JpaRepository<User, Integer> {
    // gets the user using either mail or user
    // don't modify the function name as it builds a query fron the name
    Optional<User> findByEmailOrUsername(String email, String username);

    Optional<User> findByUsername(String username);
}
