package com.villanidarius.rateyourbook.book;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fills the book table from Open Library (https://openlibrary.org/developers/api) until it holds
 * {@link #TARGET_BOOKS} books. Title, author and cover are kept as Open Library gives them; a book is
 * only skipped when it has no cover, no author, no description, a description that isn't English,
 * or a title/author list too long for its column.
 * Books are saved after every subject, so a stopped run keeps what it saved and the next start continues.
 * Disable with {@code app.seed-books=false}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed-books", havingValue = "true", matchIfMissing = true)
public class BookSeeder implements CommandLineRunner {

    private static final int TARGET_BOOKS = 200;
    private static final int PER_SUBJECT = 15;
    // column sizes in Book: title is 255 characters, author 1000, description has no limit
    private static final int MAX_TITLE = 255;
    private static final int MAX_AUTHOR = 1000;

    private static final List<String> SUBJECTS = List.of(
            "fiction", "classics", "fantasy", "science_fiction", "mystery", "thriller",
            "romance", "horror", "historical_fiction", "young_adult", "adventure",
            "biography", "history", "philosophy", "psychology", "self-help", "poetry",
            "humor", "dystopias", "crime"
    );

    // common English words; a description needs more of these than of the foreign ones below
    private static final Set<String> ENGLISH_WORDS = Set.of("the", "and", "of", "to", "is", "his", "her", "with");
    private static final Set<String> FOREIGN_WORDS = Set.of(
            "le", "la", "les", "et", "est", "une", "des", "du", "der", "und", "ist", "die", "das",
            "il", "di", "che", "della", "el", "que", "los");

    private static final ParameterizedTypeReference<Map<String, Object>> JSON = new ParameterizedTypeReference<>() {};

    private final BookRepository bookRepository;

    private final RestClient openLibrary = RestClient.builder()
            .baseUrl("https://openlibrary.org")
            .defaultHeader("User-Agent", "RateYourBook/0.1 (book seeder)")
            .build();

    @Override
    public void run(String... args) {
        long total = bookRepository.count();
        if (total >= TARGET_BOOKS) {
            log.info("Book table already has {} books, skipping Open Library seed", total);
            return;
        }
        log.info("Book table has {} books, seeding up to {} from Open Library...", total, TARGET_BOOKS);

        Set<String> savedTitles = new HashSet<>();
        bookRepository.findAll().forEach(book -> savedTitles.add(book.getTitle()));

        // page 1 of every subject first, then page 2 if we still need more
        for (int page = 1; page <= 2 && total < TARGET_BOOKS; page++) {
            for (String subject : SUBJECTS) {
                if (total >= TARGET_BOOKS) break;
                int quota = (int) Math.min(page == 1 ? PER_SUBJECT : TARGET_BOOKS, TARGET_BOOKS - total);

                List<Book> books = new ArrayList<>();
                for (Map<String, Object> doc : search(subject, page)) {
                    if (books.size() >= quota) break;
                    Book book = toBook(doc);
                    if (book != null && savedTitles.add(book.getTitle())) books.add(book);
                }

                bookRepository.saveAll(books);
                total += books.size();
                log.info("Open Library seed: {}/{} books after subject '{}'", total, TARGET_BOOKS, subject);
            }
        }
        log.info("Open Library seed finished, book table has {} books", total);
    }

    /** Builds a Book from one search result, or returns null if it should be skipped. */
    private Book toBook(Map<String, Object> doc) {
        String title = (String) doc.get("title");
        List<?> authors = (List<?>) doc.get("author_name");
        Object coverId = doc.get("cover_i");
        if (title == null || authors == null || authors.isEmpty() || coverId == null) return null;

        // skip the rare book whose title or author list doesn't fit its column
        String author = String.join(", ", authors.stream().map(String::valueOf).toList());
        if (title.length() > MAX_TITLE || author.length() > MAX_AUTHOR) return null;

        // the search results have no description, so fetch it from the book's work page
        String description = descriptionOf(fetch(doc.get("key") + ".json").get("description"));
        if (description == null || !isEnglish(description)) return null;

        return Book.builder()
                .title(title)
                .author(author)
                .description(description)
                .imgLink("https://covers.openlibrary.org/b/id/" + coverId + "-L.jpg")
                .build();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> search(String subject, int page) {
        Object docs = fetch("/search.json?q=subject:{subject} language:eng&sort=editions"
                        + "&fields=key,title,author_name,cover_i&limit=60&page={page}", subject, page)
                .get("docs");
        return docs instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
    }

    private Map<String, Object> fetch(String uri, Object... vars) {
        try {
            Map<String, Object> body = openLibrary.get().uri(uri, vars).retrieve().body(JSON);
            return body != null ? body : Map.of();
        } catch (Exception e) {
            log.warn("Open Library request {} failed: {}", uri, e.getMessage());
            return Map.of();
        }
    }

    // a description is either a plain string or {"type": "/type/text", "value": "..."}
    private static String descriptionOf(Object value) {
        if (value instanceof Map<?, ?> map) value = map.get("value");
        return value instanceof String s && !s.isBlank() ? s.trim() : null;
    }

    private static boolean isEnglish(String text) {
        int english = 0, foreign = 0;
        for (String word : text.toLowerCase().split("[^\\p{L}]+")) {
            if (ENGLISH_WORDS.contains(word)) english++;
            else if (FOREIGN_WORDS.contains(word)) foreign++;
        }
        return english > foreign;
    }
}
