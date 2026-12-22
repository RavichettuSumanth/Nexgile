package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: audits (generated from spec; edit freely) */
@Entity
@Table(name = "audits")
@Getter @Setter @NoArgsConstructor
public class Audit extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "site_id")
    private Long siteId;

    @NotBlank @Size(max = 200) @Column(name = "name", length = 200)
    private String name;

    @Size(max = 30) @Column(name = "kind", length = 30)
    private String kind = "INTERNAL";

    @Column(name = "audit_date")
    private LocalDate auditDate;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "SCHEDULED";

    @Column(name = "checklist", length = 8000)
    private String checklist;

    @Column(name = "notes", length = 8000)
    private String notes;
}
