package com.nexgile.factoryiq.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: documents (generated from spec; edit freely) */
@Entity
@Table(name = "documents")
@Getter @Setter @NoArgsConstructor
public class Document extends BaseEntity implements CustomerScoped, GlobalVisible, StatusTracked {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "project_id")
    private Long projectId;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @NotBlank @Size(max = 40) @Column(name = "category", length = 40)
    private String category;

    @Size(max = 20) @Column(name = "version", length = 20)
    private String version = "1.0";

    @Size(max = 30) @Column(name = "status", length = 30)
    private String status = "DRAFT";

    @Size(max = 255) @Column(name = "file_name", length = 255)
    private String fileName;

    @Size(max = 255) @JsonIgnore @Column(name = "stored_name", length = 255)
    private String storedName;

    @Size(max = 120) @Column(name = "content_type", length = 120)
    private String contentType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Size(max = 120) @Column(name = "uploaded_by", length = 120)
    private String uploadedBy;

    @Column(name = "baseline")
    private Boolean baseline = false;

    @Size(max = 30) @Column(name = "viewer_type", length = 30)
    private String viewerType = "NONE";
}
