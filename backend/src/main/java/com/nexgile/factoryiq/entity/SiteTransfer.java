package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: site_transfers (generated from spec; edit freely) */
@Entity
@Table(name = "site_transfers")
@Getter @Setter @NoArgsConstructor
public class SiteTransfer extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "work_order_id")
    private Long workOrderId;

    @Column(name = "from_site_id")
    private Long fromSiteId;

    @Column(name = "to_site_id")
    private Long toSiteId;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "PLANNED";

    @Size(max = 300) @Column(name = "note", length = 300)
    private String note;
}
