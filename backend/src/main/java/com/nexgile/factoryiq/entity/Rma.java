package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: rmas (generated from spec; edit freely) */
@Entity
@Table(name = "rmas")
@Getter @Setter @NoArgsConstructor
public class Rma extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "rma_number", length = 40)
    private String rmaNumber;

    @Size(max = 80) @Column(name = "serial_number", length = 80)
    private String serialNumber;

    @Size(max = 150) @Column(name = "product", length = 150)
    private String product;

    @Size(max = 40) @Column(name = "reason_code", length = 40)
    private String reasonCode;

    @Column(name = "description", length = 8000)
    private String description;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "REQUESTED";

    @Size(max = 80) @Column(name = "inbound_tracking", length = 80)
    private String inboundTracking;

    @Size(max = 80) @Column(name = "outbound_tracking", length = 80)
    private String outboundTracking;

    @Size(max = 60) @Column(name = "label_code", length = 60)
    private String labelCode;

    @Size(max = 80) @Column(name = "triage_route", length = 80)
    private String triageRoute;

    @Size(max = 30) @Column(name = "warranty_status", length = 30)
    private String warrantyStatus;

    @Column(name = "requested_date")
    private LocalDate requestedDate;
}
