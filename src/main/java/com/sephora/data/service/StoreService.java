package com.sephora.data.service;

import com.sephora.data.model.Store;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class StoreService {

    // Splits on commas that are NOT inside double quotes
    private static final String CSV_SPLIT_REGEX = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    public List<Store> loadStoresFromCsv(String filePath) throws IOException {
        List<Store> stores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip the header line

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] f = parseLine(line);
                stores.add(new Store(
                        Integer.parseInt(f[0]),   // id
                        f[1],                     // nom
                        f[2],                     // adresse
                        f[3],                     // pays
                        f[4],                     // region
                        Integer.parseInt(f[5]),   // surface
                        f[6],                     // dateOuverture
                        f[7],                     // statut
                        Integer.parseInt(f[8])    // nbEmployes
                ));
            }
        }
        return stores;
    }

    private String[] parseLine(String line) {
        // -1 keeps empty trailing fields, e.g. "a,b," gives 3 fields
        String[] raw = line.split(CSV_SPLIT_REGEX, -1);
        for (int i = 0; i < raw.length; i++) {
            raw[i] = raw[i].trim().replace("\"", "");
        }
        return raw;
    }

    public Map<String, Integer> countStoresByCountry(List<Store> stores) {
        Map<String, Integer> counts = new TreeMap<>(); // TreeMap sorts keys alphabetically
        for (Store s : stores) {
            counts.merge(s.getPays(), 1, Integer::sum);
        }
        return counts;
    }

    // Returns null if the list is empty
    public Store findOldestStore(List<Store> stores) {
        Store oldest = null;
        for (Store s : stores) {
            // ISO dates (YYYY-MM-DD) sort correctly as plain text
            if (oldest == null || s.getDateOuverture().compareTo(oldest.getDateOuverture()) < 0) {
                oldest = s;
            }
        }
        return oldest;
    }

    public List<Store> filterStoresAfter(List<Store> stores, String year) {
        int limit = Integer.parseInt(year);
        List<Store> result = new ArrayList<>();
        for (Store s : stores) {
            int openedYear = Integer.parseInt(s.getDateOuverture().substring(0, 4));
            if ("OUVERT".equals(s.getStatut()) && openedYear > limit) {
                result.add(s);
            }
        }
        return result;
    }
}