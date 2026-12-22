package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: status_history (generated from spec; edit freely) */
@Entity
@Table(name = "status_history")
@Getter @Setter @NoArgsConstructor
public class StatusHistory extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 60) @Column(name = "entity_type", length = 60)
    private String entityType;

    @NotNull @Column(name = "entity_id")
    private Long entityId;

    @Size(max = 60) @Column(name = "old_status", length = 60)
    private String oldStatus;

    @Size(max = 60) @Column(name = "new_status", length = 60)
    private String newStatus;

    @Size(max = 300) @Column(name = "note", length = 300)
    private String note;

    @Size(max = 120) @Column(name = "changed_by", length = 120)
    private String changedBy;
}
