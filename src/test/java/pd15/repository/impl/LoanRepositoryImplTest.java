package pd15.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd15.domain.Book;
import pd15.domain.Loan;
import pd15.domain.LoanStatus;
import pd15.domain.Member;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LoanRepositoryImplTest {
    private LoanRepositoryImpl loanRepository;
    private Loan loan;
    private Member member;

    @BeforeEach
    void setUp() {
        loanRepository = new LoanRepositoryImpl();
        Book book = Book.of(
                1L,
                "9788307033423",
                "Solaris",
                "Stanisław Lem",
                1961,
                0
        );
        member = Member.of(1L, "Jan Kowalski", "jan@example.com", new ArrayList<>());
        LocalDateTime borrowedAt = LocalDateTime.now();
        LocalDateTime dueDate = borrowedAt.plusDays(14);
        loan = Loan.of(1L, book, member, borrowedAt, dueDate, null, LoanStatus.ACTIVE);
    }

    @Test
    void shouldSaveLoan() {
        Loan savedLoan = loanRepository.save(loan);

        assertNotNull(savedLoan);
        assertEquals(loan, savedLoan);
    }

    @Test
    void shouldFindLoanById() {
        loanRepository.save(loan);

        Optional<Loan> result = loanRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(loan, result.get());
    }

    @Test
    void shouldReturnEmptyWhenLoanDoesNotExist() {
        Optional<Loan> result = loanRepository.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindLoansByMemberId() {
        loanRepository.save(loan);

        assertEquals(1, loanRepository.findByMemberId(1L).size());
        assertEquals(loan, loanRepository.findByMemberId(1L).get(0));
    }

    @Test
    void shouldReturnEmptyListWhenMemberHasNoLoans() {
        assertTrue(loanRepository.findByMemberId(999L).isEmpty());
    }

    @Test
    void shouldReturnAllLoans() {
        Book secondBook = Book.of(
                2L,
                "9788373271898",
                "Lalka",
                "Bolesław Prus",
                1890,
                0
        );
        Loan secondLoan = Loan.of(
                2L,
                secondBook,
                member,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(14),
                null,
                LoanStatus.ACTIVE
        );
        loanRepository.save(loan);
        loanRepository.save(secondLoan);
        var result = loanRepository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(loan));
        assertTrue(result.contains(secondLoan));
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansExist() {
        assertTrue(loanRepository.findAll().isEmpty());
    }

    @Test
    void shouldGenerateSequentialIds() {
        assertEquals(1L, loanRepository.nextId());
        assertEquals(2L, loanRepository.nextId());
        assertEquals(3L, loanRepository.nextId());
    }

    @Test
    void shouldFindOnlyLoansBelongingToMember() {
        Member secondMember = Member.of(
                2L,
                "Anna Nowak",
                "anna@example.com",
                new ArrayList<>()
        );
        Loan secondLoan = Loan.of(
                2L,
                loan.getBook(),
                secondMember,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(14),
                null,
                LoanStatus.ACTIVE
        );
        loanRepository.save(loan);
        loanRepository.save(secondLoan);
        var result = loanRepository.findByMemberId(member.getId());

        assertEquals(1, result.size());
        assertTrue(result.contains(loan));
        assertFalse(result.contains(secondLoan));
    }
}