package pd15.integration;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;
import pd15.domain.Book;
import pd15.domain.LoanStatus;
import pd15.domain.Member;
import pd15.dto.CreateLoanCommand;
import pd15.dto.LoanDto;
import pd15.dto.ReturnBookCommand;
import pd15.exception.BookNotAvailableException;
import pd15.exception.LoanLimitExceededException;
import pd15.repository.impl.BookRepositoryImpl;
import pd15.repository.impl.LoanRepositoryImpl;
import pd15.repository.impl.MemberRepositoryImpl;
import pd15.service.impl.LoanServiceImpl;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceIT {
    private BookRepositoryImpl bookRepository;
    private MemberRepositoryImpl memberRepository;
    private LoanRepositoryImpl loanRepository;
    private LoanServiceImpl loanService;
    private Book book;
    private Member member;

    @BeforeEach
    void setUp() {
        bookRepository = new BookRepositoryImpl();
        memberRepository = new MemberRepositoryImpl();
        loanRepository = new LoanRepositoryImpl();
        loanService = new LoanServiceImpl(loanRepository, bookRepository, memberRepository);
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
        bookRepository.save(book);
        memberRepository.save(member);
    }

    @Test
    void shouldBorrowAndReturnBookSuccessfully() {
        CreateLoanCommand borrowCommand = new CreateLoanCommand(1L, 1L);
        LoanDto borrowedLoan = loanService.borrowBook(borrowCommand);

        assertEquals(1L, borrowedLoan.id());
        assertEquals(LoanStatus.ACTIVE, borrowedLoan.status());
        assertEquals("Solaris", borrowedLoan.bookTitle());
        assertEquals(2, bookRepository.findById(1L).orElseThrow().getAvailableCopies());
        assertEquals(1, loanRepository.findAll().size());
        assertEquals(1, memberRepository.findById(1L).orElseThrow().getLoans().size());

        ReturnBookCommand returnCommand = new ReturnBookCommand(borrowedLoan.id());
        LoanDto returnedLoan = loanService.returnBook(returnCommand);

        assertEquals(LoanStatus.RETURNED, returnedLoan.status());
        assertNotNull(returnedLoan.returnedAt());
        assertEquals(3, bookRepository.findById(1L).orElseThrow().getAvailableCopies());
        assertEquals(LoanStatus.RETURNED,
                loanRepository.findById(borrowedLoan.id())
                        .orElseThrow()
                        .getStatus());
    }

    @Test
    void shouldFailToBorrowUnavailableBook() {
        Book unavailableBook = Book.of(
                2L,
                "9788373271898",
                "Lalka",
                "Bolesław Prus",
                1890,
                0
        );
        bookRepository.save(unavailableBook);
        CreateLoanCommand command = new CreateLoanCommand(1L, 2L);

        assertThrows(BookNotAvailableException.class, () -> loanService.borrowBook(command));
        assertEquals(0, bookRepository.findById(2L).orElseThrow().getAvailableCopies());
        assertTrue(loanRepository.findAll().isEmpty());
        assertTrue(memberRepository.findById(1L).orElseThrow().getLoans().isEmpty());
    }

    @Test
    void shouldFailToBorrowingWhenLoanLimitIsReached() {
        for (long i = 1; i <= 3; i++) {
            Book borrowedBook = Book.of(
                    i + 10,
                    "ISBN-" + i,
                    "Book " + i,
                    "Author " + i,
                    2020,
                    2
            );
            bookRepository.save(borrowedBook);
            loanService.borrowBook(new CreateLoanCommand(1L, i + 10));
        }
        CreateLoanCommand command = new CreateLoanCommand(1L, 1L);

        assertThrows(LoanLimitExceededException.class, () -> loanService.borrowBook(command));
        assertEquals(3, loanRepository.findAll().size());
        assertEquals(3, memberRepository.findById(1L).orElseThrow().getLoans().size());
        assertEquals(3, bookRepository.findById(1L).orElseThrow().getAvailableCopies());
    }

}

