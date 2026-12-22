package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: shipments (generated from spec; edit freely) */
@Entity
@Table(name = "shipments")
@Getter @Setter @NoArgsConstructor
public class Shipment extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "shipment_no", length = 40)
    private String shipmentNo;

    @Column(name = "project_id")
    private Long projectId;

    @Size(max = 20) @Column(name = "direction", length = 20)
    private String direction = "OUTBOUND";

    @Size(max = 80) @Column(name = "carrier", length = 80)
    private String carrier;

    @Size(max = 80) @Column(name = "tracking_no", length = 80)
    private String trackingNo;

    @Size(max = 120) @Column(name = "origin", length = 120)
    private String origin;

    @Size(max = 120) @Column(name = "destination", length = 120)
    private String destination;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "IN_TRANSIT";

    @Size(max = 30) @Column(name = "customs_status", length = 30)
    private String customsStatus = "NOT_REQUIRED";

    @Column(name = "eta")
    private LocalDate eta;

    @Column(name = "shipped_date")
    private LocalDate shippedDate;

    @Column(name = "delivered_date")
    private LocalDate deliveredDate;

    @Size(max = 300) @Column(name = "exception_note", length = 300)
    private String exceptionNote;
}
