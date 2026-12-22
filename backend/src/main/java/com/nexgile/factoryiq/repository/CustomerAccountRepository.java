package com.nexgile.factoryiq.repository;

import com.nexgile.factoryiq.entity.CustomerAccount;

import java.util.Optional;

public interface CustomerAccountRepository extends BaseRepository<CustomerAccount> {
    Optional<CustomerAccount> findByCode(String code);
}
