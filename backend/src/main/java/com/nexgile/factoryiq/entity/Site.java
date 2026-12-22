package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: sites (generated from spec; edit freely) */
@Entity
@Table(name = "sites")
@Getter @Setter @NoArgsConstructor
public class Site extends BaseEntity implements StatusTracked {

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @NotBlank @Size(max = 30) @Column(name = "code", length = 30)
    private String code;

    @Size(max = 100) @Column(name = "city", length = 100)
    private String city;

    @Size(max = 80) @Column(name = "country", length = 80)
    private String country;

    @Column(name = "capacity_per_day")
    private Integer capacityPerDay = 0;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "ACTIVE";
}
