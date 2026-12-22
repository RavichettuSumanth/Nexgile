package com.nexgile.factoryiq.repository;

import com.nexgile.factoryiq.entity.Role;

import java.util.Optional;

public interface RoleRepository extends BaseRepository<Role> {
    Optional<Role> findByCode(String code);
}
