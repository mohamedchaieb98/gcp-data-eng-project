package com.sephora.data.parser;

import com.sephora.data.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonProductParserTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldParseSnakeCaseJsonIntoProducts() throws Exception {
        Path json = tempDir.resolve("products.json");
        Files.write(json, List.of(
                "[",
                "  {\"id\": 10, \"nom\": \"Rouge Velours\", \"brand_id\": 3, \"categorie\": \"Maquillage\",",
                "   \"sous_categorie\": \"Levres\", \"prix\": 24.9, \"date_lancement\": \"2023-09-01\",",
                "   \"is_vegan\": true, \"is_bio\": false}",
                "]"
        ));

        List<Product> products = new JsonProductParser().parse(json.toString());

        assertEquals(1, products.size());
        Product p = products.get(0);
        assertEquals("Rouge Velours", p.getNom());
        assertEquals(3, p.getBrandId());
        assertEquals("Levres", p.getSousCategorie());
        assertEquals(24.9, p.getPrix(), 0.001);
        assertTrue(p.isVegan());
        assertFalse(p.isBio());
    }
}