package com.villanidarius.rateyourbook;

import com.villanidarius.rateyourbook.book.Book;
import com.villanidarius.rateyourbook.booklist.BookList;
import com.villanidarius.rateyourbook.rating.Rating;
import com.villanidarius.rateyourbook.user.Role;
import com.villanidarius.rateyourbook.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//the data is rolled back after each test
@SpringBootTest(properties = "app.seed-books=false")
@AutoConfigureMockMvc
@Transactional
@WithMockUser
class UserControllerTests {

    private static final String URL = "/api/v1/users/{username}";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EntityManager entityManager;

    private String username;

    @BeforeEach
    void createUser() {
        username = "test-" + UUID.randomUUID();
        User user = User.builder()
                .username(username)
                .email(username + "@example.com")
                .password("hash")
                .imgLink("https://example.com/me.jpg")
                .role(Role.USER)
                .build();
        Book book = Book.builder().title("Dune").author("Frank Herbert").build();
        entityManager.persist(user);
        entityManager.persist(book);
        entityManager.persist(BookList.builder().name("Favorites").user(user).books(Set.of(book)).build());
        entityManager.persist(BookList.builder().name("Empty").user(user).build());
        Book secondBook = Book.builder().title("Emma").author("Jane Austen").build();
        entityManager.persist(secondBook);
        entityManager.persist(Rating.builder().user(user).book(book).rating(new BigDecimal("4.5")).comment("Great").build());
        entityManager.persist(Rating.builder().user(user).book(secondBook).rating(new BigDecimal("3.0")).build());
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void returnsProfileWithoutPrivateFields() throws Exception {
        mockMvc.perform(get(URL, username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.imgLink").value("https://example.com/me.jpg"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void returnsListsWithBooks() throws Exception {
        mockMvc.perform(get(URL + "/booklists", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Favorites"))
                .andExpect(jsonPath("$[0].books[0].title").value("Dune"))
                .andExpect(jsonPath("$[1].books").isEmpty());
    }

    @Test
    void returnsRatingsNewestFirst() throws Exception {
        mockMvc.perform(get(URL + "/userRatings", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].book.title").value("Emma"))
                .andExpect(jsonPath("$[1].book.title").value("Dune"))
                .andExpect(jsonPath("$[1].rating").value(4.5))
                .andExpect(jsonPath("$[1].comment").value("Great"))
                .andExpect(jsonPath("$[1].user").doesNotExist());
    }

    @Test
    void returnsPhoto() throws Exception {
        mockMvc.perform(get(URL + "/photo", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imgLink").value("https://example.com/me.jpg"));
    }

    @Test
    void returns404ForUnknownUser() throws Exception {
        for (String path : new String[]{"", "/booklists", "/userRatings", "/photo"}) {
            mockMvc.perform(get(URL + path, "missing-" + username)).andExpect(status().isNotFound());
        }
    }

    @Test
    void rejectsAnonymousRequests() throws Exception {
        mockMvc.perform(get(URL, username).with(anonymous())).andExpect(status().is4xxClientError());
    }
}
