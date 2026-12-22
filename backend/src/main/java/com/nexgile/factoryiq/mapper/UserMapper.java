package com.nexgile.factoryiq.mapper;

import com.nexgile.factoryiq.dto.UserDto;
import com.nexgile.factoryiq.entity.CustomerAccount;
import com.nexgile.factoryiq.entity.Role;
import com.nexgile.factoryiq.entity.User;
import com.nexgile.factoryiq.repository.CustomerAccountRepository;
import com.nexgile.factoryiq.repository.RoleRepository;
import org.springframework.stereotype.Component;

/** Entity -> DTO. The password hash never leaves the server. */
@Component
public class UserMapper {
    private final RoleRepository roles;
    private final CustomerAccountRepository customers;

    public UserMapper(RoleRepository roles, CustomerAccountRepository customers) {
        this.roles = roles;
        this.customers = customers;
    }

    public UserDto toDto(User u) {
        Role r = roles.findById(u.getRoleId()).orElse(null);
        String customerName = u.getCustomerId() == null ? null
                : customers.findById(u.getCustomerId()).map(CustomerAccount::getName).orElse(null);
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getRoleId(),
                r == null ? null : r.getCode(), r == null ? null : r.getName(), r != null && Boolean.TRUE.equals(r.getInternal()),
                u.getCustomerId(), customerName, u.getSiteId(), Boolean.TRUE.equals(u.getActive()), u.getCreatedAt());
    }
}
