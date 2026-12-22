package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: certifications (generated from spec; edit freely) */
@Entity
@Table(name = "certifications")
@Getter @Setter @NoArgsConstructor
public class Certification extends BaseEntity implements StatusTracked {

    @NotBlank @Size(max = 200) @Column(name = "name", length = 200)
    private String name;

    @NotBlank @Size(max = 60) @Column(name = "standard", length = 60)
    private String standard;

    @Column(name = "site_id")
    private Long siteId;

    @Size(max = 80) @Column(name = "certificate_no", length = 80)
    private String certificateNo;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "VALID";

    @Size(max = 300) @Column(name = "renewal_task", length = 300)
    private String renewalTask;

    @Column(name = "document_id")
    private Long documentId;
}
