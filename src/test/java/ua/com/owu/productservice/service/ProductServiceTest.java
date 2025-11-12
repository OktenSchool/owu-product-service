package ua.com.owu.productservice.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.com.owu.productservice.api.rest.model.CreateProductRequestDto;
import ua.com.owu.productservice.api.rest.model.ProductResponseDto;
import ua.com.owu.productservice.mapper.ProductMapper;
import ua.com.owu.productservice.mapper.ProductMapperImpl;
import ua.com.owu.productservice.model.Product;
import ua.com.owu.productservice.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

//    private ProductRepository productRepository = mock(ProductRepository.class);
//    private ProductMapper productMapper = Mockito.spy(new ProductMapperImpl());
//    private UserService userService = mock(UserService.class);
//
//    private ProductService productService = new ProductService(productRepository, productMapper, userService);

    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserService userService;
    @Spy
    private ProductMapper productMapper = new ProductMapperImpl();

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct() {
        // given
        when(userService.getUserAssignedShopIds())
                .thenReturn(Set.of("test-shop-1", "test-shop-2"));
//        Mockito.when(productRepository.save(Mockito.any())).thenReturn(Product.builder()
//                .id("1")
//                .name("test-product")
//                .category("test-cat")
//                .price(BigDecimal.valueOf(456))
//                .shopId("test-shop-1").build());
        when(productRepository.save(any()))
                .then(invocation -> invocation.getArgument(0, Product.class));


        // when
        CreateProductRequestDto createProductRequestDto = new CreateProductRequestDto()
                .name("test-product")
                .category("test-cat")
                .price(BigDecimal.valueOf(123))
                .shopId("test-shop-1");
        ProductResponseDto createdProduct = productService.createProduct(createProductRequestDto);

        // then
        Assertions.assertNotNull(createdProduct);
        Assertions.assertEquals("test-product", createdProduct.getName());

//        Mockito.verify(productRepository).save(Mockito.argThat(productToSave -> {
//            return productToSave.getName().equals("test-product")
//                    && productToSave.getCategory().equals("test-cat")
//                    && productToSave.getPrice().equals(BigDecimal.valueOf(123))
//                    && productToSave.getShopId().equals("test-shop-1");
//        }));

        // another option
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        Mockito.verify(productRepository).save(productCaptor.capture());
        Mockito.verify(userService).getUserAssignedShopIds();
        Mockito.verify(productMapper).toProduct(any());
        Mockito.verify(productMapper).toProductDto(any());

        Product productToSave = productCaptor.getValue();
        Assertions.assertEquals(createProductRequestDto.getName(), productToSave.getName());
        Assertions.assertEquals(createProductRequestDto.getCategory(), productToSave.getCategory());
        Assertions.assertEquals(createProductRequestDto.getPrice(), productToSave.getPrice());
        Assertions.assertEquals(createProductRequestDto.getShopId(), productToSave.getShopId());
    }

    @Test
    void createProduct_whenUserNotAssignedToShop() {
        // given
        when(userService.getUserAssignedShopIds())
                .thenReturn(Set.of("test-shop-2"));


        // when
        CreateProductRequestDto createProductRequestDto = new CreateProductRequestDto()
                .name("test-product")
                .category("test-cat")
                .price(BigDecimal.valueOf(123))
                .shopId("test-shop-1");

        assertThrows(Exception.class, () -> productService.createProduct(createProductRequestDto));

        // then
        Mockito.verifyNoInteractions(productRepository);
    }

    @Test
    void findProduct() {
        // given
        when(productRepository.findById(any())).thenReturn(Optional.of(new Product()));

        // when
        Optional<ProductResponseDto> productOpt = productService.findProduct("some-id");

        // then
        Assertions.assertTrue(productOpt.isPresent());
    }

    @Test
    void findProduct_whenNotExists() {
        // given
        when(productRepository.findById(any())).thenReturn(Optional.empty());

        // when
        Optional<ProductResponseDto> productOpt = productService.findProduct("some-id");

        // then
        Assertions.assertTrue(productOpt.isEmpty());
    }
}