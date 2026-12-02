package pd15.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {
    private Book book;
    private Member member;
    private Loan loan;

    @BeforeEach
    void setUp() {
        book = Book.of(1L, "9788307033423", "Solaris", "Stanisław Lem", 1961, 0);
        member = Member.of(1L, "Jan Kowalski", "jan@example.com", new ArrayList<>());
        LocalDateTime borrowedAt = LocalDateTime.now();
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        loan = Loan.of(1L, book, member, borrowedAt, dueDate, null, LoanStatus.ACTIVE
        );
    }

    @Test
    void shouldCompleteLoan() {
        loan.complete();

        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertNotNull(loan.getReturnedAt());
        assertEquals(1, book.getAvailableCopies());
    }

    @Test
    void shouldThrowExceptionWhenCompletingAlreadyReturnedLoan() {
        loan.complete();

        LocalDateTime returnedAt = loan.getReturnedAt();
        int availableCopies = book.getAvailableCopies();

        assertThrows(IllegalStateException.class, () -> loan.complete());

        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(returnedAt, loan.getReturnedAt());
        assertEquals(availableCopies, book.getAvailableCopies());
    }

    @Test
    void shouldReturnTrueWhenLoanIsOverdue() {
        LocalDateTime borrowedAt = LocalDateTime.now().minusDays(20);
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        Loan overdueLoan = Loan.of(
                2L,
                book,
                member,
                borrowedAt,
                dueDate,
                null,
                LoanStatus.ACTIVE
        );
        assertTrue(overdueLoan.isOverdue());
    }

    @Test
    void shouldReturnFalseWhenLoanIsNotOverdue() {
        LocalDateTime borrowedAt = LocalDateTime.now();
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        Loan activeLoan = Loan.of(
                2L,
                book,
                member,
                borrowedAt,
                dueDate,
                null,
                LoanStatus.ACTIVE
        );
        assertFalse(activeLoan.isOverdue());
    }

    @Test
    void shouldReturnFalseWhenLoanIsReturnedEvenIfDueDatePassed() {
        LocalDateTime borrowedAt = LocalDateTime.now().minusDays(20);
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        LocalDateTime returnedAt = borrowedAt.plusDays(10);
        Loan returnedLoan = Loan.of(
                2L,
                book,
                member,
                borrowedAt,
                dueDate,
                returnedAt,
                LoanStatus.RETURNED
        );
        assertFalse(returnedLoan.isOverdue());
    }
}