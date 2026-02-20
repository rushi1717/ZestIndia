package com.productapi.service.impl;

import com.productapi.dto.ItemRequestDTO;
import com.productapi.dto.ItemResponseDTO;
import com.productapi.dto.ProductRequestDTO;
import com.productapi.dto.ProductResponseDTO;
import com.productapi.entity.Item;
import com.productapi.entity.Product;
import com.productapi.exception.ResourceNotFoundException;
import com.productapi.repository.ItemRepository;
import com.productapi.repository.ProductRepository;
import com.productapi.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ItemRepository itemRepository;

    @Override
    public Page<ProductResponseDTO> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findAll(pageable)
                .map(this::mapToDTO);
    }

    @Override
    public ProductResponseDTO getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return mapToDTO(product);
    }

    @Override
    public ProductResponseDTO create(ProductRequestDTO dto) {
        Product product = new Product();
        product.setProductName(dto.getProductName());
        product.setCreatedBy("ADMIN");
        product.setCreatedOn(LocalDateTime.now());
        Product saved = productRepository.save(product);
        return mapToDTO(saved);
    }

    @Override
    public ProductResponseDTO update(Long id, ProductRequestDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setProductName(dto.getProductName());
        product.setModifiedBy("ADMIN");
        product.setModifiedOn(LocalDateTime.now());
        Product updated = productRepository.save(product);
        return mapToDTO(updated);
    }

    @Override
    public List<ItemResponseDTO> getItems(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found");
        }
        List<Item> items = itemRepository.findByProductId(productId);
        return items.stream()
                .map(item -> ItemResponseDTO.builder()
                        .id(item.getId())
                        .quantity(item.getQuantity())
                        .productId(item.getProduct().getId())
                        .build())
                .toList();
    }

    @Override
    public ItemResponseDTO addItem(Long productId, ItemRequestDTO dto) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Item item = new Item();
        item.setQuantity(dto.getQuantity());
        item.setProduct(product);

        Item saved = itemRepository.save(item);

        return ItemResponseDTO.builder()
                .id(saved.getId())
                .quantity(saved.getQuantity())
                .productId(product.getId())
                .build();
    }

    @Override
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found");
        }
        productRepository.deleteById(id);
    }

    private ProductResponseDTO mapToDTO(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .createdBy(product.getCreatedBy())
                .createdOn(product.getCreatedOn())
                .build();
    }
}

