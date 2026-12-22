package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.*;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Logged in", auth.login(req));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResponse.ok("Registered", auth.register(req));
    }

    @GetMapping("/me")
    public ApiResponse<AuthResponse> me(@AuthenticationPrincipal AppUser user) {
        if (user == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in");
        return ApiResponse.ok(auth.me(user));
    }
}
