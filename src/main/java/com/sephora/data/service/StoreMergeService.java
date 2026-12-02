package com.sephora.data.service;

import com.sephora.data.model.DeltaOperation;
import com.sephora.data.model.Store;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoreMergeService {

    public List<Store> applyDelta(List<Store> fullData, List<DeltaOperation> delta) {
        Map<Integer, Store> storeMap = new LinkedHashMap<>();
        for (Store s : fullData) {
            storeMap.put(s.getId(), s);
        }

        // Operations must run in chronological order, or an UPDATE could run before its INSERT
        List<DeltaOperation> ordered = new ArrayList<>(delta);
        ordered.sort(Comparator.comparing(DeltaOperation::getTimestamp));

        for (DeltaOperation op : ordered) {
            Map<String, Object> f = op.getFields();
            int id = toInt(f.get("id"));

            switch (op.getAction()) {
                case "INSERT":
                    if (storeMap.containsKey(id)) {
                        throw new IllegalStateException("INSERT on existing store id " + id);
                    }
                    // Start from an empty store, then fill in the fields from the delta
                    Store blank = new Store(id, "", "", "", "", 0, "", "", 0);
                    storeMap.put(id, applyFields(blank, f));
                    break;

                case "UPDATE":
                    Store existing = storeMap.get(id);
                    if (existing == null) {
                        throw new IllegalStateException("UPDATE on unknown store id " + id);
                    }
                    storeMap.put(id, applyFields(existing, f));
                    break;

                case "DELETE":
                    storeMap.remove(id);
                    break;

                default:
                    throw new IllegalArgumentException("Unknown action: " + op.getAction());
            }
        }
        return new ArrayList<>(storeMap.values());
    }

    // Builds a new Store: each field comes from the delta if present, otherwise from the base.
    // Accepts both camelCase and snake_case keys, as the delta file uses snake_case.
    private Store applyFields(Store base, Map<String, Object> f) {
        return new Store(
                base.getId(),
                text(f, base.getNom(), "nom"),
                text(f, base.getAdresse(), "adresse"),
                text(f, base.getPays(), "pays"),
                text(f, base.getRegion(), "region"),
                integer(f, base.getSurface(), "surface"),
                text(f, base.getDateOuverture(), "dateOuverture", "date_ouverture"),
                text(f, base.getStatut(), "statut"),
                integer(f, base.getNbEmployes(), "nbEmployes", "nb_employes"));
    }

    // Returns the first non-null value among the given keys, or null
    private static Object lookup(Map<String, Object> f, String... keys) {
        for (String key : keys) {
            Object v = f.get(key);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    private static String text(Map<String, Object> f, String fallback, String... keys) {
        Object v = lookup(f, keys);
        return v == null ? fallback : v.toString();
    }

    private static int integer(Map<String, Object> f, int fallback, String... keys) {
        Object v = lookup(f, keys);
        return v == null ? fallback : toInt(v);
    }

    private static int toInt(Object v) {
        return v instanceof Number ? ((Number) v).intValue() : Integer.parseInt(v.toString().trim());
    }
}