package com.productapi.controller;

import com.productapi.dto.ItemRequestDTO;
import com.productapi.dto.ItemResponseDTO;
import com.productapi.dto.ProductRequestDTO;
import com.productapi.dto.ProductResponseDTO;
import com.productapi.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @Test
    void shouldReturnPagedProducts() {

        ProductResponseDTO product = ProductResponseDTO.builder()
                .id(1L)
                .productName("Laptop")
                .createdBy("Admin")
                .createdOn(LocalDateTime.now())
                .build();

        Page<ProductResponseDTO> page =
                new PageImpl<>(List.of(product));

        when(productService.getAll(0, 10)).thenReturn(page);

        ResponseEntity<Page<ProductResponseDTO>> response =
                productController.getAll(0, 10);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getTotalElements());
        verify(productService).getAll(0, 10);
    }

    @Test
    void shouldReturnProductById() {

        ProductResponseDTO product = ProductResponseDTO.builder()
                .id(1L)
                .productName("Mobile")
                .build();

        when(productService.getById(1L)).thenReturn(product);

        ResponseEntity<ProductResponseDTO> response =
                productController.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Mobile", response.getBody().getProductName());
        verify(productService).getById(1L);
    }

    // -------------------- CREATE --------------------

    @Test
    void shouldCreateProduct() {

        ProductRequestDTO request = new ProductRequestDTO();
        request.setProductName("Tablet");

        ProductResponseDTO responseDTO = ProductResponseDTO.builder()
                .id(1L)
                .productName("Tablet")
                .build();

        when(productService.create(request)).thenReturn(responseDTO);

        ResponseEntity<ProductResponseDTO> response =
                productController.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Tablet", response.getBody().getProductName());
        verify(productService).create(request);
    }

    // -------------------- UPDATE --------------------

    @Test
    void shouldUpdateProduct() {

        ProductRequestDTO request = new ProductRequestDTO();
        request.setProductName("Updated Product");

        ProductResponseDTO updated = ProductResponseDTO.builder()
                .id(1L)
                .productName("Updated Product")
                .build();

        when(productService.update(1L, request)).thenReturn(updated);

        ResponseEntity<ProductResponseDTO> response =
                productController.update(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Product", response.getBody().getProductName());
        verify(productService).update(1L, request);
    }

    // -------------------- DELETE --------------------

    @Test
    void shouldDeleteProduct() {

        doNothing().when(productService).delete(1L);

        ResponseEntity<String> response =
                productController.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Product deleted successfully", response.getBody());
        verify(productService).delete(1L);
    }

    // -------------------- GET ITEMS --------------------

    @Test
    void shouldReturnItems() {

        ItemResponseDTO item = ItemResponseDTO.builder()
                .id(1L)
                .quantity(5)
                .productId(1L)
                .build();

        when(productService.getItems(1L))
                .thenReturn(List.of(item));

        ResponseEntity<List<ItemResponseDTO>> response =
                productController.getItems(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(productService).getItems(1L);
    }

    // -------------------- ADD ITEM --------------------

    @Test
    void shouldAddItem() {

        ItemRequestDTO request = new ItemRequestDTO();
        request.setQuantity(10);

        ItemResponseDTO responseDTO = ItemResponseDTO.builder()
                .id(1L)
                .quantity(10)
                .productId(1L)
                .build();

        when(productService.addItem(1L, request))
                .thenReturn(responseDTO);

        ResponseEntity<ItemResponseDTO> response =
                productController.addItem(1L, request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(10, response.getBody().getQuantity());
        verify(productService).addItem(1L, request);
    }

}