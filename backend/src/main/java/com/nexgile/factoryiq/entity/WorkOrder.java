package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: work_orders (generated from spec; edit freely) */
@Entity
@Table(name = "work_orders")
@Getter @Setter @NoArgsConstructor
public class WorkOrder extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "wo_number", length = 40)
    private String woNumber;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "site_id")
    private Long siteId;

    @Size(max = 150) @Column(name = "product", length = 150)
    private String product;

    @Column(name = "qty_planned")
    private Integer qtyPlanned = 0;

    @Column(name = "qty_completed")
    private Integer qtyCompleted = 0;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "PLANNED";

    @Size(max = 60) @Column(name = "line_name", length = 60)
    private String lineName;

    @Size(max = 30) @Column(name = "shift_name", length = 30)
    private String shiftName;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "throughput_per_hr", precision = 14, scale = 2)
    private BigDecimal throughputPerHr;

    @Column(name = "cycle_time_sec")
    private Integer cycleTimeSec;

    @Column(name = "bottleneck")
    private Boolean bottleneck = false;
}
