package ua.com.owu.productservice.controller;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.com.owu.productservice.api.rest.model.CreateProductRequestDto;
import ua.com.owu.productservice.api.rest.model.ProductResponseDto;
import ua.com.owu.productservice.service.ProductService;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(printOnlyOnFailure = false)
class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void contextLoads() {
        // passes as we have only mongodb and no SQL database
    }

    @SneakyThrows
    @Test
    void createProduct_whenNoAuth() {
        mockMvc.perform(post("/api/v1/products"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productService);
    }

    @SneakyThrows
    @Test
    void createProduct_whenUserRole() {
        mockMvc.perform(
                        post("/api/v1/products")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": "Test Product",
                                            "category": "Test Category",
                                            "price": 99.99,
                                            "shopId": "ab123"
                                        }
                                        """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productService);
    }

    @SneakyThrows
    @Test
    void createProduct_whenShopManagerRole() {
        when(productService.createProduct(any()))
                .thenReturn(new ProductResponseDto()
                        .id("123abc")
                        .name("Test Product")
                        .category("Test Category")
                        .price(new BigDecimal("99.99")));

        mockMvc.perform(
                        post("/api/v1/products")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SHOP_MANAGER")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": "Test Product",
                                            "category": "Test Category",
                                            "price": 99.99,
                                            "shopId": "ab123"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "id": "123abc",
                            "name": "Test Product",
                            "category": "Test Category",
                            "price": 99.99
                        }
                        """));

        verify(productService).createProduct(new CreateProductRequestDto()
                .name("Test Product")
                .category("Test Category")
                .price(new BigDecimal("99.99"))
                .shopId("ab123"));
    }

    static Stream<Arguments> allRoles() {
        return Stream.of(
                arguments("USER"),
                arguments("SHOP_MANAGER"),
                arguments("ADMIN")
        );
    }

    @SneakyThrows
    @ParameterizedTest
//    @ValueSource(strings = {"USER", "SHOP_MANAGER", "ADMIN"})
    @MethodSource("allRoles")
    void deleteProduct_shouldWorkWithAnyRole(String role) {
        mockMvc.perform(
                        delete("/api/v1/products/123abc")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_%s".formatted(role)))))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct("123abc");
    }
}