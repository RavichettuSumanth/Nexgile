package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: approvals (generated from spec; edit freely) */
@Entity
@Table(name = "approvals")
@Getter @Setter @NoArgsConstructor
public class Approval extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 60) @Column(name = "entity_type", length = 60)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Size(max = 120) @Column(name = "requested_by", length = 120)
    private String requestedBy;

    @Size(max = 40) @Column(name = "approver_role", length = 40)
    private String approverRole;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "PENDING";

    @Size(max = 300) @Column(name = "decision_note", length = 300)
    private String decisionNote;

    @Size(max = 120) @Column(name = "decided_by", length = 120)
    private String decidedBy;

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;
}
