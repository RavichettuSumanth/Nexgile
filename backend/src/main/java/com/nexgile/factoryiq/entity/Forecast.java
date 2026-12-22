package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: forecasts (generated from spec; edit freely) */
@Entity
@Table(name = "forecasts")
@Getter @Setter @NoArgsConstructor
public class Forecast extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 60) @Column(name = "part_number", length = 60)
    private String partNumber;

    @NotBlank @Size(max = 20) @Column(name = "forecast_period", length = 20)
    private String forecastPeriod;

    @Column(name = "forecast_qty")
    private Integer forecastQty = 0;

    @Column(name = "mrp_qty")
    private Integer mrpQty = 0;

    @Column(name = "committed_qty")
    private Integer committedQty = 0;

    @Column(name = "actual_qty")
    private Integer actualQty;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "SUBMITTED";

    @Size(max = 120) @Column(name = "uploaded_by", length = 120)
    private String uploadedBy;
}
