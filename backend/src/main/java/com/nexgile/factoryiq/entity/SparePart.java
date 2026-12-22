package com.nexgile.factoryiq.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Table: spare_parts (generated from spec; edit freely) */
@Entity
@Table(name = "spare_parts")
@Getter @Setter @NoArgsConstructor
public class SparePart extends BaseEntity {

    @NotBlank @Size(max = 60) @Column(name = "part_number", length = 60)
    private String partNumber;

    @NotBlank @Size(max = 150) @Column(name = "name", length = 150)
    private String name;

    @Size(max = 120) @Column(name = "cross_reference", length = 120)
    private String crossReference;

    @Column(name = "stock_qty")
    private Integer stockQty = 0;

    @Column(name = "price", precision = 14, scale = 2)
    private BigDecimal price;

    @Size(max = 30) @Column(name = "lifecycle", length = 30)
    private String lifecycle = "ACTIVE";
}
