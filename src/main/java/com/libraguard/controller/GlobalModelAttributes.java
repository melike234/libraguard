package com.libraguard.controller;

import com.libraguard.model.AppUser;
import com.libraguard.model.FeedbackStatus;
import com.libraguard.repository.AppUserRepository;
import com.libraguard.repository.FeedbackRepository;
import com.libraguard.repository.MemberRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice(assignableTypes = {WebController.class, ExtendedWebController.class})
public class GlobalModelAttributes {

    public static final String ACTIVATION_CATEGORY = "Üyelik Aktivasyonu";

    private final AppUserRepository userRepository;
    private final MemberRepository memberRepository;
    private final FeedbackRepository feedbackRepository;

    public GlobalModelAttributes(
            AppUserRepository userRepository,
            MemberRepository memberRepository,
            FeedbackRepository feedbackRepository
    ) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.feedbackRepository = feedbackRepository;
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

        Optional<AppUser> appUserOpt = userRepository.findByUsernameIgnoreCase(username);
        String fullName = appUserOpt.map(AppUser::getFullName).orElse(username);

        String roleLabel = switch (role) {
            case "ADMIN" -> "Yönetici";
            case "LIBRARIAN" -> "Kütüphaneci";
            case "MEMBER" -> "Üye";
            default -> role;
        };

        String initial = fullName.isBlank() ? "?" : fullName.substring(0, 1).toUpperCase();

        boolean isPassive = false;
        boolean hasPendingActivation = false;
        if ("MEMBER".equals(role) && appUserOpt.isPresent()) {
            String email = appUserOpt.get().getEmail();
            isPassive = memberRepository.findByEmailIgnoreCase(email)
                    .map(m -> !m.isActive())
                    .orElse(false);
            if (isPassive) {
                hasPendingActivation = feedbackRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email).stream()
                        .anyMatch(f -> ACTIVATION_CATEGORY.equals(f.getCategory())
                                && f.getStatus() != FeedbackStatus.RESOLVED);
            }
        }

        model.addAttribute("currentUser", username);
        model.addAttribute("currentFullName", fullName);
        model.addAttribute("currentRole", role);
        model.addAttribute("currentRoleLabel", roleLabel);
        model.addAttribute("currentInitial", initial);
        model.addAttribute("currentMemberPassive", isPassive);
        model.addAttribute("hasPendingActivationRequest", hasPendingActivation);
    }
}
