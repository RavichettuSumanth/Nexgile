package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.dto.PageResult;
import com.nexgile.factoryiq.dto.UserDto;
import com.nexgile.factoryiq.dto.UserRequest;
import com.nexgile.factoryiq.entity.Role;
import com.nexgile.factoryiq.entity.User;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.mapper.UserMapper;
import com.nexgile.factoryiq.repository.RoleRepository;
import com.nexgile.factoryiq.repository.UserRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.Specs;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** User management (admin only - enforced by RoleAccess: the "users" module). */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final UserMapper mapper;

    public UserController(UserRepository users, RoleRepository roles, PasswordEncoder encoder, UserMapper mapper) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.mapper = mapper;
    }

    @GetMapping
    public ApiResponse<PageResult<UserDto>> list(@RequestParam Map<String, String> params,
                                                 @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                                                 @AuthenticationPrincipal AppUser me) {
        return ApiResponse.ok(PageResult.of(users.findAll(Specs.build(User.class, me, params.get("q"), params), pageable).map(mapper::toDto)));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDto> get(@PathVariable Long id) {
        return ApiResponse.ok(mapper.toDto(users.findById(id).orElseThrow(() -> ApiException.notFound("User"))));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ApiResponse<UserDto> create(@Valid @RequestBody UserRequest req) {
        if (req.password() == null || req.password().isBlank()) throw ApiException.badRequest("Password is required");
        if (users.existsByUsername(req.username())) throw ApiException.conflict("Username is already taken");
        if (users.existsByEmail(req.email())) throw ApiException.conflict("Email is already registered");
        User u = new User();
        apply(u, req);
        u.setPasswordHash(encoder.encode(req.password()));
        return ApiResponse.ok("User created", mapper.toDto(users.save(u)));
    }

    @PutMapping("/{id}")
    @Transactional
    public ApiResponse<UserDto> update(@PathVariable Long id, @Valid @RequestBody UserRequest req) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User"));
        users.findByUsernameOrEmail(req.username(), req.email()).filter(o -> !o.getId().equals(id))
                .ifPresent(o -> { throw ApiException.conflict("Username or email is used by another user"); });
        apply(u, req);
        if (req.password() != null && !req.password().isBlank()) u.setPasswordHash(encoder.encode(req.password()));
        return ApiResponse.ok("User updated", mapper.toDto(users.save(u)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AppUser me) {
        if (me.id().equals(id)) throw ApiException.badRequest("You cannot delete your own account");
        users.delete(users.findById(id).orElseThrow(() -> ApiException.notFound("User")));
        return ApiResponse.ok("User deleted", null);
    }

    private void apply(User u, UserRequest req) {
        Role role = roles.findById(req.roleId()).orElseThrow(() -> ApiException.badRequest("Unknown role"));
        if (!Boolean.TRUE.equals(role.getInternal()) && req.customerId() == null)
            throw ApiException.badRequest("External roles must be linked to a customer account");
        u.setUsername(req.username());
        u.setEmail(req.email());
        u.setFullName(req.fullName());
        u.setRoleId(role.getId());
        u.setCustomerId(Boolean.TRUE.equals(role.getInternal()) ? null : req.customerId());
        u.setSiteId(req.siteId());
        u.setActive(req.active() == null || req.active());
    }
}
