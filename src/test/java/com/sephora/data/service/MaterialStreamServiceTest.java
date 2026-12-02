package com.sephora.data.service;

import com.sephora.data.model.Material;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MaterialStreamServiceTest {

    private final MaterialStreamService service = new MaterialStreamService();

    private List<Material> sampleMaterials() {
        return List.of(
                new Material(1, 10, "Glycerin", "ChemCo", "vegan"),
                new Material(2, 11, "Glycerin", "ChemCo", "vegan"),
                new Material(3, 10, "Glycerin", "ChemCo", "vegan"), // same product, counted once
                new Material(4, 10, "Beeswax", "BeeCo", "none"),
                new Material(5, 12, "Aloe", "PlantaCo", "bio")
        );
    }

    @Test
    void shouldCountByCertification() {
        Map<String, Long> counts = service.countByCertification(sampleMaterials());

        assertEquals(3L, counts.get("vegan"));
        assertEquals(1L, counts.get("none"));
        assertEquals(1L, counts.get("bio"));
    }

    @Test
    void shouldCountDistinctProductsPerMaterial() {
        List<Map.Entry<String, Long>> top = service.top5MaterialsByProducts(sampleMaterials());

        // Glycerin is used in products 10 and 11 (2 distinct), not 3 rows
        assertEquals("Glycerin", top.get(0).getKey());
        assertEquals(2L, top.get(0).getValue());
    }

    @Test
    void shouldRankSuppliersByComponentCount() {
        List<Map.Entry<String, Long>> top = service.top5Suppliers(sampleMaterials());

        assertEquals("ChemCo", top.get(0).getKey());  // 3 components
        assertEquals(3L, top.get(0).getValue());
        assertEquals(3, top.size());
    }
}