package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: boms (generated from spec; edit freely) */
@Entity
@Table(name = "boms")
@Getter @Setter @NoArgsConstructor
public class Bom extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @Size(max = 20) @Column(name = "revision", length = 20)
    private String revision = "A";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "DRAFT";
}
