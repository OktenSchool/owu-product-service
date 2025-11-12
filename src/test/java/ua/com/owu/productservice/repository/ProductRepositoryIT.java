package ua.com.owu.productservice.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ua.com.owu.productservice.model.Product;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class ProductRepositoryIT {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6");

    @DynamicPropertySource
    static void setUpMongoDBProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private ProductRepository productRepository;

    @Test
    void contextLoads() {
        // Test to ensure that the Spring context loads successfully
    }

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void findByPriceGreaterThan() {
        // given
        var product1 = Product.builder()
                .name("Product 1")
                .category("Category")
                .price(new BigDecimal("100.34"))
                .shopId("10701").build();
        var product2 = Product.builder()
                .name("Product 2")
                .category("Category")
                .price(new BigDecimal("200.34"))
                .shopId("10701").build();
        productRepository.saveAll(List.of(product1, product2));

        // when
        List<Product> resultWithPriceGreaterThan100 = productRepository.findByPriceGreaterThan(new BigDecimal("100"));
        List<Product> resultWithPriceGreaterThan200 = productRepository.findByPriceGreaterThan(new BigDecimal("200"));

        // then
        assertThat(resultWithPriceGreaterThan100)
                .hasSize(2)
                .extracting(Product::getName)
                .containsExactlyInAnyOrder(product1.getName(), product2.getName());
        assertThat(resultWithPriceGreaterThan200)
                .hasSize(1)
                .extracting(Product::getName)
                .containsExactlyInAnyOrder(product2.getName());
    }
}