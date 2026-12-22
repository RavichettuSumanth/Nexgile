package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: roles (generated from spec; edit freely) */
@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor
public class Role extends BaseEntity {

    @NotBlank @Size(max = 40) @Column(name = "code", length = 40)
    private String code;

    @NotBlank @Size(max = 120) @Column(name = "name", length = 120)
    private String name;

    @Column(name = "internal")
    private Boolean internal = false;

    @Size(max = 500) @Column(name = "description", length = 500)
    private String description;
}
