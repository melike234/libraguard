package com.libraguard.service;

import com.libraguard.dto.MemberRequest;
import com.libraguard.dto.MemberResponse;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Member;
import com.libraguard.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<MemberResponse> listMembers(String keyword, Boolean active) {
        String trimmedKeyword = trimToNull(keyword);
        return memberRepository.findMatchingMembers(trimmedKeyword, active)
                .stream()
                .map(MemberResponse::from)
                .toList();
    }

    public MemberResponse getMemberById(Long id) {
        return MemberResponse.from(findEntityOrThrow(id));
    }

    public Member findEntityOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Üye bulunamadı: id=" + id));
    }

    @Transactional
    public Member findOrCreateByEmail(String fullName, String email) {
        String normalizedEmail = normalizeEmail(email);
        return memberRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(() -> memberRepository.save(new Member(fullName.trim(), normalizedEmail, true)));
    }

    @Transactional
    public MemberResponse createMember(MemberRequest request) {
        String normalizedFullName = request.fullName().trim();
        String normalizedEmail = normalizeEmail(request.email());
        if (memberRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Bu e-posta ile kayıtlı bir üye zaten var: " + normalizedEmail);
        }
        if (memberRepository.existsByFullNameIgnoreCase(normalizedFullName)) {
            throw new DuplicateResourceException("Bu ad soyad ile kayıtlı bir üye zaten var: " + normalizedFullName);
        }

        boolean active = request.active() != null ? request.active() : true;
        Member member = new Member(normalizedFullName, normalizedEmail, active);
        return MemberResponse.from(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member existing = findEntityOrThrow(id);
        String normalizedFullName = request.fullName().trim();
        String normalizedEmail = normalizeEmail(request.email());

        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("Bu e-posta başka bir üyede kullanılıyor: " + normalizedEmail);
        }
        if (memberRepository.existsByFullNameIgnoreCaseAndIdNot(normalizedFullName, id)) {
            throw new DuplicateResourceException("Bu ad soyad başka bir üyede kullanılıyor: " + normalizedFullName);
        }

        existing.setFullName(normalizedFullName);
        existing.setEmail(normalizedEmail);
        if (request.active() != null) {
            existing.setActive(request.active());
        }

        return MemberResponse.from(memberRepository.save(existing));
    }

    @Transactional
    public MemberResponse updateMemberStatus(Long id, boolean active) {
        Member existing = findEntityOrThrow(id);
        existing.setActive(active);
        return MemberResponse.from(memberRepository.save(existing));
    }

    @Transactional
    public void deleteMember(Long id) {
        Member existing = findEntityOrThrow(id);
        memberRepository.delete(existing);
    }

    private String normalizeEmail(String rawEmail) {
        return rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
