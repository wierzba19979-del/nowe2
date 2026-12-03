package pd15.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd15.domain.Book;
import pd15.dto.BookDto;

import static org.junit.jupiter.api.Assertions.*;

class BookMapperTest {
    private Book book;

    @BeforeEach
    void setUp() {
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
    void shouldMapBookToDto(){
        BookDto bookDto = BookMapper.toDto(book);
        assertEquals(1L, bookDto.id());
        assertEquals("9788307033423", bookDto.isbn());
        assertEquals("Solaris", bookDto.title());
        assertEquals("Stanisław Lem", bookDto.author());
        assertEquals(1961, bookDto.year());
        assertEquals(3, bookDto.availableCopies());
    }
}