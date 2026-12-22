package com.nexgile.factoryiq.dto;

import java.time.LocalDateTime;

public record UserDto(Long id, String username, String email, String fullName, Long roleId, String roleCode,
                      String roleName, boolean internal, Long customerId, String customerName, Long siteId,
                      boolean active, LocalDateTime createdAt) {
}
