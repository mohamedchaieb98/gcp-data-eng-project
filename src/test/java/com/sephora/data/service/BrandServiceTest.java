package com.sephora.data.service;

import com.sephora.data.model.Brand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BrandServiceTest {

    private final BrandService service = new BrandService();

    @TempDir
    Path tempDir;

    private List<Brand> sampleBrands() {
        return List.of(
                new Brand(1, "Dior", "LVMH", "luxe", "2000-01-01", "FR"),
                new Brand(2, "Fenty Beauty", "LVMH", "luxe", "2019-05-10", "US"),
                new Brand(3, "Maybelline", "L'Oréal", "mass", "1995-01-01", "US"),
                new Brand(4, "NYX", "L'Oréal", "mass", "2010-01-01", "US"),
                new Brand(5, "Kiko", "Kiko Group", "mass-premium", "2008-01-01", "IT"),
                new Brand(6, "Indie Lab", "Indie Co", "indie", "2020-01-01", "FR")
        );
    }

    @Test
    void shouldLoadBrandsFromCsvSkippingHeaderAndKeepingAccents() throws Exception {
        Path csv = tempDir.resolve("brands.csv");
        Files.write(csv, List.of(
                "id,nom,groupe,categorie,datePartenariat,paysOrigine",
                "3,\"Maybelline\",\"L'Oréal\",mass,1995-01-01,US"
        ));

        List<Brand> brands = service.loadBrandsFromCsv(csv.toString());

        assertEquals(1, brands.size());
        assertEquals("Maybelline", brands.get(0).getNom());
        assertEquals("L'Oréal", brands.get(0).getGroupe());
    }

    @Test
    void shouldCountBrandsByCategory() {
        Map<String, Integer> counts = service.countBrandsByCategory(sampleBrands());

        assertEquals(2, counts.get("luxe"));
        assertEquals(2, counts.get("mass"));
        assertEquals(1, counts.get("mass-premium"));
        assertEquals(1, counts.get("indie"));
    }

    @Test
    void shouldCountBrandsByGroup() {
        Map<String, Integer> counts = service.countBrandsByGroup(sampleBrands());

        assertEquals(2, counts.get("LVMH"));
        assertEquals(2, counts.get("L'Oréal"));
        assertEquals(1, counts.get("Kiko Group"));
    }

    @Test
    void shouldReturnTop3GroupsSortedByCountThenName() {
        Map<String, Integer> byGroup = service.countBrandsByGroup(sampleBrands());

        List<Map.Entry<String, Integer>> top = service.topGroups(byGroup, 3);

        assertEquals(3, top.size());
        // L'Oréal and LVMH tie at 2; "L'Oréal" sorts first alphabetically
        assertEquals("L'Oréal", top.get(0).getKey());
        assertEquals("LVMH", top.get(1).getKey());
        assertEquals(2, top.get(0).getValue());
        // Third place: one brand each, so "Indie Co" sorts before "Kiko Group"
        assertEquals("Indie Co", top.get(2).getKey());
    }

    @Test
    void topGroupsShouldReturnAllWhenFewerThanN() {
        Map<String, Integer> byGroup = service.countBrandsByGroup(List.of(
                new Brand(1, "Dior", "LVMH", "luxe", "2000-01-01", "FR")
        ));

        assertEquals(1, service.topGroups(byGroup, 3).size());
    }
}