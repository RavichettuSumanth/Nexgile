package com.nexgile.factoryiq.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: users (generated from spec; edit freely) */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class User extends BaseEntity {

    @NotBlank @Size(max = 60) @Column(name = "username", length = 60)
    private String username;

    @NotBlank @Size(max = 150) @Column(name = "email", length = 150)
    private String email;

    @NotBlank @Size(max = 255) @JsonIgnore @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @NotBlank @Size(max = 150) @Column(name = "full_name", length = 150)
    private String fullName;

    @NotNull @Column(name = "role_id")
    private Long roleId;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "site_id")
    private Long siteId;

    @Column(name = "active")
    private Boolean active = true;
}
