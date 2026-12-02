package com.sephora.data.service;

import com.sephora.data.model.Material;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class MaterialStreamService {

    // 1. Number of components per certification (bio, vegan, cruelty-free, none)
    public Map<String, Long> countByCertification(List<Material> materials) {
        return materials.stream()
                .collect(Collectors.groupingBy(Material::getCertification,
                        TreeMap::new, Collectors.counting()));
    }

    // 2. Number of distinct products using each material, highest first, top 5
    public List<Map.Entry<String, Long>> top5MaterialsByProducts(List<Material> materials) {
        Map<String, Long> productsPerMatiere = materials.stream()
                .collect(Collectors.groupingBy(Material::getMatiere, TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.mapping(Material::getProductId, Collectors.toSet()),
                                (Set<Integer> ids) -> (long) ids.size())));
        return top(productsPerMatiere, 5);
    }

    // 3. Number of components supplied by each supplier, top 5
    public List<Map.Entry<String, Long>> top5Suppliers(List<Material> materials) {
        Map<String, Long> perSupplier = materials.stream()
                .collect(Collectors.groupingBy(Material::getFournisseur, Collectors.counting()));
        return top(perSupplier, 5);
    }

    // Shared helper: sort by count descending, then by name, keep n entries
    private List<Map.Entry<String, Long>> top(Map<String, Long> counts, int n) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .collect(Collectors.toList());
    }
}