package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: capas (generated from spec; edit freely) */
@Entity
@Table(name = "capas")
@Getter @Setter @NoArgsConstructor
public class Capa extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "capa_number", length = 40)
    private String capaNumber;

    @Column(name = "ncr_id")
    private Long ncrId;

    @Size(max = 30) @Column(name = "kind", length = 30)
    private String kind = "CORRECTIVE";

    @Column(name = "action_plan", length = 8000)
    private String actionPlan;

    @Size(max = 120) @Column(name = "owner_name", length = 120)
    private String ownerName;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Column(name = "effectiveness_verified")
    private Boolean effectivenessVerified = false;

    @Column(name = "effectiveness_notes", length = 8000)
    private String effectivenessNotes;
}
