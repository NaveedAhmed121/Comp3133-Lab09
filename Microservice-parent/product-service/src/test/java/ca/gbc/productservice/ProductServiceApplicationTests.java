package ca.gbc.productservice;

import ca.gbc.productservice.dto.ProductRequest;
import ca.gbc.productservice.dto.ProductResponse;
import ca.gbc.productservice.repository.ProductRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ProductServiceApplicationTests {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @LocalServerPort
    private Integer port;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        productRepository.deleteAll();
    }

    @Test
    void shouldCreateProduct() throws Exception {
        ProductRequest productRequest = getProductRequest();

        RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(productRequest))
                .when()
                .post("/api/product")
                .then()
                .statusCode(201);

        assertEquals(1, productRepository.findAll().size());

        var savedProduct = productRepository.findAll().get(0);
        assertEquals("iPhone 15", savedProduct.getName());
        assertEquals("Latest iPhone model", savedProduct.getDescription());
        assertEquals(0, BigDecimal.valueOf(999.99).compareTo(savedProduct.getPrice()));

        System.out.println("✅ CREATE Product Test Passed");
    }

    @Test
    void shouldGetAllProducts() throws Exception {
        ProductRequest productRequest = getProductRequest();

        // Create a product first
        RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(productRequest))
                .when()
                .post("/api/product")
                .then()
                .statusCode(201);

        String response = RestAssured.given()
                .when()
                .get("/api/product")
                .then()
                .statusCode(200)
                .extract().asString();

        List<ProductResponse> products = objectMapper.readValue(response, new TypeReference<>() {});

        assertEquals(1, products.size());
        assertEquals("iPhone 15", products.get(0).getName());
        assertEquals("Latest iPhone model", products.get(0).getDescription());
        assertEquals(0, BigDecimal.valueOf(999.99).compareTo(products.get(0).getPrice()));

        System.out.println("✅ GET All Products Test Passed");
    }

    @Test
    void shouldUpdateProduct() throws Exception {
        ProductRequest productRequest = getProductRequest();

        // Create a product first
        RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(productRequest))
                .when()
                .post("/api/product")
                .then()
                .statusCode(201);

        var savedProduct = productRepository.findAll().get(0);
        String productId = savedProduct.getId();

        ProductRequest updatedProductRequest = ProductRequest.builder()
                .name("iPhone 15 Pro")
                .description("Latest iPhone Pro model with advanced features")
                .price(BigDecimal.valueOf(1199.99))
                .build();

        String response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(updatedProductRequest))
                .when()
                .put("/api/product/" + productId)
                .then()
                .statusCode(200)
                .extract().asString();

        ProductResponse updatedProduct = objectMapper.readValue(response, ProductResponse.class);

        assertEquals("iPhone 15 Pro", updatedProduct.getName());
        assertEquals("Latest iPhone Pro model with advanced features", updatedProduct.getDescription());
        assertEquals(0, BigDecimal.valueOf(1199.99).compareTo(updatedProduct.getPrice()));

        System.out.println("✅ UPDATE Product Test Passed");
    }

    @Test
    void shouldDeleteProduct() throws Exception {
        ProductRequest productRequest = getProductRequest();

        // Create a product first
        RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(productRequest))
                .when()
                .post("/api/product")
                .then()
                .statusCode(201);

        var savedProduct = productRepository.findAll().get(0);
        String productId = savedProduct.getId();

        assertEquals(1, productRepository.findAll().size());

        RestAssured.given()
                .when()
                .delete("/api/product/" + productId)
                .then()
                .statusCode(204);

        assertEquals(0, productRepository.findAll().size());

        System.out.println("✅ DELETE Product Test Passed");
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistentProduct() throws Exception {
        ProductRequest productRequest = getProductRequest();
        String nonExistentId = "507f1f77bcf86cd799439011";

        RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(productRequest))
                .when()
                .put("/api/product/" + nonExistentId)
                .then()
                .statusCode(404);

        System.out.println("✅ UPDATE Non-Existent Product Test Passed");
    }

    private ProductRequest getProductRequest() {
        return ProductRequest.builder()
                .name("iPhone 15")
                .description("Latest iPhone model")
                .price(BigDecimal.valueOf(999.99))
                .build();
    }
}
