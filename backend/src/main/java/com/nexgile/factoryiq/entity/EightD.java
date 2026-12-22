package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: eight_ds (generated from spec; edit freely) */
@Entity
@Table(name = "eight_ds")
@Getter @Setter @NoArgsConstructor
public class EightD extends BaseEntity implements CustomerScoped, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "ncr_id")
    private Long ncrId;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "OPEN";

    @Size(max = 300) @Column(name = "d1_team", length = 300)
    private String d1Team;

    @Column(name = "d2_problem", length = 8000)
    private String d2Problem;

    @Column(name = "d3_containment", length = 8000)
    private String d3Containment;

    @Column(name = "d4_root_cause", length = 8000)
    private String d4RootCause;

    @Column(name = "d5_corrective", length = 8000)
    private String d5Corrective;

    @Column(name = "d6_implementation", length = 8000)
    private String d6Implementation;

    @Column(name = "d7_prevention", length = 8000)
    private String d7Prevention;

    @Column(name = "d8_recognition", length = 8000)
    private String d8Recognition;
}
