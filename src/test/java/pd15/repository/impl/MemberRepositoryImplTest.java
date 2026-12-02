package pd15.repository.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd15.domain.Member;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MemberRepositoryImplTest {
    private MemberRepositoryImpl memberRepository;
    private Member member;

    @BeforeEach
    void setUp() {
        memberRepository = new MemberRepositoryImpl();
        member = Member.of(1L, "Jan Kowalski", "jan@example.com", new ArrayList<>());
    }

    @Test
    void shouldSaveMember() {
        Member savedMember = memberRepository.save(member);

        assertNotNull(savedMember);
        assertEquals(member, savedMember);
    }

    @Test
    void shouldFindMemberById() {
        memberRepository.save(member);

        Optional<Member> result = memberRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(member, result.get());
    }

    @Test
    void shouldReturnEmptyWhenMemberDoesNotExist() {
        Optional<Member> result = memberRepository.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllMembers() {
        Member secondMember = Member.of(
                2L,
                "Anna Nowak",
                "anna@example.com",
                new ArrayList<>()
        );
        memberRepository.save(member);
        memberRepository.save(secondMember);
        var result = memberRepository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(member));
        assertTrue(result.contains(secondMember));
    }

    @Test
    void shouldReturnEmptyListWhenNoMembersExist() {
        assertTrue(memberRepository.findAll().isEmpty());
    }
}