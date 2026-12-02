package com.sephora.data.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StoreTest {

    private Store createStore() {
        return new Store(1, "Sephora Paris Champs-Elysees",
                "70 Av. des Champs-Elysees", "FR", "Ile-de-France",
                450, "2005-03-15", "OUVERT", 65);
    }

    @Test
    void shouldCreateStoreWithAllFields() {
        Store store = createStore();

        assertEquals(1, store.getId());
        assertEquals("FR", store.getPays());
        assertEquals("OUVERT", store.getStatut());
    }

    @Test
    void shouldReturnSurfaceAndEmployeeCount() {
        Store store = createStore();

        assertEquals(450, store.getSurface());
        assertEquals(65, store.getNbEmployes());
    }

    @Test
    void shouldReturnOpeningDate() {
        Store store = createStore();

        assertEquals("2005-03-15", store.getDateOuverture());
    }

    @Test
    void toStringShouldContainStoreName() {
        Store store = createStore();

        assertTrue(store.toString().contains("Sephora Paris Champs-Elysees"));
    }
}