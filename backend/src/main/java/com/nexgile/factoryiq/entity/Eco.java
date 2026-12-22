package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: ecos (generated from spec; edit freely) */
@Entity
@Table(name = "ecos")
@Getter @Setter @NoArgsConstructor
public class Eco extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "eco_number", length = 40)
    private String ecoNumber;

    @Column(name = "project_id")
    private Long projectId;

    @Size(max = 10) @Column(name = "kind", length = 10)
    private String kind = "ECO";

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Column(name = "impact_summary", length = 8000)
    private String impactSummary;

    @Size(max = 120) @Column(name = "requested_by", length = 120)
    private String requestedBy;
}
