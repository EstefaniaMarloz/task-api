package com.estefania.taskapi.dto.request;

import com.estefania.taskapi.enums.Role;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(
        @NotNull(message = "Role is required")
        Role role
) {}
