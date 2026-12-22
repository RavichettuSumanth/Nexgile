package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: inspection_results (generated from spec; edit freely) */
@Entity
@Table(name = "inspection_results")
@Getter @Setter @NoArgsConstructor
public class InspectionResult extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "site_id")
    private Long siteId;

    @Column(name = "work_order_id")
    private Long workOrderId;

    @NotBlank @Size(max = 30) @Column(name = "inspection_method", length = 30)
    private String inspectionMethod;

    @Size(max = 100) @Column(name = "defect_mode", length = 100)
    private String defectMode;

    @Column(name = "inspected")
    private Integer inspected = 0;

    @Column(name = "defects")
    private Integer defects = 0;

    @Column(name = "result_date")
    private LocalDate resultDate;
}
