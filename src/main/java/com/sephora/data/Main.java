package com.sephora.data;

import com.sephora.data.model.Store;
import com.sephora.data.service.StoreService;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        StoreService service = new StoreService();
        List<Store> stores = service.loadStoresFromCsv(args.length > 0 ? args[0] : "data/stores.csv");

        System.out.println("=== Magasins par pays ===");
        for (Map.Entry<String, Integer> e : service.countStoresByCountry(stores).entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue() + " magasins");
        }

        System.out.println("=== Magasin le plus ancien ===");
        Store oldest = service.findOldestStore(stores);
        if (oldest != null) {
            System.out.println(oldest.getNom() + " (ouvert le " + oldest.getDateOuverture() + ")");
        }

        System.out.println("=== Magasins ouverts après 2020 ===");
        List<Store> recent = service.filterStoresAfter(stores, "2020");
        System.out.println(recent.size() + " magasins trouvés");
    }
}