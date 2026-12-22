package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: milestones (generated from spec; edit freely) */
@Entity
@Table(name = "milestones")
@Getter @Setter @NoArgsConstructor
public class Milestone extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @Column(name = "planned_start")
    private LocalDate plannedStart;

    @Column(name = "planned_end")
    private LocalDate plannedEnd;

    @Column(name = "actual_start")
    private LocalDate actualStart;

    @Column(name = "actual_end")
    private LocalDate actualEnd;

    @Column(name = "progress")
    private Integer progress = 0;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "PLANNED";

    @Column(name = "depends_on_id")
    private Long dependsOnId;

    @Column(name = "critical")
    private Boolean critical = false;

    @Size(max = 300) @Column(name = "delay_reason", length = 300)
    private String delayReason;
}
