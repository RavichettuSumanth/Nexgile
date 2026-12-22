package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: repair_cases (generated from spec; edit freely) */
@Entity
@Table(name = "repair_cases")
@Getter @Setter @NoArgsConstructor
public class RepairCase extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "rma_id")
    private Long rmaId;

    @Column(name = "diagnostics", length = 8000)
    private String diagnostics;

    @Column(name = "quote_amount", precision = 14, scale = 2)
    private BigDecimal quoteAmount;

    @Size(max = 30) @Column(name = "quote_status", length = 30)
    private String quoteStatus = "NONE";

    @Column(name = "repair_actions", length = 8000)
    private String repairActions;

    @Size(max = 60) @Column(name = "final_test_result", length = 60)
    private String finalTestResult;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Size(max = 80) @Column(name = "outbound_tracking", length = 80)
    private String outboundTracking;
}
