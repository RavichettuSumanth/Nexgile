package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: programs (generated from spec; edit freely) */
@Entity
@Table(name = "programs")
@Getter @Setter @NoArgsConstructor
public class Program extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @NotBlank @Size(max = 30) @Column(name = "code", length = 30)
    private String code;

    @Size(max = 120) @Column(name = "owner_name", length = 120)
    private String ownerName;

    @Size(max = 30) @Column(name = "stage", length = 30)
    private String stage = "NPI";

    @Size(max = 20) @Column(name = "health", length = 20)
    private String health = "GREEN";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "ACTIVE";

    @Column(name = "description", length = 8000)
    private String description;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}
