package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: notifications (generated from spec; edit freely) */
@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor
public class Notification extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "user_id")
    private Long userId;

    @Size(max = 40) @Column(name = "kind", length = 40)
    private String kind;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Column(name = "message", length = 8000)
    private String message;

    @Size(max = 200) @Column(name = "link", length = 200)
    private String link;

    @Column(name = "read_flag")
    private Boolean readFlag = false;
}
