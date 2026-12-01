package com.sephora.data.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void shouldCreateProductWithAllFields() {
        Product p = new Product(10, "Rouge Velours", 3, "Maquillage", "Levres",
                new BigDecimal("24.90"), "2023-09-01", true, false);

        assertEquals(10, p.getId());
        assertEquals(new BigDecimal("24.90"), p.getPrix());
        assertTrue(p.isVegan());
        assertFalse(p.isBio());
    }
}