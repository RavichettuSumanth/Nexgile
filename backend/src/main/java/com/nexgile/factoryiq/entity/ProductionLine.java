package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: production_lines (generated from spec; edit freely) */
@Entity
@Table(name = "production_lines")
@Getter @Setter @NoArgsConstructor
public class ProductionLine extends BaseEntity implements StatusTracked {

    @NotNull @Column(name = "site_id")
    private Long siteId;

    @NotBlank @Size(max = 60) @Column(name = "name", length = 60)
    private String name;

    @Column(name = "capacity_per_shift")
    private Integer capacityPerShift = 0;

    @Column(name = "utilization")
    private Integer utilization = 0;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "RUNNING";

    @Size(max = 300) @Column(name = "constraint_note", length = 300)
    private String constraintNote;

    @Column(name = "last_changeover_mins")
    private Integer lastChangeoverMins = 0;
}
