package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: comm_messages (generated from spec; edit freely) */
@Entity
@Table(name = "comm_messages")
@Getter @Setter @NoArgsConstructor
public class CommMessage extends BaseEntity implements CustomerScoped {

    @Column(name = "customer_id")
    private Long customerId;

    @NotNull @Column(name = "thread_id")
    private Long threadId;

    @Size(max = 120) @Column(name = "author", length = 120)
    private String author;

    @NotBlank @Column(name = "body", length = 8000)
    private String body;
}
