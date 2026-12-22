package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: knowledge_articles (generated from spec; edit freely) */
@Entity
@Table(name = "knowledge_articles")
@Getter @Setter @NoArgsConstructor
public class KnowledgeArticle extends BaseEntity implements CustomerScoped, GlobalVisible {

    @Column(name = "customer_id")
    private Long customerId;

    @NotBlank @Size(max = 40) @Column(name = "category", length = 40)
    private String category;

    @NotBlank @Size(max = 200) @Column(name = "title", length = 200)
    private String title;

    @Column(name = "body", length = 8000)
    private String body;

    @Size(max = 200) @Column(name = "tags", length = 200)
    private String tags;

    @Size(max = 20) @Column(name = "audience", length = 20)
    private String audience = "EXTERNAL";
}
