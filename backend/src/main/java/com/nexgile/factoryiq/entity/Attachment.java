package com.nexgile.factoryiq.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: attachments (generated from spec; edit freely) */
@Entity
@Table(name = "attachments")
@Getter @Setter @NoArgsConstructor
public class Attachment extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 60) @Column(name = "owner_type", length = 60)
    private String ownerType;

    @NotNull @Column(name = "owner_id")
    private Long ownerId;

    @NotBlank @Size(max = 255) @Column(name = "file_name", length = 255)
    private String fileName;

    @Size(max = 255) @JsonIgnore @Column(name = "stored_name", length = 255)
    private String storedName;

    @Size(max = 120) @Column(name = "content_type", length = 120)
    private String contentType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Size(max = 120) @Column(name = "uploaded_by", length = 120)
    private String uploadedBy;
}
