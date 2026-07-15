package id.adiputera.demo.pbac.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller integration tests verifying PBAC header authentication and Single Controller authorization rules.
 *
 * @author Yusuf F. Adiputera
 */
@SpringBootTest
@AutoConfigureMockMvc
class PbacControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifies that CMS user can read list and create items via Single Controller.
     *
     * @throws Exception If MockMvc request fails.
     */
    @Test
    void testCmsUserCanCreateProductViaSingleController() throws Exception {
        String jsonPayload = """
                {
                  "code": "PRD-CMS-001",
                  "name": "CMS Created Product",
                  "description": "Product created by CMS user",
                  "price": 99.99
                }
                """;

        mockMvc.perform(post("/api/items/ProductModel")
                        .header("X-User-Name", "cms_user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("PRD-CMS-001"));
    }

    /**
     * Verifies that customer user can view products list but gets 403 Forbidden when creating a product.
     *
     * @throws Exception If MockMvc request fails.
     */
    @Test
    void testCustomerCannotCreateProductButCanReadList() throws Exception {
        mockMvc.perform(get("/api/items/ProductModel")
                        .header("X-User-Name", "customer_john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String jsonPayload = """
                {
                  "code": "PRD-CUST-001",
                  "name": "Customer Created Product",
                  "description": "Attempted creation by customer",
                  "price": 10.00
                }
                """;

        mockMvc.perform(post("/api/items/ProductModel")
                        .header("X-User-Name", "customer_john")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    /**
     * Verifies that product manager can CRUD ProductModel but cannot access ArticleModel.
     *
     * @throws Exception If MockMvc request fails.
     */
    @Test
    void testProductManagerCanCrudProductButCannotAccessOtherEntities() throws Exception {
        mockMvc.perform(get("/api/items/ProductModel")
                        .header("X-User-Name", "employee_pm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String jsonPayload = """
                {
                  "code": "PRD-PM-001",
                  "name": "PM Managed Product",
                  "description": "Created by Product Manager",
                  "price": 149.99
                }
                """;

        mockMvc.perform(post("/api/items/ProductModel")
                        .header("X-User-Name", "employee_pm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("PRD-PM-001"));

        mockMvc.perform(get("/api/items/ArticleModel")
                        .header("X-User-Name", "employee_pm"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    /**
     * Verifies that product viewer can only read ProductModel list and detail but cannot create or update.
     *
     * @throws Exception If MockMvc request fails.
     */
    @Test
    void testProductViewerCanOnlyReadProduct() throws Exception {
        mockMvc.perform(get("/api/items/ProductModel")
                        .header("X-User-Name", "employee_viewer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String jsonPayload = """
                {
                  "code": "PRD-VW-001",
                  "name": "Viewer Product",
                  "description": "Attempted creation by Viewer",
                  "price": 29.99
                }
                """;

        mockMvc.perform(post("/api/items/ProductModel")
                        .header("X-User-Name", "employee_viewer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }
}
