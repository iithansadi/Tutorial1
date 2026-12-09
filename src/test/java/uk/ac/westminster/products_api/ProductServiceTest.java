package uk.ac.westminster.products_api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private final Product ebook = new DigitalProduct(
            1L, "E-book", 9.99, "/dl/1", 4.2
    );

    private final Product monitor = new PhysicalProduct(
            2L, "Monitor", 249.99, 5.4, "60x40"
    );

    @Test
    void shouldReturnAllProducts() {
        when(repository.findAll())
                .thenReturn(List.of(ebook, monitor));

        List<Product> result = service.getAllProducts();

        assertEquals(2, result.size());
        assertEquals("E-book", result.get(0).getName());
        assertSame(monitor, result.get(1));
    }

    @Test
    void shouldReturnProductById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(ebook));

        Product result = service.getProductById(1L);

        assertEquals("E-book", result.getName());
        assertEquals(9.99, result.getPrice(), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> service.getProductById(99L)
        );
    }
    @Test
    void shouldSaveNewProduct() {
        Product notes = new DigitalProduct(
                null, "Course notes", 4.99, "/dl/2", 1.1
        );

        when(repository.save(notes)).thenReturn(notes);

        Product result = service.addProduct(notes);

        verify(repository).save(notes);
        assertSame(notes, result);
        assertEquals("Course notes", result.getName());
    }

    @Test
    void shouldDeleteProductWhenFound() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(ebook));

        service.deleteProduct(1L);

        verify(repository).delete(1L);
    }

    @Test
    void shouldNotDeleteWhenProductMissing() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> service.deleteProduct(99L)
        );

        verify(repository, never()).delete(any());
    }

    @Test
    void shouldFindProductsByName() {
        when(repository.findAll())
                .thenReturn(List.of(ebook, monitor));

        List<Product> result = service.findByName("book");

        assertEquals(List.of(ebook), result);
    }

    @Test
    void shouldReturnEmptyWhenNameDoesNotMatch() {
        when(repository.findAll())
                .thenReturn(List.of(ebook, monitor));

        List<Product> result = service.findByName("missing");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnSummariesForBothProductTypes() {
        when(repository.findAll())
                .thenReturn(List.of(ebook, monitor));

        List<String> result = service.getAllSummaries();

        assertEquals(
                List.of(
                        "Digital: E-book | Download: /dl/1",
                        "Physical: Monitor | Weight: 5.4 kg"
                ),
                result
        );
    }
    @Test
    void shouldApplyTenPercentDiscount() {
        DigitalProduct ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        ebook.applyDiscount(0.10);

        assertEquals(8.991, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldAcceptZeroDiscount() {
        DigitalProduct ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        ebook.applyDiscount(0);

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldAcceptTwentyPercentDiscount() {
        DigitalProduct ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        ebook.applyDiscount(0.20);

        assertEquals(7.992, ebook.getDiscountedPrice(), 0.001);
    }

    @Test
    void shouldRejectNegativeDiscount() {
        DigitalProduct ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ebook.applyDiscount(-0.01)
        );
    }

    @Test
    void shouldRejectDiscountAboveTwentyPercent() {
        DigitalProduct ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ebook.applyDiscount(0.21)
        );
    }

    @Test
    void shouldKeepPriceWhenDiscountRejected() {
        DigitalProduct ebook = new DigitalProduct(
                1L, "E-book", 9.99, "/dl/1", 4.2
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ebook.applyDiscount(0.21)
        );

        assertEquals(9.99, ebook.getDiscountedPrice(), 0.001);
    }
}