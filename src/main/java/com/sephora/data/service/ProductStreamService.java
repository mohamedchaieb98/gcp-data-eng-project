package com.sephora.data.service;

import com.sephora.data.model.Product;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ProductStreamService {

    // 1. Number of products per category
    public Map<String, Long> countByCategory(List<Product> products) {
        return products.stream()
                .collect(Collectors.groupingBy(Product::getCategorie,
                        TreeMap::new, Collectors.counting()));
    }

    // 2. Number of vegan products per brand_id
    public Map<Integer, Long> veganCountByBrand(List<Product> products) {
        return products.stream()
                .filter(Product::isVegan)   // keep vegan products only
                .collect(Collectors.groupingBy(Product::getBrandId,
                        TreeMap::new, Collectors.counting()));
    }

    // 3. Average price per category
    public Map<String, Double> averagePriceByCategory(List<Product> products) {
        return products.stream()
                .collect(Collectors.groupingBy(Product::getCategorie,
                        TreeMap::new, Collectors.averagingDouble(Product::getPrix)));
    }

    // 4. The 10 most expensive products (fewer if the list is shorter)
    public List<Product> top10MostExpensive(List<Product> products) {
        return products.stream()
                .sorted(Comparator.comparingDouble(Product::getPrix).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }
}