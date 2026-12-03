package pd15.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd15.domain.Book;
import pd15.domain.Member;
import pd15.domain.Loan;
import pd15.domain.LoanStatus;
import pd15.dto.LoanDto;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class LoanMapperTest {
    private Loan loan;

    @BeforeEach
    void setUp() {
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                0
        );
        Member member = Member.of(1L, "Jan Kowalski", "jan@example.com", new ArrayList<>());
        LocalDateTime borrowedAt = LocalDateTime.now();
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        loan = Loan.of(1L, book, member, borrowedAt, dueDate, null, LoanStatus.ACTIVE);
    }

    @Test
    void shouldMapLoanToDto() {
        LoanDto loanDto = LoanMapper.toDto(loan);

        assertEquals(1L, loanDto.id());
        assertEquals(1L, loanDto.bookId());
        assertEquals("Solaris", loanDto.bookTitle());
        assertEquals(1L, loanDto.memberId());
        assertEquals("Jan Kowalski", loanDto.memberName());
        assertEquals(loan.getBorrowedAt(), loanDto.borrowedAt());
        assertEquals(loan.getDueDate(), loanDto.dueDate());
        assertNull(loanDto.returnedAt());
        assertEquals(LoanStatus.ACTIVE, loanDto.status());
    }

    @Test
    void shouldMapReturnedLoanToDto() {
        LocalDateTime returnedAt = loan.getBorrowedAt().plusDays(10);
        Loan returnedLoan = Loan.of(
                2L,
                loan.getBook(),
                loan.getMember(),
                loan.getBorrowedAt(),
                loan.getDueDate(),
                returnedAt,
                LoanStatus.RETURNED
        );
        LoanDto loanDto = LoanMapper.toDto(returnedLoan);

        assertEquals(2L, loanDto.id());
        assertEquals(LoanStatus.RETURNED, loanDto.status());
        assertEquals(returnedAt, loanDto.returnedAt());
    }
}
