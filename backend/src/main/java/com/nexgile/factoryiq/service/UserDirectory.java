package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.Role;
import com.nexgile.factoryiq.entity.User;
import com.nexgile.factoryiq.repository.RoleRepository;
import com.nexgile.factoryiq.repository.UserRepository;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.stereotype.Service;

/** Turns a user id into the AppUser principal used everywhere (null when unknown or deactivated). */
@Service
public class UserDirectory {
    private final UserRepository users;
    private final RoleRepository roles;

    public UserDirectory(UserRepository users, RoleRepository roles) {
        this.users = users;
        this.roles = roles;
    }

    public AppUser load(Long id) {
        return users.findById(id).filter(u -> Boolean.TRUE.equals(u.getActive())).map(this::toAppUser).orElse(null);
    }

    public AppUser toAppUser(User u) {
        Role r = roles.findById(u.getRoleId()).orElseThrow();
        return new AppUser(u.getId(), u.getUsername(), u.getFullName(), r.getCode(), r.getName(),
                Boolean.TRUE.equals(r.getInternal()), u.getCustomerId(), u.getSiteId());
    }
}
