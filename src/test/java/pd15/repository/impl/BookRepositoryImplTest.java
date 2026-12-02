package pd15.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd15.domain.Book;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BookRepositoryImplTest {
    private BookRepositoryImpl bookRepository;
    private Book book;

    @BeforeEach
    void setUp() {
        bookRepository = new BookRepositoryImpl();
        book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                3
        );
    }

    @Test
    void shouldSaveBook() {
        Book savedBook = bookRepository.save(book);

        assertNotNull(savedBook);
        assertEquals(book, savedBook);
    }

    @Test
    void shouldFindBookById() {
        bookRepository.save(book);

        Optional<Book> result = bookRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(book, result.get());
    }

    @Test
    void shouldFindBookByIsbn() {
        bookRepository.save(book);

        Optional<Book> result = bookRepository.findByIsbn("9788307033423");

        assertTrue(result.isPresent());
        assertEquals(book, result.get());
    }

    @Test
    void shouldReturnEmptyWhenBookDoesNotExist() {
        Optional<Book> result = bookRepository.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenIsbnDoesNotExist() {
        Optional<Book> result = bookRepository.findByIsbn("0000000000000");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenIsbnIsNull() {
        Optional<Book> result = bookRepository.findByIsbn(null);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllBooks() {
        Book secondBook = Book.of(
                2L,
                "9788373271898",
                "Lalka",
                "Bolesław Prus",
                1890,
                5
        );

        bookRepository.save(book);
        bookRepository.save(secondBook);
        var result = bookRepository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(book));
        assertTrue(result.contains(secondBook));
    }
}