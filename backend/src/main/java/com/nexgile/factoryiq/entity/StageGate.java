package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: stage_gates (generated from spec; edit freely) */
@Entity
@Table(name = "stage_gates")
@Getter @Setter @NoArgsConstructor
public class StageGate extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 120) @Column(name = "gate_name", length = 120)
    private String gateName;

    @Size(max = 40) @Column(name = "gate_type", length = 40)
    private String gateType = "DESIGN_REVIEW";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "PENDING";

    @Size(max = 120) @Column(name = "approver", length = 120)
    private String approver;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "iteration")
    private Integer iteration = 1;

    @Column(name = "notes", length = 8000)
    private String notes;
}
