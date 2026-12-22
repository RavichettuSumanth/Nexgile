package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: eol_notices (generated from spec; edit freely) */
@Entity
@Table(name = "eol_notices")
@Getter @Setter @NoArgsConstructor
public class EolNotice extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 60) @Column(name = "part_number", length = 60)
    private String partNumber;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Column(name = "notice_date")
    private LocalDate noticeDate;

    @Column(name = "last_time_buy_date")
    private LocalDate lastTimeBuyDate;

    @Column(name = "ltb_qty")
    private Integer ltbQty;

    @Size(max = 300) @Column(name = "storage_plan", length = 300)
    private String storagePlan;

    @Column(name = "consignment_qty")
    private Integer consignmentQty;

    @Column(name = "migration_plan", length = 8000)
    private String migrationPlan;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "ANNOUNCED";
}
