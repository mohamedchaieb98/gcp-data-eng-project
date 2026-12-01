package com.sephora.data.service;

import com.sephora.data.model.Store;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StoreServiceTest {

    private final StoreService service = new StoreService();

    @TempDir
    Path tempDir;

    private List<Store> sampleStores() {
        return List.of(
                new Store(1, "Paris Champs", "70 Av", "FR", "IDF", 450, "2005-03-15", "OUVERT", 65),
                new Store(2, "Lyon", "1 rue", "FR", "ARA", 300, "1998-07-01", "OUVERT", 30),
                new Store(3, "New York", "5th Ave", "US", "NY", 500, "2021-02-10", "OUVERT", 50),
                new Store(4, "Madrid", "Gran Via", "ES", "MAD", 280, "2022-09-01", "FERME", 20)
        );
    }

    @Test
    void shouldLoadStoresFromCsvSkippingHeaderAndQuotes() throws Exception {
        Path csv = tempDir.resolve("stores.csv");
        Files.write(csv, List.of(
                "id,nom,adresse,pays,region,surface,dateOuverture,statut,nbEmployes",
                "1,\"Sephora Paris\",\"70 Av. des Champs, Paris\",FR,IDF,450,2005-03-15,OUVERT,65"
        ));

        List<Store> stores = service.loadStoresFromCsv(csv.toString());

        assertEquals(1, stores.size());
        assertEquals("Sephora Paris", stores.get(0).getNom());
        assertEquals("70 Av. des Champs, Paris", stores.get(0).getAdresse());
        assertEquals(65, stores.get(0).getNbEmployes());
    }

    @Test
    void shouldCountStoresByCountry() {
        Map<String, Integer> counts = service.countStoresByCountry(sampleStores());

        assertEquals(2, counts.get("FR"));
        assertEquals(1, counts.get("US"));
        assertEquals(1, counts.get("ES"));
    }

    @Test
    void shouldFindOldestStore() {
        Store oldest = service.findOldestStore(sampleStores());

        assertEquals(2, oldest.getId()); // Lyon, opened 1998
    }

    @Test
    void shouldReturnNullWhenNoStoreForOldest() {
        assertNull(service.findOldestStore(List.of()));
    }

    @Test
    void shouldExcludeStoresOpenedInTheGivenYear() {
        // "après 2021" means strictly after 2021: New York (2021) is excluded
        List<Store> result = service.filterStoresAfter(sampleStores(), "2021");

        assertTrue(result.isEmpty());
    }
}