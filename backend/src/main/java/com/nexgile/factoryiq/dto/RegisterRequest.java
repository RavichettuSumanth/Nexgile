package com.nexgile.factoryiq.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Self registration for customer users. The customer code ties the user to a customer account. */
public record RegisterRequest(
        @NotBlank String fullName,
        @NotBlank @Size(min = 3, max = 60) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotBlank String customerCode) {
}
