package com.nexgile.factoryiq.security;

/** The logged-in user as seen by controllers (loaded fresh from the DB on every request). */
public record AppUser(Long id, String username, String fullName, String roleCode, String roleName,
                      boolean internal, Long customerId, Long siteId) {
    public boolean external() {
        return !internal;
    }

    public boolean admin() {
        return "ADMIN".equals(roleCode);
    }
}
