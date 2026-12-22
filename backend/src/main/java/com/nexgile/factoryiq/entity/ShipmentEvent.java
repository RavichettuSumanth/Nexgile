package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: shipment_events (generated from spec; edit freely) */
@Entity
@Table(name = "shipment_events")
@Getter @Setter @NoArgsConstructor
public class ShipmentEvent extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "shipment_id")
    private Long shipmentId;

    @NotBlank @Size(max = 150) @Column(name = "event_name", length = 150)
    private String eventName;

    @Size(max = 120) @Column(name = "location", length = 120)
    private String location;

    @Column(name = "event_time")
    private LocalDateTime eventTime;
}
