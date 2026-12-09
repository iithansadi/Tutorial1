package uk.ac.westminster.products_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldReturnProductWhenFound() throws Exception {
        Product ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        when(productService.getProductById(1L))
                .thenReturn(ebook);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.name").value("E-book")
                );
    }

    @Test
    void shouldReturn404WhenProductMissing() throws Exception {
        when(productService.getProductById(99L))
                .thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.message")
                                .value("Product not found: 99")
                );
    }
}