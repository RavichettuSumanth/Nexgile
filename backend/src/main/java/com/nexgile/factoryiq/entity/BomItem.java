package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: bom_items (generated from spec; edit freely) */
@Entity
@Table(name = "bom_items")
@Getter @Setter @NoArgsConstructor
public class BomItem extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "bom_id")
    private Long bomId;

    @NotBlank @Size(max = 60) @Column(name = "part_number", length = 60)
    private String partNumber;

    @Size(max = 200) @Column(name = "description", length = 200)
    private String description;

    @Column(name = "qty")
    private Integer qty = 1;

    @Size(max = 30) @Column(name = "lifecycle", length = 30)
    private String lifecycle = "ACTIVE";

    @Column(name = "available_qty")
    private Integer availableQty = 0;

    @Column(name = "supplier_id")
    private Long supplierId;
}
