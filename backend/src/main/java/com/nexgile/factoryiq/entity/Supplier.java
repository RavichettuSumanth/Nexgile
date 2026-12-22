package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: suppliers (generated from spec; edit freely) */
@Entity
@Table(name = "suppliers")
@Getter @Setter @NoArgsConstructor
public class Supplier extends BaseEntity implements StatusTracked {

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @NotBlank @Size(max = 30) @Column(name = "code", length = 30)
    private String code;

    @Size(max = 80) @Column(name = "country", length = 80)
    private String country;

    @Size(max = 150) @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @Column(name = "rating")
    private Integer rating = 0;

    @Column(name = "on_time_pct")
    private Integer onTimePct = 0;

    @Column(name = "quality_pct")
    private Integer qualityPct = 0;

    @Column(name = "avg_lead_days")
    private Integer avgLeadDays = 0;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "APPROVED";
}
