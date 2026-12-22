package com.nexgile.factoryiq.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Simple, stable JSON shape for paginated lists. */
public record PageResult<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <T> PageResult<T> of(Page<T> p) {
        return new PageResult<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
