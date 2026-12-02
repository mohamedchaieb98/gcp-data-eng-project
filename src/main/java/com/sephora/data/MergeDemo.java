package com.sephora.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sephora.data.model.DeltaOperation;
import com.sephora.data.model.Store;
import com.sephora.data.parser.CsvStoreParser;
import com.sephora.data.service.StoreMergeService;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MergeDemo {

    public static void main(String[] args) throws Exception {
        String fullPath = args.length > 0 ? args[0] : "data/stores_full.csv";
        String deltaPath = args.length > 1 ? args[1] : "data/stores_delta.json";
        String outPath = args.length > 2 ? args[2] : "data/stores_merged.json";

        List<Store> full = new CsvStoreParser().parse(fullPath);
        ObjectMapper mapper = new ObjectMapper();
        List<DeltaOperation> delta = mapper.readValue(new File(deltaPath),
                new TypeReference<List<DeltaOperation>>() {});

        List<Store> merged = new StoreMergeService().applyDelta(full, delta);

        // Count operations by action from the delta file
        Map<String, Long> byAction = delta.stream()
                .collect(Collectors.groupingBy(DeltaOperation::getAction, Collectors.counting()));
        long inserts = byAction.getOrDefault("INSERT", 0L);
        long updates = byAction.getOrDefault("UPDATE", 0L);
        long deletes = byAction.getOrDefault("DELETE", 0L);

        System.out.println("=== Résultat du merge ===");
        System.out.println("Stores avant : " + full.size());
        System.out.println("INSERT : " + inserts);
        System.out.println("UPDATE : " + updates);
        System.out.println("DELETE : " + deletes);
        System.out.println("Stores après : " + merged.size()
                + " (" + full.size() + " + " + inserts + " - " + deletes + ")");

        // Sanity check: if this fails, some operations were not applied as expected
        long expected = full.size() + inserts - deletes;
        if (merged.size() != expected) {
            System.out.println("ATTENTION : attendu " + expected + ", obtenu " + merged.size());
        }

        // Sort by id so the output file is stable from one run to the next
        merged.sort(java.util.Comparator.comparingInt(Store::getId));
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(outPath), merged);
        System.out.println("Écrit : " + outPath);
    }
}