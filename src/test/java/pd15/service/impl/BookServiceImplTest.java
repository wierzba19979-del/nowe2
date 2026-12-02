package pd15.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pd15.domain.Book;
import pd15.dto.BookDto;
import pd15.exception.BookNotFoundException;
import pd15.repository.BookRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book book;
    private BookDto bookDto;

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

        bookDto = new BookDto(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                3
        );
    }

    @Test
    void shouldAddBook() {
        when(bookRepository.save(book)).thenReturn(book);

        BookDto result = bookService.addBook(book);

        assertEquals(bookDto, result);
        verify(bookRepository).save(book);
    }

    @Test
    void shouldFindBookByIsbn() {
        when(bookRepository.findByIsbn(book.getIsbn()))
                .thenReturn(Optional.of(book));

        BookDto result = bookService.findByIsbn(book.getIsbn());

        assertEquals(bookDto, result);
        verify(bookRepository).findByIsbn(book.getIsbn());
    }

    @Test
    void shouldThrowExceptionWhenBookDoesNotExist() {
        when(bookRepository.findByIsbn("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(
                BookNotFoundException.class,
                () -> bookService.findByIsbn("unknown")
        );
    }

    @Test
    void shouldFindAvailableBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.findAvailable();

        assertEquals(1, result.size());
        assertEquals(bookDto, result.get(0));
    }

    @Test
    void shouldNotReturnUnavailableBooks() {
        Book unavailableBook = Book.of(
                2L,
                "9788373271898",
                "Lalka",
                "Bolesław Prus",
                1890,
                0
        );

        when(bookRepository.findAll()).thenReturn(List.of(book, unavailableBook));

        List<BookDto> result = bookService.findAvailable();

        assertEquals(1, result.size());
        assertEquals(bookDto, result.get(0));
        assertEquals(1L, result.get(0).id());
    }

    @Test
    void shouldSearchBooksByTitle() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.search("solar");

        assertEquals(1, result.size());
        assertEquals(bookDto, result.get(0));
    }

    @Test
    void shouldSearchBooksByAuthor() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.search("Lem");

        assertEquals(1, result.size());
        assertEquals(bookDto, result.get(0));
    }

    @Test
    void shouldSearchBooksByIsbn() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.search("9788307033423");

        assertEquals(1, result.size());
        assertEquals(bookDto, result.get(0));
    }

    @Test
    void shouldSearchBooksIgnoringCase() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.search("SOLARIS");

        assertEquals(1, result.size());
        assertEquals(bookDto, result.get(0));
    }

    @Test
    void shouldReturnEmptyListWhenNoBooksMatchSearchQuery() {
        when(bookRepository.findAll()).thenReturn(List.of(book));

        List<BookDto> result = bookService.search("Harry Potter");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenSearchQueryIsBlank() {
        List<BookDto> result = bookService.search(" ");

        assertTrue(result.isEmpty());
        verify(bookRepository, never()).findAll();
    }

}
