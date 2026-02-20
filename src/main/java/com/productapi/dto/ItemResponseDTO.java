package com.productapi.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ItemResponseDTO {
    private Long id;
    private Integer quantity;
    private Long productId;
}