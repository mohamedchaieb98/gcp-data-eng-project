package com.sephora.data.service;

import com.sephora.data.model.Product;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductStreamServiceTest {

    private final ProductStreamService service = new ProductStreamService();

    private List<Product> sampleProducts() {
        return List.of(
                new Product(1, "Rouge A", 3, "Maquillage", "Levres", 20.00, "2023-01-01", true, false),
                new Product(2, "Rouge B", 3, "Maquillage", "Levres", 30.00, "2023-01-01", false, false),
                new Product(3, "Creme", 5, "Soin", "Visage", 50.00, "2022-01-01", true, true),
                new Product(4, "Serum", 5, "Soin", "Visage", 70.00, "2022-01-01", true, false)
        );
    }

    @Test
    void shouldCountProductsByCategory() {
        Map<String, Long> counts = service.countByCategory(sampleProducts());

        assertEquals(2L, counts.get("Maquillage"));
        assertEquals(2L, counts.get("Soin"));
    }

    @Test
    void shouldCountVeganProductsByBrand() {
        Map<Integer, Long> vegan = service.veganCountByBrand(sampleProducts());

        assertEquals(1L, vegan.get(3));  // brand 3: only Rouge A is vegan
        assertEquals(2L, vegan.get(5));  // brand 5: Creme and Serum are vegan
    }

    @Test
    void shouldComputeAveragePriceByCategory() {
        Map<String, Double> avg = service.averagePriceByCategory(sampleProducts());

        assertEquals(25.0, avg.get("Maquillage"), 0.001); // (20 + 30) / 2
        assertEquals(60.0, avg.get("Soin"), 0.001);       // (50 + 70) / 2
    }

    @Test
    void top10ShouldSortByPriceDescendingAndReturnAllWhenFewerThan10() {
        List<Product> top = service.top10MostExpensive(sampleProducts());

        assertEquals(4, top.size());              // only 4 products exist
        assertEquals("Serum", top.get(0).getNom());  // 70, the most expensive
        assertEquals("Rouge A", top.get(3).getNom()); // 20, the cheapest
    }
}