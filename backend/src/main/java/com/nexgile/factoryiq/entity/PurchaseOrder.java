package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: purchase_orders (generated from spec; edit freely) */
@Entity
@Table(name = "purchase_orders")
@Getter @Setter @NoArgsConstructor
public class PurchaseOrder extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "po_number", length = 40)
    private String poNumber;

    @NotNull @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "project_id")
    private Long projectId;

    @Size(max = 60) @Column(name = "part_number", length = 60)
    private String partNumber;

    @Column(name = "qty")
    private Integer qty = 0;

    @Column(name = "unit_price", precision = 14, scale = 2)
    private BigDecimal unitPrice;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "promised_date")
    private LocalDate promisedDate;

    @Column(name = "received_date")
    private LocalDate receivedDate;

    @Size(max = 30) @Column(name = "incoming_inspection", length = 30)
    private String incomingInspection = "PENDING";

    @Column(name = "lead_time_days")
    private Integer leadTimeDays;
}
