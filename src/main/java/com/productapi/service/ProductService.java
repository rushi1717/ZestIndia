package com.productapi.service;

import com.productapi.dto.ItemRequestDTO;
import com.productapi.dto.ItemResponseDTO;
import com.productapi.dto.ProductRequestDTO;
import com.productapi.dto.ProductResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {
    Page<ProductResponseDTO> getAll(int page, int size);
    ProductResponseDTO getById(Long id);
    ProductResponseDTO create(ProductRequestDTO dto);
    ProductResponseDTO update(Long id, ProductRequestDTO dto);
    void delete(Long id);
    List<ItemResponseDTO> getItems(Long productId);
    ItemResponseDTO addItem(Long productId, ItemRequestDTO dto);
}

