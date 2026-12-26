package com.libraguard.controller;

import com.libraguard.model.AppUser;
import com.libraguard.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(assignableTypes = {WebController.class, ExtendedWebController.class})
public class GlobalModelAttributes {

    private final AppUserRepository userRepository;

    public GlobalModelAttributes(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute
    public void addUserAttributes(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return;
        }
        String username = auth.getName();
        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .findFirst()
                .orElse("");

        String fullName = userRepository.findByUsernameIgnoreCase(username)
                .map(AppUser::getFullName)
                .orElse(username);

        String roleLabel = switch (role) {
            case "ADMIN" -> "Yönetici";
            case "LIBRARIAN" -> "Kütüphaneci";
            case "MEMBER" -> "Üye";
            default -> role;
        };

        String initial = fullName.isBlank() ? "?" : fullName.substring(0, 1).toUpperCase();

        model.addAttribute("currentUser", username);
        model.addAttribute("currentFullName", fullName);
        model.addAttribute("currentRole", role);
        model.addAttribute("currentRoleLabel", roleLabel);
        model.addAttribute("currentInitial", initial);
    }
}
