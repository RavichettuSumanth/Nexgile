package com.nexgile.factoryiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DecisionRequest(@NotBlank @Pattern(regexp = "APPROVED|REJECTED") String decision, String note) {
}
