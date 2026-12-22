package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: spc_measurements (generated from spec; edit freely) */
@Entity
@Table(name = "spc_measurements")
@Getter @Setter @NoArgsConstructor
public class SpcMeasurement extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 120) @Column(name = "characteristic", length = 120)
    private String characteristic;

    @Column(name = "subgroup_no")
    private Integer subgroupNo = 1;

    @NotNull @Column(name = "measured_value", precision = 14, scale = 4)
    private BigDecimal measuredValue;

    @Column(name = "usl", precision = 14, scale = 4)
    private BigDecimal usl;

    @Column(name = "lsl", precision = 14, scale = 4)
    private BigDecimal lsl;

    @Column(name = "measured_at")
    private LocalDateTime measuredAt;
}
