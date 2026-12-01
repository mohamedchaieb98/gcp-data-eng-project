package com.sephora.data.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void shouldCreateProductWithAllFields() {
        Product p = new Product(10, "Rouge Velours", 3, "Maquillage", "Levres",
                24.90, "2023-09-01", true, false);

        assertEquals(10, p.getId());
        assertEquals(24.90, p.getPrix(), 0.001); // compare doubles with a tolerance
        assertTrue(p.isVegan());
        assertFalse(p.isBio());
    }
}