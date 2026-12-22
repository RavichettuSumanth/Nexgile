package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.dto.AuthResponse;
import com.nexgile.factoryiq.dto.LoginRequest;
import com.nexgile.factoryiq.dto.RegisterRequest;
import com.nexgile.factoryiq.entity.CustomerAccount;
import com.nexgile.factoryiq.entity.Role;
import com.nexgile.factoryiq.entity.User;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.mapper.UserMapper;
import com.nexgile.factoryiq.repository.CustomerAccountRepository;
import com.nexgile.factoryiq.repository.RoleRepository;
import com.nexgile.factoryiq.repository.UserRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.security.JwtService;
import com.nexgile.factoryiq.security.RoleAccess;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final CustomerAccountRepository customers;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final UserMapper mapper;
    private final UserDirectory directory;

    public AuthService(UserRepository users, RoleRepository roles, CustomerAccountRepository customers,
                       PasswordEncoder encoder, JwtService jwt, UserMapper mapper, UserDirectory directory) {
        this.users = users;
        this.roles = roles;
        this.customers = customers;
        this.encoder = encoder;
        this.jwt = jwt;
        this.mapper = mapper;
        this.directory = directory;
    }

    public AuthResponse login(LoginRequest req) {
        User u = users.findByUsernameOrEmail(req.username(), req.username())
                .filter(x -> encoder.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if (!Boolean.TRUE.equals(u.getActive())) throw new ApiException(HttpStatus.UNAUTHORIZED, "This account is disabled");
        return response(u);
    }

    public AuthResponse register(RegisterRequest req) {
        CustomerAccount customer = customers.findByCode(req.customerCode().trim())
                .orElseThrow(() -> ApiException.badRequest("Unknown customer code"));
        if (users.existsByUsername(req.username())) throw ApiException.conflict("Username is already taken");
        if (users.existsByEmail(req.email())) throw ApiException.conflict("Email is already registered");
        Role role = roles.findByCode("CUSTOMER").orElseThrow();
        User u = new User();
        u.setUsername(req.username());
        u.setEmail(req.email());
        u.setFullName(req.fullName());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRoleId(role.getId());
        u.setCustomerId(customer.getId());
        u.setActive(true);
        return response(users.save(u));
    }

    public AuthResponse me(AppUser current) {
        return response(users.findById(current.id()).orElseThrow());
    }

    private AuthResponse response(User u) {
        AppUser app = directory.toAppUser(u);
        return new AuthResponse(jwt.create(u.getId(), u.getUsername()), mapper.toDto(u),
                RoleAccess.modulesFor(app.roleCode()), app.internal());
    }
}
