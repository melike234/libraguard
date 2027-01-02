package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.dto.MemberRequest;
import com.libraguard.dto.MemberResponse;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Member;
import com.libraguard.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    // Test: Üye e-postasının küçük harfe çevrilip durumunun varsayılan aktif yapıldığını test eder.
    @Test
    void createMember_normalizesEmailAndDefaultsActiveToTrue() {
        MemberRequest req = new MemberRequest("  Selin Kaya  ", "  Selin.Kaya@Example.COM ", null);

        when(memberRepository.existsByEmailIgnoreCase("selin.kaya@example.com")).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> {
            Member saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        MemberResponse res = memberService.createMember(req);

        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.fullName()).isEqualTo("Selin Kaya");
        assertThat(res.email()).isEqualTo("selin.kaya@example.com");
        assertThat(res.active()).isTrue();
    }

    // Test: Yeni üye pasif işaretlenerek oluşturulursa pasif kaydedildiğini test eder.
    @Test
    void createMember_respectsExplicitInactiveFlag() {
        MemberRequest req = new MemberRequest("Burak Demir", "burak@example.com", false);

        when(memberRepository.existsByEmailIgnoreCase("burak@example.com")).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        MemberResponse res = memberService.createMember(req);

        assertThat(res.active()).isFalse();
    }

    // Test: Aynı e-posta ile ikinci üyenin kaydedilemediğini test eder.
    @Test
    void createMember_rejectsDuplicateEmail() {
        MemberRequest req = new MemberRequest("Ali Yilmaz", "ali@example.com", true);
        when(memberRepository.existsByEmailIgnoreCase("ali@example.com")).thenReturn(true);

        assertThatThrownBy(() -> memberService.createMember(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    // Test: Aynı ad soyad ile ikinci üyenin kaydedilemediğini test eder.
    @Test
    void createMember_rejectsDuplicateFullName() {
        MemberRequest req = new MemberRequest("  Ayse Yilmaz  ", "farkli@example.com", true);
        when(memberRepository.existsByEmailIgnoreCase("farkli@example.com")).thenReturn(false);
        when(memberRepository.existsByFullNameIgnoreCase("Ayse Yilmaz")).thenReturn(true);

        assertThatThrownBy(() -> memberService.createMember(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Ayse Yilmaz");
    }

    // Test: Olmayan üye ID'si sorulduğunda hata fırlatıldığını test eder.
    @Test
    void getMemberById_throwsWhenNotFound() {
        when(memberRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.getMemberById(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // Test: Üye bilgileri güncellenirken durum boşsa mevcut durumun korunduğunu test eder.
    @Test
    void updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull() {
        Member existing = new Member("Eski Ad", "eski@example.com", false);
        existing.setId(2L);

        MemberRequest update = new MemberRequest("Yeni Ad", "YENI@example.com", null);
        when(memberRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(memberRepository.existsByEmailIgnoreCaseAndIdNot("yeni@example.com", 2L)).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        MemberResponse res = memberService.updateMember(2L, update);

        assertThat(res.fullName()).isEqualTo("Yeni Ad");
        assertThat(res.email()).isEqualTo("yeni@example.com");
        assertThat(res.active()).isFalse();
    }

    // Test: Başka üyede kullanılan e-postanın güncellemede reddedildiğini test eder.
    @Test
    void updateMember_rejectsEmailUsedByAnotherMember() {
        Member existing = new Member("Elif Aydin", "elif@example.com", true);
        existing.setId(3L);

        MemberRequest update = new MemberRequest("Elif Aydin", "diger@example.com", true);
        when(memberRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(memberRepository.existsByEmailIgnoreCaseAndIdNot("diger@example.com", 3L)).thenReturn(true);

        assertThatThrownBy(() -> memberService.updateMember(3L, update))
                .isInstanceOf(DuplicateResourceException.class);
    }

    // Test: Üyenin aktif/pasif durumunun değiştirilebildiğini test eder.
    @Test
    void updateMemberStatus_togglesActiveState() {
        Member existing = new Member("Mert Can", "mert@example.com", true);
        existing.setId(4L);

        when(memberRepository.findById(4L)).thenReturn(Optional.of(existing));
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        MemberResponse deactivated = memberService.updateMemberStatus(4L, false);
        assertThat(deactivated.active()).isFalse();

        MemberResponse reactivated = memberService.updateMemberStatus(4L, true);
        assertThat(reactivated.active()).isTrue();
    }

    // Test: Mevcut üye kaydının silinebildiğini test eder.
    @Test
    void deleteMember_deletesExistingRecord() {
        Member existing = new Member("Deniz Acar", "deniz@example.com", true);
        existing.setId(5L);

        when(memberRepository.findById(5L)).thenReturn(Optional.of(existing));

        memberService.deleteMember(5L);

        verify(memberRepository).delete(existing);
    }
}
