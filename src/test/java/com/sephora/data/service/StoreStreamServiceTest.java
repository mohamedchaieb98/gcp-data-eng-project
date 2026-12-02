package com.sephora.data.service;

import com.sephora.data.model.Store;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class StoreStreamServiceTest {

    private final StoreStreamService service = new StoreStreamService();

    private List<Store> sampleStores() {
        return List.of(
                new Store(1, "Paris Champs", "70 Av", "FR", "IDF", 450, "2005-03-15", "OUVERT", 65),
                new Store(2, "Lyon", "1 rue", "FR", "ARA", 300, "1998-07-01", "OUVERT", 30),
                new Store(3, "New York", "5th Ave", "US", "NY", 500, "2021-02-10", "OUVERT", 50),
                new Store(4, "Madrid", "Gran Via", "ES", "MAD", 280, "2022-09-01", "RENOVATION", 20),
                new Store(5, "Nice", "Promenade", "FR", "PACA", 120, "2010-01-01", "RENOVATION", 10),
                new Store(6, "Miami", "Ocean Dr", "US", "FL", 800, "2015-05-05", "RENOVATION", 40)
        );
    }

    @Test
    void shouldCountStoresByCountry() {
        Map<String, Long> counts = service.countStoresByCountry(sampleStores());

        // Use 3L, not 3: the values are Long, and assertEquals(3, Long) fails at runtime
        assertEquals(3L, counts.get("FR"));
        assertEquals(2L, counts.get("US"));
        assertEquals(1L, counts.get("ES"));
    }

    @Test
    void shouldFindOldestStore() {
        Optional<Store> oldest = service.findOldestStore(sampleStores());

        assertTrue(oldest.isPresent());
        assertEquals(2, oldest.get().getId()); // Lyon, 1998
    }

    @Test
    void shouldReturnEmptyOptionalWhenNoStores() {
        assertTrue(service.findOldestStore(List.of()).isEmpty());
    }

    @Test
    void shouldReturnTop5RegionsWithTiesSortedAlphabetically() {
        // Every region has one store here, so all ties: alphabetical order decides
        List<Map.Entry<String, Long>> top = service.top5Regions(sampleStores());

        assertEquals(5, top.size());
        assertEquals("ARA", top.get(0).getKey());
        assertEquals("FL", top.get(1).getKey());
    }

    @Test
    void shouldSumSurfaceByCountry() {
        Map<String, Integer> surface = service.totalSurfaceByCountry(sampleStores());

        assertEquals(870, surface.get("FR"));   // 450 + 300 + 120
        assertEquals(1300, surface.get("US"));  // 500 + 800
        assertEquals(280, surface.get("ES"));
    }

    @Test
    void shouldListRenovationStoresLargestFirst() {
        List<Store> renovation = service.renovationStoresBySurfaceDesc(sampleStores());

        assertEquals(3, renovation.size());
        assertEquals("Miami", renovation.get(0).getNom());    // 800
        assertEquals("Madrid", renovation.get(1).getNom());   // 280
        assertEquals("Nice", renovation.get(2).getNom());     // 120
    }
}