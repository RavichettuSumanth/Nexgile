package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: comm_threads (generated from spec; edit freely) */
@Entity
@Table(name = "comm_threads")
@Getter @Setter @NoArgsConstructor
public class CommThread extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 200) @Column(name = "subject", length = 200)
    private String subject;

    @Size(max = 120) @Column(name = "created_by", length = 120)
    private String createdBy;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";
}
