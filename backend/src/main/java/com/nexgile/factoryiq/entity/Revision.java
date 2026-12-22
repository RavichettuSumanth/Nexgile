package com.nexgile.factoryiq.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: revisions (generated from spec; edit freely) */
@Entity
@Table(name = "revisions")
@Getter @Setter @NoArgsConstructor
public class Revision extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "document_id")
    private Long documentId;

    @NotBlank @Size(max = 30) @Column(name = "revision_label", length = 30)
    private String revisionLabel;

    @Column(name = "change_summary", length = 8000)
    private String changeSummary;

    @Size(max = 120) @Column(name = "created_by", length = 120)
    private String createdBy;

    @Size(max = 255) @Column(name = "file_name", length = 255)
    private String fileName;

    @Size(max = 255) @JsonIgnore @Column(name = "stored_name", length = 255)
    private String storedName;
}
