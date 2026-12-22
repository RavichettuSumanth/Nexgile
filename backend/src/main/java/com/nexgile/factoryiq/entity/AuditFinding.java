package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: audit_findings (generated from spec; edit freely) */
@Entity
@Table(name = "audit_findings")
@Getter @Setter @NoArgsConstructor
public class AuditFinding extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "audit_id")
    private Long auditId;

    @NotBlank @Column(name = "description", length = 8000)
    private String description;

    @Size(max = 20) @Column(name = "severity", length = 20)
    private String severity = "MINOR";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Column(name = "closed_date")
    private LocalDate closedDate;
}
