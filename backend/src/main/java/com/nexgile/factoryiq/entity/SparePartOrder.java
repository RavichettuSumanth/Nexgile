package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: spare_part_orders (generated from spec; edit freely) */
@Entity
@Table(name = "spare_part_orders")
@Getter @Setter @NoArgsConstructor
public class SparePartOrder extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "order_number", length = 40)
    private String orderNumber;

    @NotNull @Column(name = "spare_part_id")
    private Long sparePartId;

    @Column(name = "qty")
    private Integer qty = 1;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "ORDERED";

    @Size(max = 80) @Column(name = "tracking_no", length = 80)
    private String trackingNo;

    @Column(name = "ordered_date")
    private LocalDate orderedDate;
}
