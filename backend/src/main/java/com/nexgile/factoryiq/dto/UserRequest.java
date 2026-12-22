package com.nexgile.factoryiq.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Admin creates a user. Password is only required on create. */
public record UserRequest(
        @NotBlank @Size(max = 60) String username,
        @NotBlank @Email String email,
        @NotBlank String fullName,
        @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotNull Long roleId,
        Long customerId,
        Long siteId,
        Boolean active) {
}
