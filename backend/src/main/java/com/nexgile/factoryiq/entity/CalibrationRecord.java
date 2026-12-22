package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: calibration_records (generated from spec; edit freely) */
@Entity
@Table(name = "calibration_records")
@Getter @Setter @NoArgsConstructor
public class CalibrationRecord extends BaseEntity implements StatusTracked {

    @Column(name = "site_id")
    private Long siteId;

    @NotBlank @Size(max = 150) @Column(name = "instrument", length = 150)
    private String instrument;

    @Size(max = 30) @Column(name = "kind", length = 30)
    private String kind = "CALIBRATION";

    @Column(name = "last_date")
    private LocalDate lastDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "result_value", precision = 14, scale = 2)
    private BigDecimal resultValue;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "VALID";
}
