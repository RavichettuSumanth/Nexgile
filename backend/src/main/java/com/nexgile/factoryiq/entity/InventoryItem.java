package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: inventory_items (generated from spec; edit freely) */
@Entity
@Table(name = "inventory_items")
@Getter @Setter @NoArgsConstructor
public class InventoryItem extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 60) @Column(name = "part_number", length = 60)
    private String partNumber;

    @Size(max = 200) @Column(name = "description", length = 200)
    private String description;

    @Column(name = "site_id")
    private Long siteId;

    @Size(max = 40) @Column(name = "bin_location", length = 40)
    private String binLocation;

    @Size(max = 60) @Column(name = "lot_number", length = 60)
    private String lotNumber;

    @Column(name = "on_hand")
    private Integer onHand = 0;

    @Column(name = "allocated")
    private Integer allocated = 0;

    @Column(name = "consignment_qty")
    private Integer consignmentQty = 0;

    @Column(name = "min_qty")
    private Integer minQty = 0;

    @Column(name = "max_qty")
    private Integer maxQty = 0;

    @Size(max = 30) @Column(name = "lifecycle", length = 30)
    private String lifecycle = "ACTIVE";

    @Size(max = 60) @Column(name = "alternate_part", length = 60)
    private String alternatePart;

    @Column(name = "last_time_buy_qty")
    private Integer lastTimeBuyQty;

    @Size(max = 100) @Column(name = "redesign_status", length = 100)
    private String redesignStatus;
}
