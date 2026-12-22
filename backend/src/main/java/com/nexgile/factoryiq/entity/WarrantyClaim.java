package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: warranty_claims (generated from spec; edit freely) */
@Entity
@Table(name = "warranty_claims")
@Getter @Setter @NoArgsConstructor
public class WarrantyClaim extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "claim_number", length = 40)
    private String claimNumber;

    @Column(name = "rma_id")
    private Long rmaId;

    @Size(max = 150) @Column(name = "product", length = 150)
    private String product;

    @Size(max = 120) @Column(name = "failure_mode", length = 120)
    private String failureMode;

    @Size(max = 30) @Column(name = "coverage", length = 30)
    private String coverage = "IN_WARRANTY";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "SUBMITTED";

    @Column(name = "amount", precision = 14, scale = 2)
    private BigDecimal amount;

    @Size(max = 120) @Column(name = "approver", length = 120)
    private String approver;
}
