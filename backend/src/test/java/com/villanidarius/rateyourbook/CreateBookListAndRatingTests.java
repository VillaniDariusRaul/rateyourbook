package com.villanidarius.rateyourbook;

import com.villanidarius.rateyourbook.book.Book;
import com.villanidarius.rateyourbook.booklist.BookList;
import com.villanidarius.rateyourbook.user.Role;
import com.villanidarius.rateyourbook.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//the data is rolled back after each test
@SpringBootTest(properties = "app.seed-books=false")
@AutoConfigureMockMvc
@Transactional
class CreateBookListAndRatingTests {

    private static final String LISTS = "/api/v1/booklists";
    private static final String LIST_BOOK = LISTS + "/{listId}/books/{bookId}";
    private static final String RATING = "/api/v1/books/{bookId}/rating";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EntityManager entityManager;

    private User reader;
    private User otherReader;
    private Integer bookId;

    @BeforeEach
    void createData() {
        reader = newUser();
        otherReader = newUser();
        Book book = Book.builder().title("Dune").author("Frank Herbert").build();
        entityManager.persist(book);
        bookId = book.getId();
        reset();
    }

    @Test
    void createsListWithBooks() throws Exception {
        createList("{\"name\":\"Favorites\",\"description\":\"Best ones\",\"bookIds\":[" + bookId + "]}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.books[0].title").value("Dune"));
        reset();

        mockMvc.perform(get("/api/v1/users/{username}/booklists", reader.getUsername()).with(user(reader)))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Favorites"))
                .andExpect(jsonPath("$[0].description").value("Best ones"))
                .andExpect(jsonPath("$[0].books[0].id").value(bookId));
    }

    @Test
    void createsEmptyList() throws Exception {
        createList("{\"name\":\"To read\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.books").isEmpty());
    }

    @Test
    void rejectsInvalidLists() throws Exception {
        createList("{\"name\":\" \"}").andExpect(status().isBadRequest());
        createList("{}").andExpect(status().isBadRequest());
        createList("{\"name\":\"x\",\"bookIds\":[null]}").andExpect(status().isBadRequest());
        createList("{\"name\":\"x\",\"bookIds\":[-1]}").andExpect(status().isNotFound());
    }

    @Test
    void addsAndRemovesBooks() throws Exception {
        Integer listId = newList(reader);
        //the second time changes nothing
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(put(LIST_BOOK, listId, bookId).with(user(reader)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.books.length()").value(1))
                    .andExpect(jsonPath("$.books[0].id").value(bookId));
            reset();
        }
        assertEquals(1, entityManager.find(BookList.class, listId).getBooks().size());
        reset();

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(delete(LIST_BOOK, listId, bookId).with(user(reader)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.books").isEmpty());
            reset();
        }
        assertEquals(0, entityManager.find(BookList.class, listId).getBooks().size());
    }

    @Test
    void onlyTheOwnerCanChangeAList() throws Exception {
        Integer listId = newList(reader);
        mockMvc.perform(put(LIST_BOOK, listId, bookId).with(user(reader))).andExpect(status().isOk());
        reset();

        mockMvc.perform(put(LIST_BOOK, listId, bookId).with(user(otherReader))).andExpect(status().isNotFound());
        mockMvc.perform(delete(LIST_BOOK, listId, bookId).with(user(otherReader))).andExpect(status().isNotFound());
        mockMvc.perform(put(LIST_BOOK, listId, bookId)).andExpect(status().isUnauthorized());
        mockMvc.perform(delete(LIST_BOOK, listId, bookId)).andExpect(status().isUnauthorized());
        reset();
        assertEquals(1, entityManager.find(BookList.class, listId).getBooks().size());
    }

    @Test
    void deletesAListButNotItsBooks() throws Exception {
        Integer listId = newList(reader);
        mockMvc.perform(put(LIST_BOOK, listId, bookId).with(user(reader))).andExpect(status().isOk());
        reset();

        mockMvc.perform(delete(LISTS + "/{listId}", listId).with(user(reader))).andExpect(status().isNoContent());
        reset();
        assertNull(entityManager.find(BookList.class, listId));
        assertNotNull(entityManager.find(Book.class, bookId));

        mockMvc.perform(delete(LISTS + "/{listId}", listId).with(user(reader))).andExpect(status().isNotFound());
    }

    @Test
    void onlyTheOwnerCanDeleteAList() throws Exception {
        Integer listId = newList(reader);
        mockMvc.perform(delete(LISTS + "/{listId}", listId).with(user(otherReader))).andExpect(status().isNotFound());
        mockMvc.perform(delete(LISTS + "/{listId}", listId)).andExpect(status().isUnauthorized());
        reset();
        assertNotNull(entityManager.find(BookList.class, listId));
    }

    @Test
    void returns404ForMissingListOrBook() throws Exception {
        mockMvc.perform(put(LIST_BOOK, -1, bookId).with(user(reader))).andExpect(status().isNotFound());
        mockMvc.perform(delete(LIST_BOOK, -1, bookId).with(user(reader))).andExpect(status().isNotFound());
        mockMvc.perform(put(LIST_BOOK, newList(reader), -1).with(user(reader))).andExpect(status().isNotFound());
    }

    @Test
    void ratingAgainReplacesTheOldRating() throws Exception {
        rate(reader, bookId, "{\"rating\":4.5,\"comment\":\"Great\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(4.5))
                .andExpect(jsonPath("$.book.id").value(bookId));
        reset();
        rate(reader, bookId, "{\"rating\":2}").andExpect(status().isOk());
        reset();

        mockMvc.perform(get("/api/v1/users/{username}/userRatings", reader.getUsername()).with(user(reader)))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].rating").value(2.0))
                .andExpect(jsonPath("$[0].comment").isEmpty());
    }

    @Test
    void updatesTheAverageOfTheBook() throws Exception {
        rate(reader, bookId, "{\"rating\":4.5}").andExpect(status().isOk());
        rate(otherReader, bookId, "{\"rating\":3}").andExpect(status().isOk());
        reset();

        assertEquals("3.75", entityManager.find(Book.class, bookId).getAvgRating().toPlainString());
    }

    @Test
    void rejectsInvalidRatings() throws Exception {
        for (String body : new String[]{"{}", "{\"rating\":-0.5}", "{\"rating\":5.5}", "{\"rating\":4.3}"}) {
            rate(reader, bookId, body).andExpect(status().isBadRequest());
        }
        rate(reader, -1, "{\"rating\":4}").andExpect(status().isNotFound());
    }

    @Test
    void rejectsAnonymousRequests() throws Exception {
        mockMvc.perform(post(LISTS).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"x\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put(RATING, bookId).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":4}"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions createList(String body) throws Exception {
        return mockMvc.perform(post(LISTS).with(user(reader))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions rate(User user, Integer bookId, String body) throws Exception {
        return mockMvc.perform(put(RATING, bookId).with(user(user))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private Integer newList(User owner) {
        BookList list = BookList.builder().name("Favorites").user(owner).build();
        entityManager.persist(list);
        reset();
        return list.getId();
    }

    private User newUser() {
        String username = "test-" + UUID.randomUUID();
        User user = User.builder().username(username).email(username + "@example.com")
                .password("hash").role(Role.USER).build();
        entityManager.persist(user);
        return user;
    }

    //writes to the database and forgets the loaded entities, like a new request would
    private void reset() {
        entityManager.flush();
        entityManager.clear();
    }
}
