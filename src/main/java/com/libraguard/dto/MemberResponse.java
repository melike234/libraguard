package com.libraguard.dto;

import com.libraguard.model.Member;

import java.time.LocalDateTime;

public record MemberResponse(
        Long id,
        String fullName,
        String email,
        boolean active,
        LocalDateTime createdAt
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getFullName(),
                member.getEmail(),
                member.isActive(),
                member.getCreatedAt()
        );
    }
}
