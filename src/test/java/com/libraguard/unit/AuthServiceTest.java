package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.dto.AuthRegisterRequest;
import com.libraguard.dto.UserResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.AppUser;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    // Test: Kayıt olan kullanıcıya MEMBER rolü verilip şifresinin BCrypt ile hash'lendiğini test eder.
    @Test
    void register_createsMemberRoleWithEncodedPassword() {
        AuthRegisterRequest req = new AuthRegisterRequest("  YeniUye  ", " Yeni Üye ", "YENI@ornek.com", "gizli123");
        when(userRepository.existsByUsernameIgnoreCase("yeniuye")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("yeni@ornek.com")).thenReturn(false);
        when(passwordEncoder.encode("gizli123")).thenReturn("$2a$hashed");
        when(userRepository.save(any(AppUser.class))).thenAnswer(inv -> {
            AppUser u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        UserResponse res = authService.register(req);

        assertThat(res.id()).isEqualTo(7L);
        assertThat(res.username()).isEqualTo("yeniuye");
        assertThat(res.email()).isEqualTo("yeni@ornek.com");
        assertThat(res.role()).isEqualTo(Role.MEMBER);
    }

    // Test: Aynı kullanıcı adıyla ikinci kez kayıt olunamadığını test eder.
    @Test
    void register_rejectsDuplicateUsername() {
        AuthRegisterRequest req = new AuthRegisterRequest("admin", "Admin", "a@b.com", "123456");
        when(userRepository.existsByUsernameIgnoreCase("admin")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    // Test: Aynı e-posta adresiyle ikinci kez kayıt olunamadığını test eder.
    @Test
    void register_rejectsDuplicateEmail() {
        AuthRegisterRequest req = new AuthRegisterRequest("ali", "Ali", "ali@b.com", "123456");
        when(userRepository.existsByUsernameIgnoreCase("ali")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("ali@b.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    // Test: Admin tarafından kullanıcının rolünün güncellendiğini test eder.
    @Test
    void changeRole_updatesUserRole() {
        AppUser user = new AppUser("ali", "Ali", "ali@b.com", "hash", Role.MEMBER);
        user.setId(5L);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse res = authService.changeRole(5L, Role.LIBRARIAN);

        assertThat(res.role()).isEqualTo(Role.LIBRARIAN);
    }

    // Test: Olmayan kullanıcının rolü değiştirilirse hata fırlatıldığını test eder.
    @Test
    void changeRole_throwsWhenUserMissing() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.changeRole(999L, Role.ADMIN))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // Test: Mevcut şifre yanlışsa şifre değişikliğinin reddedildiğini test eder.
    @Test
    void changePassword_rejectsWrongCurrentPassword() {
        AppUser user = new AppUser("ali", "Ali", "ali@b.com", "hash", Role.MEMBER);
        when(userRepository.findByUsernameIgnoreCase("ali")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("yanlis", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.changePassword("ali", "yanlis", "yeni123"))
                .isInstanceOf(BusinessRuleException.class);
    }
}
