package com.nexgile.factoryiq.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.service.UserDirectory;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 1. Reads the Bearer token and loads the user.
 * 2. Enforces module access (RoleAccess) so a role can never reach an API its sidebar hides.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserDirectory users;
    private final ObjectMapper mapper;

    public JwtAuthFilter(JwtService jwt, UserDirectory users, ObjectMapper mapper) {
        this.jwt = jwt;
        this.users = users;
        this.mapper = mapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Long id = jwt.parseUserId(header.substring(7));
            AppUser user = id == null ? null : users.load(id);
            if (user != null) {
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                        user, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.roleCode()))));
                if (!allowed(req, user)) {
                    res.setStatus(403);
                    res.setContentType("application/json");
                    mapper.writeValue(res.getOutputStream(), ApiResponse.error("Your role is not allowed to do this", null));
                    return;
                }
            }
        }
        chain.doFilter(req, res);
    }

    private boolean allowed(HttpServletRequest req, AppUser user) {
        String[] parts = req.getRequestURI().split("/");   // "", "api", "<segment>", ...
        if (parts.length < 3 || !"api".equals(parts[1])) return true;
        String segment = parts[2];
        if (segment.equals("auth")) return true;
        if (!RoleAccess.canOpen(user, segment)) return false;
        String m = req.getMethod();
        boolean write = m.equals("POST") || m.equals("PUT") || m.equals("PATCH") || m.equals("DELETE");
        // POST on search-style endpoints is not used; reading is always allowed once the module is open
        return !write || RoleAccess.canWrite(user, segment, m);
    }
}
