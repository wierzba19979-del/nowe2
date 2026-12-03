package pd15.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pd15.domain.Member;
import pd15.dto.MemberDto;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class MemberMapperTest {
    private Member member;

    @BeforeEach
    void setUp() {
        member = Member.of(
                1L,
                "Jan Kowalski",
                "jan@example.com",
                new ArrayList<>()
        );
    }

    @Test
    void shouldMapMemberToDto() {
        MemberDto memberDto = MemberMapper.toDto(member);
        assertEquals(1L, memberDto.id());
        assertEquals("Jan Kowalski", memberDto.name());
        assertEquals("jan@example.com", memberDto.email());
    }
}