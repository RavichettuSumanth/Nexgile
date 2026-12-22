package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: saved_views (generated from spec; edit freely) */
@Entity
@Table(name = "saved_views")
@Getter @Setter @NoArgsConstructor
public class SavedView extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;

    @NotBlank @Size(max = 120) @Column(name = "name", length = 120)
    private String name;

    @NotBlank @Size(max = 60) @Column(name = "scope_name", length = 60)
    private String scopeName;

    @Column(name = "filters_json", length = 8000)
    private String filtersJson;
}
