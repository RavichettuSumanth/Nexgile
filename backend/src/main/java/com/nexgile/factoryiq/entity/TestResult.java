package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: test_results (generated from spec; edit freely) */
@Entity
@Table(name = "test_results")
@Getter @Setter @NoArgsConstructor
public class TestResult extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 200) @Column(name = "name", length = 200)
    private String name;

    @Size(max = 30) @Column(name = "kind", length = 30)
    private String kind = "TEST_RESULT";

    @Size(max = 30) @Column(name = "result", length = 30)
    private String result = "PENDING";

    @Column(name = "result_date")
    private LocalDate resultDate;

    @Column(name = "notes", length = 8000)
    private String notes;
}
