package pd15.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pd15.exception.BookNotAvailableException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BookTest {

    @Test
    void shouldBorrowBook() {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                3);
        book.borrow();
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void shouldBorrowLastAvailableCopy() {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                1);
        book.borrow();
        assertEquals(0, book.getAvailableCopies());
    }

    @Test
    void shouldThrowExceptionWhenBookIsNotAvailable() {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                0);
        assertThrows(BookNotAvailableException.class, book::borrow);
    }

    @Test
    void shouldReturnBook() {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                2);
        book.borrow();
        book.returnBack();
        assertEquals(2, book.getAvailableCopies());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5, 10})
    void shouldDecreaseAvailableCopies(int copies) {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                copies
        );
        book.borrow();
        assertEquals(copies - 1, book.getAvailableCopies());
    }

    @Test
    void shouldDecreaseAvailableCopiesAfterMultipleBorrows() {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                3
        );
        book.borrow();
        book.borrow();

        assertEquals(1, book.getAvailableCopies());
    }
}
