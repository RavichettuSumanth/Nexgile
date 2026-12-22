package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: customer_accounts (generated from spec; edit freely) */
@Entity
@Table(name = "customer_accounts")
@Getter @Setter @NoArgsConstructor
public class CustomerAccount extends BaseEntity implements StatusTracked {

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @NotBlank @Size(max = 30) @Column(name = "code", length = 30)
    private String code;

    @Size(max = 100) @Column(name = "industry", length = 100)
    private String industry;

    @Size(max = 80) @Column(name = "country", length = 80)
    private String country;

    @Size(max = 120) @Column(name = "contact_name", length = 120)
    private String contactName;

    @Size(max = 150) @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "ACTIVE";
}
