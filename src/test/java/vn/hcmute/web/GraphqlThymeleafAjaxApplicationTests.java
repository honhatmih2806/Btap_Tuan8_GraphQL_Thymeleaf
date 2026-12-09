package vn.hcmute.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GraphqlThymeleafAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode executeGraphql(String query, Map<String, Object> variables) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "query", query,
                "variables", variables == null ? Map.of() : variables
        ));
        MvcResult result = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    @Test
    void testProductsSortedByPriceAsc() throws Exception {
        JsonNode data = executeGraphql("""
                query {
                    productsSortedByPriceAsc {
                        id
                        title
                        price
                    }
                }
                """, null);

        List<Double> prices = new ArrayList<>();
        for (JsonNode node : data.get("productsSortedByPriceAsc")) {
            prices.add(node.get("price").asDouble());
        }
        assertThat(prices).isNotEmpty();
        assertThat(prices).isSorted();
    }

    @Test
    void testProductsByCategory() throws Exception {
        JsonNode cats = executeGraphql("query { allCategories { id } }", null);
        String categoryId = cats.get("allCategories").get(0).get("id").asText();

        JsonNode data = executeGraphql("""
                query($catId: ID!) {
                    productsByCategory(categoryId: $catId) {
                        id
                        title
                        category { id }
                    }
                }
                """, Map.of("catId", categoryId));

        assertThat(data.get("productsByCategory").size()).isGreaterThan(0);
    }

    @Test
    void testPaginatedSearchAndCrudCategoryAndProduct() throws Exception {
        // Create Category
        JsonNode createdCat = executeGraphql("""
                mutation {
                    createCategory(input: { name: "Smartwatch", images: "watch.png" }) {
                        id
                        name
                    }
                }
                """, null);
        String newCatId = createdCat.get("createCategory").get("id").asText();

        // Paginated search Category
        JsonNode catSearch = executeGraphql("""
                query {
                    categories(keyword: "Smartwatch", page: 0, size: 5) {
                        content { id name }
                        totalElements
                    }
                }
                """, null);
        assertThat(catSearch.get("categories").get("totalElements").asInt()).isEqualTo(1);

        // Create Product
        JsonNode createdProd = executeGraphql("""
                mutation($catId: ID!) {
                    createProduct(input: {
                        title: "Apple Watch Ultra",
                        quantity: 5,
                        description: "Smartwatch",
                        price: 19990000,
                        images: "awu.png",
                        categoryId: $catId
                    }) {
                        id
                        title
                    }
                }
                """, Map.of("catId", newCatId));
        String newProdId = createdProd.get("createProduct").get("id").asText();

        // Paginated search Product
        JsonNode prodSearch = executeGraphql("""
                query {
                    products(keyword: "Apple Watch", page: 0, size: 5) {
                        content { id title }
                        totalElements
                    }
                }
                """, null);
        assertThat(prodSearch.get("products").get("totalElements").asInt()).isEqualTo(1);

        // Delete Product & Category
        JsonNode delProd = executeGraphql("mutation($id: ID!) { deleteProduct(id: $id) }", Map.of("id", newProdId));
        assertThat(delProd.get("deleteProduct").asBoolean()).isTrue();

        JsonNode delCat = executeGraphql("mutation($id: ID!) { deleteCategory(id: $id) }", Map.of("id", newCatId));
        assertThat(delCat.get("deleteCategory").asBoolean()).isTrue();
    }

    @Test
    void testThymeleafViewsLoad() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products")).andExpect(status().isOk());
    }
}
