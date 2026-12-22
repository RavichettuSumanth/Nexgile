package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: saved_reports (generated from spec; edit freely) */
@Entity
@Table(name = "saved_reports")
@Getter @Setter @NoArgsConstructor
public class SavedReport extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @NotBlank @Size(max = 60) @Column(name = "resource", length = 60)
    private String resource;

    @Column(name = "filters_json", length = 8000)
    private String filtersJson;

    @Size(max = 20) @Column(name = "schedule_type", length = 20)
    private String scheduleType = "NONE";

    @Size(max = 80) @Column(name = "share_token", length = 80)
    private String shareToken;
}
