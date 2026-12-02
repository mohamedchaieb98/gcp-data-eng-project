package com.sephora.data.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileParserFactoryTest {

    @Test
    void shouldReturnCsvStoreParserForStoreCsv() {
        assertInstanceOf(CsvStoreParser.class,
                FileParserFactory.getParser("data/stores_full.csv"));
    }

    @Test
    void shouldReturnJsonProductParserForJson() {
        assertInstanceOf(JsonProductParser.class,
                FileParserFactory.getParser("data/products_full.json"));
    }

    @Test
    void shouldReturnXmlMaterialParserForXml() {
        assertInstanceOf(XmlMaterialParser.class,
                FileParserFactory.getParser("data/materials_full.xml"));
    }

    @Test
    void shouldRejectUnsupportedFormat() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> FileParserFactory.getParser("data/brands.csv"));

        assertTrue(e.getMessage().contains("brands.csv"));
    }
}