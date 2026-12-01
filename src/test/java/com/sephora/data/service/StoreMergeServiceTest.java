package com.sephora.data.service;

import com.sephora.data.model.DeltaOperation;
import com.sephora.data.model.Store;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StoreMergeServiceTest {

    private final StoreMergeService service = new StoreMergeService();

    private List<Store> baseStores() {
        return List.of(
                new Store(1, "Paris", "70 Av", "FR", "IDF", 450, "2005-03-15", "OUVERT", 65),
                new Store(2, "Lyon", "1 rue", "FR", "ARA", 300, "1998-07-01", "OUVERT", 30)
        );
    }

    private DeltaOperation op(String action, String ts, Map<String, Object> fields) {
        DeltaOperation op = new DeltaOperation();
        op.setAction(action);
        op.setTimestamp(ts);
        op.setFields(fields);
        return op;
    }

    @Test
    void insertShouldAddNewStore() {
        DeltaOperation insert = op("INSERT", "2026-01-01T10:00:00", Map.of(
                "id", 3, "nom", "Nice", "adresse", "Promenade", "pays", "FR",
                "region", "PACA", "surface", 120, "dateOuverture", "2010-01-01",
                "statut", "OUVERT", "nbEmployes", 10));

        List<Store> result = service.applyDelta(baseStores(), List.of(insert));

        assertEquals(3, result.size());
        Store nice = result.stream().filter(s -> s.getId() == 3).findFirst().orElseThrow();
        assertEquals("Nice", nice.getNom());
        assertEquals(120, nice.getSurface());
    }

    @Test
    void updateShouldChangeOnlyFieldsPresentInDelta() {
        DeltaOperation update = op("UPDATE", "2026-01-01T10:00:00", Map.of(
                "id", 1, "statut", "RENOVATION"));

        List<Store> result = service.applyDelta(baseStores(), List.of(update));

        Store paris = result.stream().filter(s -> s.getId() == 1).findFirst().orElseThrow();
        assertEquals("RENOVATION", paris.getStatut()); // changed
        assertEquals("Paris", paris.getNom());         // unchanged
        assertEquals(450, paris.getSurface());         // unchanged
        assertEquals(2, result.size());
    }

    @Test
    void deleteShouldRemoveStore() {
        DeltaOperation delete = op("DELETE", "2026-01-01T10:00:00", Map.of("id", 2));

        List<Store> result = service.applyDelta(baseStores(), List.of(delete));

        assertEquals(1, result.size());
        assertTrue(result.stream().noneMatch(s -> s.getId() == 2));
    }

    @Test
    void shouldApplyOperationsInTimestampOrder() {
        // Listed in reverse order: the UPDATE must still run after the INSERT
        DeltaOperation update = op("UPDATE", "2026-01-02T00:00:00", Map.of("id", 3, "surface", 200));
        DeltaOperation insert = op("INSERT", "2026-01-01T00:00:00", Map.of(
                "id", 3, "nom", "Nice", "adresse", "Promenade", "pays", "FR",
                "region", "PACA", "surface", 120, "dateOuverture", "2010-01-01",
                "statut", "OUVERT", "nbEmployes", 10));

        List<Store> result = service.applyDelta(baseStores(), List.of(update, insert));

        Store nice = result.stream().filter(s -> s.getId() == 3).findFirst().orElseThrow();
        assertEquals(200, nice.getSurface());
    }

    @Test
    void shouldNotModifyOriginalList() {
        List<Store> base = baseStores();
        service.applyDelta(base, List.of(
                op("DELETE", "2026-01-01T00:00:00", Map.of("id", 1))));

        assertEquals(2, base.size()); // the input list is untouched
    }

    @Test
    void updateOnUnknownStoreShouldFail() {
        DeltaOperation update = op("UPDATE", "2026-01-01T00:00:00", Map.of("id", 99, "statut", "FERME"));

        assertThrows(IllegalStateException.class,
                () -> service.applyDelta(baseStores(), List.of(update)));
    }
}