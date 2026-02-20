package com.productapi.service;

import com.productapi.dto.*;
import com.productapi.entity.*;
import com.productapi.exception.ResourceNotFoundException;
import com.productapi.repository.ItemRepository;
import com.productapi.repository.ProductRepository;
import com.productapi.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    // ================= GET ALL =================

    @Test
    void shouldReturnPagedProducts() {

        Product product = new Product();
        product.setId(1L);
        product.setProductName("Laptop");
        product.setCreatedBy("ADMIN");
        product.setCreatedOn(LocalDateTime.now());

        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDTO> result = productService.getAll(0, 10);

        assertEquals(1, result.getTotalElements());
        assertEquals("Laptop", result.getContent().get(0).getProductName());
    }

    // ================= GET BY ID SUCCESS =================

    @Test
    void shouldReturnProductById() {

        Product product = new Product();
        product.setId(1L);
        product.setProductName("Mobile");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponseDTO result = productService.getById(1L);

        assertEquals("Mobile", result.getProductName());
    }

    // ================= GET BY ID NOT FOUND =================

    @Test
    void shouldThrowIfProductNotFound() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getById(1L));
    }

    // ================= CREATE =================

    @Test
    void shouldCreateProduct() {

        ProductRequestDTO dto = new ProductRequestDTO();
        dto.setProductName("Tablet");

        Product saved = new Product();
        saved.setId(1L);
        saved.setProductName("Tablet");
        saved.setCreatedBy("ADMIN");
        saved.setCreatedOn(LocalDateTime.now());

        when(productRepository.save(any(Product.class)))
                .thenReturn(saved);

        ProductResponseDTO result = productService.create(dto);

        assertEquals(1L, result.getId());
        assertEquals("Tablet", result.getProductName());
        verify(productRepository).save(any(Product.class));
    }

    // ================= UPDATE SUCCESS =================

    @Test
    void shouldUpdateProduct() {

        Product existing = new Product();
        existing.setId(1L);
        existing.setProductName("Old");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductRequestDTO dto = new ProductRequestDTO();
        dto.setProductName("Updated");

        ProductResponseDTO result = productService.update(1L, dto);

        assertEquals("Updated", result.getProductName());
        verify(productRepository).save(existing);
    }

    // ================= UPDATE NOT FOUND =================

    @Test
    void shouldThrowWhenUpdatingNonExistingProduct() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        ProductRequestDTO dto = new ProductRequestDTO();
        dto.setProductName("Updated");

        assertThrows(ResourceNotFoundException.class,
                () -> productService.update(1L, dto));
    }

    // ================= DELETE SUCCESS =================

    @Test
    void shouldDeleteProduct() {

        when(productRepository.existsById(1L))
                .thenReturn(true);

        productService.delete(1L);

        verify(productRepository).deleteById(1L);
    }

    // ================= DELETE NOT FOUND =================

    @Test
    void shouldThrowWhenDeletingNonExistingProduct() {

        when(productRepository.existsById(1L))
                .thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> productService.delete(1L));
    }

    // ================= GET ITEMS SUCCESS =================

    @Test
    void shouldReturnItems() {

        when(productRepository.existsById(1L))
                .thenReturn(true);

        Product product = new Product();
        product.setId(1L);

        Item item = new Item();
        item.setId(1L);
        item.setQuantity(5);
        item.setProduct(product);

        when(itemRepository.findByProductId(1L))
                .thenReturn(List.of(item));

        List<ItemResponseDTO> result = productService.getItems(1L);

        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getQuantity());
    }

    // ================= GET ITEMS NOT FOUND =================

    @Test
    void shouldThrowIfProductNotFoundWhenGettingItems() {

        when(productRepository.existsById(1L))
                .thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getItems(1L));
    }

    // ================= ADD ITEM =================

    @Test
    void shouldAddItem() {

        Product product = new Product();
        product.setId(1L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Item saved = new Item();
        saved.setId(1L);
        saved.setQuantity(10);
        saved.setProduct(product);

        when(itemRepository.save(any(Item.class)))
                .thenReturn(saved);

        ItemRequestDTO dto = new ItemRequestDTO();
        dto.setQuantity(10);

        ItemResponseDTO result = productService.addItem(1L, dto);

        assertEquals(10, result.getQuantity());
        assertEquals(1L, result.getProductId());
    }
}