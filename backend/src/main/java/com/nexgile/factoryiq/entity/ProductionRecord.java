package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: production_records (generated from spec; edit freely) */
@Entity
@Table(name = "production_records")
@Getter @Setter @NoArgsConstructor
public class ProductionRecord extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "site_id")
    private Long siteId;

    @Column(name = "work_order_id")
    private Long workOrderId;

    @NotNull @Column(name = "record_date")
    private LocalDate recordDate;

    @Size(max = 30) @Column(name = "shift_name", length = 30)
    private String shiftName;

    @Size(max = 60) @Column(name = "line_name", length = 60)
    private String lineName;

    @Column(name = "planned_output")
    private Integer plannedOutput = 0;

    @Column(name = "actual_output")
    private Integer actualOutput = 0;

    @Column(name = "good_units")
    private Integer goodUnits = 0;

    @Column(name = "rework_units")
    private Integer reworkUnits = 0;

    @Column(name = "wip")
    private Integer wip = 0;
}
