package pd15.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pd15.domain.Member;
import pd15.dto.MemberDto;
import pd15.exception.MemberNotFoundException;
import pd15.repository.MemberRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberServiceImpl memberService;

    private Member member;
    private MemberDto memberDto;

    @BeforeEach
    void setUp() {
        member = Member.of(
                1L,
                "Jan Kowalski",
                "jan@example.com",
                new ArrayList<>()
        );

        memberDto = new MemberDto(
                1L,
                "Jan Kowalski",
                "jan@example.com"
        );
    }

    @Test
    void shouldRegisterMember() {
        when(memberRepository.save(member)).thenReturn(member);
        MemberDto result = memberService.registerMember(member);

        assertEquals(memberDto, result);
        verify(memberRepository).save(member);
    }

    @Test
    void shouldFindMemberById() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        MemberDto result = memberService.findById(1L);

        assertEquals(memberDto, result);
        verify(memberRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenMemberDoesNotExist() {
        when(memberRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(MemberNotFoundException.class, () -> memberService.findById(999L));
        verify(memberRepository).findById(999L);
    }

    @Test
    void shouldFindAllMembers() {
        Member secondMember = Member.of(
                2L,
                "Anna Nowak",
                "anna@example.com",
                new ArrayList<>()
        );
        MemberDto secondMemberDto = new MemberDto(
                2L,
                "Anna Nowak",
                "anna@example.com"
        );

        when(memberRepository.findAll()).thenReturn(List.of(member, secondMember));
        List<MemberDto> result = memberService.findAll();

        assertEquals(2, result.size());
        assertEquals(memberDto, result.get(0));
        assertEquals(secondMemberDto, result.get(1));
        verify(memberRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoMembersExist() {
        when(memberRepository.findAll()).thenReturn(List.of());
        List<MemberDto> result = memberService.findAll();

        assertTrue(result.isEmpty());
        verify(memberRepository).findAll();
    }
}
