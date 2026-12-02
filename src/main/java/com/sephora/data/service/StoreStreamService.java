package com.sephora.data.service;

import com.sephora.data.model.Store;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class StoreStreamService {

    // 1. Number of stores per country, sorted by country code
    public Map<String, Long> countStoresByCountry(List<Store> stores) {
        return stores.stream()
                .collect(Collectors.groupingBy(
                        Store::getPays,
                        TreeMap::new,              // sorted map
                        Collectors.counting()));   // returns Long, not int
    }

    // 2. Oldest store by opening date. Optional because the list may be empty.
    public Optional<Store> findOldestStore(List<Store> stores) {
        return stores.stream()
                .min(Comparator.comparing(Store::getDateOuverture));
    }

    // 3. Top 5 regions by number of stores
    public List<Map.Entry<String, Long>> top5Regions(List<Store> stores) {
        return stores.stream()
                .collect(Collectors.groupingBy(Store::getRegion, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(5)
                .collect(Collectors.toList());
    }

    // 4. Total surface per country
    public Map<String, Integer> totalSurfaceByCountry(List<Store> stores) {
        return stores.stream()
                .collect(Collectors.groupingBy(
                        Store::getPays,
                        TreeMap::new,
                        Collectors.summingInt(Store::getSurface)));
    }

    // 5. Stores under renovation, largest first
    public List<Store> renovationStoresBySurfaceDesc(List<Store> stores) {
        return stores.stream()
                .filter(s -> "RENOVATION".equals(s.getStatut()))
                .sorted(Comparator.comparingInt(Store::getSurface).reversed())
                .collect(Collectors.toList());
    }
}