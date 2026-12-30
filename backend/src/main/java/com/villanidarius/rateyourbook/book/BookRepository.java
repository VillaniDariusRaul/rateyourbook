package com.villanidarius.rateyourbook.book;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Integer> {
    //locks the book's row until the transaction ends
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Book> findLockedById(Integer id);

    //one query for all books: only writes the ones whose average changed, null means no ratings
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            update book
            set avg_rating = calculated.average
            from (
                select b.id, round(avg(r.rating), 2) as average
                from book b
                left join rating r on r.book_id = b.id
                group by b.id
            ) calculated
            where calculated.id = book.id
              and book.avg_rating is distinct from calculated.average
            """)
    int updateAverageRatings();
}
