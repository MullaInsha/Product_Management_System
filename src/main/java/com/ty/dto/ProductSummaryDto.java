package com.ty.dto;

import lombok.Data;

@Data
public class ProductSummaryDto {
    private String name;
    private Long price;     // ← ADDED
    private Integer quantity; // ← ADDED
}
