package com.villanidarius.rateyourbook;

import com.villanidarius.rateyourbook.book.Book;
import com.villanidarius.rateyourbook.rating.Rating;
import com.villanidarius.rateyourbook.user.Role;
import com.villanidarius.rateyourbook.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//the data is rolled back after each test
@SpringBootTest(properties = "app.seed-books=false")
@AutoConfigureMockMvc
@Transactional
class AverageRatingTests {

    private static final String URL = "/api/v1/management/ratings/recalculate";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EntityManager entityManager;

    @Test
    @WithMockUser(roles = "ADMIN")
    void recalculatesEveryBook() throws Exception {
        Book rated = newBook(null);
        Book outdated = newBook("1.00");
        Book unrated = newBook("5.00");
        for (String rating : new String[]{"5.0", "4.0", "4.0"}) {
            User user = newUser();
            newRating(user, rated, rating);
            newRating(user, outdated, "3.5");
        }

        mockMvc.perform(post(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedBooks").isNumber());

        assertEquals(new BigDecimal("4.33"), averageOf(rated));
        assertEquals(new BigDecimal("3.50"), averageOf(outdated));
        assertNull(averageOf(unrated));

        //nothing changed since, so nothing is written
        mockMvc.perform(post(URL)).andExpect(jsonPath("$.updatedBooks").value(0));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void allowsManagers() throws Exception {
        mockMvc.perform(post(URL)).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void rejectsNormalUsers() throws Exception {
        mockMvc.perform(post(URL)).andExpect(status().isForbidden());
    }

    @Test
    void rejectsAnonymousRequests() throws Exception {
        mockMvc.perform(post(URL)).andExpect(status().isUnauthorized());
    }

    private BigDecimal averageOf(Book book) {
        return entityManager.find(Book.class, book.getId()).getAvgRating();
    }

    private Book newBook(String average) {
        Book book = Book.builder().title("Dune").author("Frank Herbert")
                .avgRating(average == null ? null : new BigDecimal(average)).build();
        entityManager.persist(book);
        return book;
    }

    private User newUser() {
        String username = "test-" + UUID.randomUUID();
        User user = User.builder().username(username).email(username + "@example.com")
                .password("hash").role(Role.USER).build();
        entityManager.persist(user);
        return user;
    }

    private void newRating(User user, Book book, String rating) {
        entityManager.persist(Rating.builder().user(user).book(book).rating(new BigDecimal(rating)).build());
    }
}
