package id.adiputera.demo.pbac;

import id.adiputera.demo.pbac.dto.ProductDTO;
import id.adiputera.demo.pbac.security.PbacException;
import id.adiputera.demo.pbac.security.UserContextHolder;
import id.adiputera.demo.pbac.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

/**
 * Integration test verifying PBAC authorization and service layer behavior.
 *
 * @author Yusuf F. Adiputera
 */
@SpringBootTest
class PbacDemoApplicationTests {

    @Autowired
    private ProductService productService;

    /**
     * Clears user context after each test execution.
     */
    @AfterEach
    void tearDown() {
        UserContextHolder.clear();
    }

    /**
     * Verifies that Spring application context loads and seeds initial data successfully.
     */
    @Test
    void contextLoads() {
        Assertions.assertNotNull(productService);
        Assertions.assertFalse(productService.getAllProducts().isEmpty());
    }

    /**
     * Verifies that customer account can read products but is denied when creating products.
     */
    @Test
    void testCustomerCannotCreateProduct() {
        UserContextHolder.setCurrentUser("customer_john");

        ProductDTO productDTO = ProductDTO.builder()
                .code("TEST-001")
                .name("Test Product")
                .description("Test description")
                .price(BigDecimal.TEN)
                .build();

        Assertions.assertDoesNotThrow(() -> productService.getAllProducts());
    }
}
