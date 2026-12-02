package pd15.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pd15.domain.Book;
import pd15.domain.Member;
import pd15.domain.Loan;
import pd15.domain.LoanStatus;
import pd15.dto.CreateLoanCommand;
import pd15.dto.ReturnBookCommand;
import pd15.dto.LoanDto;
import pd15.exception.BookNotFoundException;
import pd15.exception.BookNotAvailableException;
import pd15.exception.LoanLimitExceededException;
import pd15.exception.LoanNotFoundException;
import pd15.exception.MemberNotFoundException;
import pd15.repository.BookRepository;
import pd15.repository.LoanRepository;
import pd15.repository.MemberRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private Book book;
    private Member member;
    private Loan loan;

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
        member = Member.of(
                1L,
                "Jan Kowalski",
                "jan@example.com",
                new ArrayList<>()
        );
        LocalDateTime borrowedAt = LocalDateTime.now();
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        loan = Loan.of(
                1L,
                book,
                member,
                borrowedAt,
                dueDate,
                null,
                LoanStatus.ACTIVE
        );
    }

    @Test
    void shouldBorrowBook() {
        CreateLoanCommand command = new CreateLoanCommand(1L, 1L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.nextId()).thenReturn(1L);
        when(loanRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LoanDto result = loanService.borrowBook(command);
        assertEquals(1L, result.id());
        assertEquals(LoanStatus.ACTIVE, result.status());
        assertEquals("Solaris", result.bookTitle());
        assertEquals("Jan Kowalski", result.memberName());
        assertEquals(2, book.getAvailableCopies());
        assertEquals(1, member.getLoans().size());

        verify(bookRepository).save(book);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void shouldThrowExceptionWhenMemberDoesNotExist() {
        CreateLoanCommand command = new CreateLoanCommand(999L, 1L);

        when(memberRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                MemberNotFoundException.class,
                () -> loanService.borrowBook(command)
        );

        verify(bookRepository, never()).findById(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenBookDoesNotExist() {
        CreateLoanCommand command = new CreateLoanCommand(1L, 999L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                BookNotFoundException.class,
                () -> loanService.borrowBook(command)
        );

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void shouldThrowExceptionWhenBookIsNotAvailable() {
        Book unavailableBook = Book.of(
                2L,
                "9788373271898",
                "Lalka",
                "Bolesław Prus",
                1890,
                0
        );

        CreateLoanCommand command = new CreateLoanCommand(1L, 2L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(unavailableBook));

        assertThrows(
                BookNotAvailableException.class,
                () -> loanService.borrowBook(command)
        );

        assertEquals(0, unavailableBook.getAvailableCopies());

        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void shouldThrowExceptionWhenLoanLimitIsReached() {
        for (long i = 1; i <= 3; i++) {
            member.addLoan(Loan.of(
                    i,
                    book,
                    member,
                    LocalDateTime.now(),
                    LocalDateTime.now().plusDays(14),
                    null,
                    LoanStatus.ACTIVE
            ));
        }

        CreateLoanCommand command = new CreateLoanCommand(1L, 1L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(
                LoanLimitExceededException.class,
                () -> loanService.borrowBook(command)
        );

        assertEquals(3, book.getAvailableCopies());

        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void shouldReturnBook() {
        ReturnBookCommand command = new ReturnBookCommand(1L);
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(loan)).thenReturn(loan);

        LoanDto result = loanService.returnBook(command);

        assertEquals(1L, result.id());
        assertEquals(LoanStatus.RETURNED, result.status());
        assertNotNull(result.returnedAt());
        assertEquals("Solaris", result.bookTitle());
        assertEquals(4, book.getAvailableCopies());
        verify(bookRepository).save(book);
        verify(loanRepository).save(loan);
    }

    @Test
    void shouldThrowExceptionWhenLoanDoesNotExist() {
        ReturnBookCommand command = new ReturnBookCommand(999L);

        when(loanRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class, () -> loanService.returnBook(command));
        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void shouldThrowExceptionWhenReturningAlreadyReturnedLoan() {
        loan.complete();

        ReturnBookCommand command = new ReturnBookCommand(1L);

        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

        assertThrows(IllegalStateException.class, () -> loanService.returnBook(command));
        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(4, book.getAvailableCopies());
        verify(bookRepository, never()).save(any(Book.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void shouldGetActiveLoans() {
        Loan returnedLoan = Loan.of(
                2L,
                book,
                member,
                LocalDateTime.now().minusDays(20),
                LocalDateTime.now().minusDays(6),
                LocalDateTime.now().minusDays(10),
                LoanStatus.RETURNED
        );

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(loanRepository.findByMemberId(1L)).thenReturn(List.of(loan, returnedLoan));
        List<LoanDto> result = loanService.getActiveLoans(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(LoanStatus.ACTIVE, result.get(0).status());
        assertEquals("Solaris", result.get(0).bookTitle());
    }

    @Test
    void shouldThrowExceptionWhenMemberDoesNotExistWhileGettingActiveLoans() {
        when(memberRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(MemberNotFoundException.class, () -> loanService.getActiveLoans(999L));
        verify(loanRepository, never()).findByMemberId(anyLong());
    }

    @Test
    void shouldGetOverdueLoans() {
        Loan overdueLoan = Loan.of(
                2L,
                book,
                member,
                LocalDateTime.now().minusDays(30),
                LocalDateTime.now().minusDays(16),
                null,
                LoanStatus.ACTIVE
        );
        when(loanRepository.findAll()).thenReturn(List.of(loan, overdueLoan));
        List<LoanDto> result = loanService.getOverdueLoans();

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).id());
        assertEquals(LoanStatus.ACTIVE, result.get(0).status());
        assertTrue(overdueLoan.isOverdue());
    }

    @Test
    void shouldReturnEmptyListWhenNoOverdueLoansExist() {
        when(loanRepository.findAll()).thenReturn(List.of(loan));
        List<LoanDto> result = loanService.getOverdueLoans();

        assertTrue(result.isEmpty());
    }
}
