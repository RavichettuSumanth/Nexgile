package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: operations (generated from spec; edit freely) */
@Entity
@Table(name = "operations")
@Getter @Setter @NoArgsConstructor
public class Operation extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "work_order_id")
    private Long workOrderId;

    @NotBlank @Size(max = 120) @Column(name = "name", length = 120)
    private String name;

    @Size(max = 60) @Column(name = "station", length = 60)
    private String station;

    @Column(name = "sequence_no")
    private Integer sequenceNo = 1;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "PENDING";

    @Column(name = "progress")
    private Integer progress = 0;

    @Column(name = "cycle_time_sec")
    private Integer cycleTimeSec;

    @Column(name = "bottleneck")
    private Boolean bottleneck = false;
}
