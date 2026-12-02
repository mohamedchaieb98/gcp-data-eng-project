package com.sephora.data.service;

import com.sephora.data.model.Brand;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class BrandService {

    public List<Brand> loadBrandsFromCsv(String filePath) throws IOException {
        List<Brand> brands = new ArrayList<>();

        // UTF-8 explicitly, so "L'Oréal" is read correctly on Windows
        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            reader.readLine(); // skip the header

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] f = CsvUtils.parseLine(line);
                brands.add(new Brand(
                        Integer.parseInt(f[0]), // id
                        f[1],                   // nom
                        f[2],                   // groupe
                        f[3],                   // categorie
                        f[4],                   // datePartenariat
                        f[5]                    // paysOrigine
                ));
            }
        }
        return brands;
    }

    public Map<String, Integer> countBrandsByCategory(List<Brand> brands) {
        Map<String, Integer> counts = new TreeMap<>();
        for (Brand b : brands) {
            counts.merge(b.getCategorie(), 1, Integer::sum);
        }
        return counts;
    }

    public Map<String, Integer> countBrandsByGroup(List<Brand> brands) {
        Map<String, Integer> counts = new TreeMap<>();
        for (Brand b : brands) {
            counts.merge(b.getGroupe(), 1, Integer::sum);
        }
        return counts;
    }

    // Returns the n groups with the most brands.
    // Ties are sorted alphabetically so the output is always the same.
    public List<Map.Entry<String, Integer>> topGroups(Map<String, Integer> countsByGroup, int n) {
        return countsByGroup.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .collect(Collectors.toList());
    }
}