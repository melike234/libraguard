package com.libraguard.controller;

import com.libraguard.dto.ChangeRoleRequest;
import com.libraguard.dto.UserResponse;
import com.libraguard.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@Tag(name = "Admin Users", description = "Yalnizca ADMIN rolune acik kullanici ve rol yonetimi")
public class AdminUserController {

    private final AuthService authService;

    public AdminUserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    @Operation(summary = "Tum kullanicilari listele")
    public List<UserResponse> listUsers() {
        return authService.listUsers();
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Kullanicinin rolunu degistir (ADMIN / LIBRARIAN / MEMBER)")
    public UserResponse changeRole(@PathVariable Long id, @Valid @RequestBody ChangeRoleRequest request) {
        return authService.changeRole(id, request.role());
    }
}
