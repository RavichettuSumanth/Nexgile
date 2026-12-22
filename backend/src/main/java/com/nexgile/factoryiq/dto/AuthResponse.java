package com.nexgile.factoryiq.dto;

import java.util.List;

/** Returned after login/register: JWT + profile + what the user may open in the UI. */
public record AuthResponse(String token, UserDto user, List<String> modules, boolean canWrite) {
}
