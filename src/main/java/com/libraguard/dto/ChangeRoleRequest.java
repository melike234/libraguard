package com.libraguard.dto;

import com.libraguard.model.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
        @NotNull(message = "Rol seçimi zorunludur")
        Role role
) {
}
