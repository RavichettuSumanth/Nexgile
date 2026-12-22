package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: ncrs (generated from spec; edit freely) */
@Entity
@Table(name = "ncrs")
@Getter @Setter @NoArgsConstructor
public class Ncr extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "ncr_number", length = 40)
    private String ncrNumber;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "work_order_id")
    private Long workOrderId;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Column(name = "description", length = 8000)
    private String description;

    @Size(max = 20) @Column(name = "severity", length = 20)
    private String severity = "MINOR";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Column(name = "containment", length = 8000)
    private String containment;

    @Column(name = "root_cause", length = 8000)
    private String rootCause;

    @Column(name = "five_why", length = 8000)
    private String fiveWhy;

    @Column(name = "fishbone", length = 8000)
    private String fishbone;

    @Column(name = "detected_date")
    private LocalDate detectedDate;

    @Column(name = "escaped_to_customer")
    private Boolean escaped = false;
}
