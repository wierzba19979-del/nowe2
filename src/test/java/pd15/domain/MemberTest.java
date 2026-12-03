package pd15.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {
    private Member member;
    private Book book;
    private LocalDateTime borrowedAt;
    private LocalDateTime dueDate;

    @BeforeEach
    void setUp() {
        member = Member.of(
                1L,
                "Jan Kowalski",
                "jan@example.com",
                new ArrayList<>()
        );
        book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                3
        );
        borrowedAt = LocalDateTime.now();
        dueDate = borrowedAt.plusDays(14);
    }

    @Test
    void shouldAllowBorrowingWhenOneLoanIsReturned() {
        addLoan(1L, LoanStatus.ACTIVE);
        addLoan(2L, LoanStatus.ACTIVE);
        addLoan(3L, LoanStatus.RETURNED);

        assertTrue(member.canBorrowBook());
    }

    @Test
    void shouldAddLoanToMember() {
        Loan loan = createLoan(1L, LoanStatus.ACTIVE);

        member.addLoan(loan);

        assertEquals(1, member.getLoans().size());
        assertTrue(member.getLoans().contains(loan));
    }

    private void addLoan(Long id, LoanStatus status) {
        member.addLoan(createLoan(id, status));
    }

    private Loan createLoan(Long id, LoanStatus status) {
        return Loan.of(
                id,
                book,
                member,
                borrowedAt,
                dueDate,
                status == LoanStatus.RETURNED ? borrowedAt.plusDays(2) : null,
                status
        );
    }

    @Test
    void shouldAllowBorrowingWhenAllLoansAreReturned() {
        addLoan(1L, LoanStatus.RETURNED);
        addLoan(2L, LoanStatus.RETURNED);
        addLoan(3L, LoanStatus.RETURNED);

        assertTrue(member.canBorrowBook());
    }

    @Test
    void shouldAddMultipleLoansToMember() {
        Loan firstLoan = createLoan(1L, LoanStatus.ACTIVE);
        Loan secondLoan = createLoan(2L, LoanStatus.ACTIVE);

        member.addLoan(firstLoan);
        member.addLoan(secondLoan);

        assertEquals(2, member.getLoans().size());
        assertTrue(member.getLoans().contains(firstLoan));
        assertTrue(member.getLoans().contains(secondLoan));
    }

    @ParameterizedTest
    @CsvSource({
            "0, true",
            "1, true",
            "2, true",
            "3, false",
            "4, false"
    })
    void shouldCheckBorrowingPermission(int activeLoans, boolean expected) {
        for (int i = 0; i < activeLoans; i++) {
            Loan loan = Loan.of(
                    (long) i + 1,
                    book,
                    member,
                    borrowedAt,
                    dueDate,
                    null,
                    LoanStatus.ACTIVE
            );
            member.addLoan(loan);
        }
        assertEquals(expected, member.canBorrowBook());
    }
}
