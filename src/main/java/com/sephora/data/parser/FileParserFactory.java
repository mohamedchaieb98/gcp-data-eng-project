package com.sephora.data.parser;

public class FileParserFactory {

    public static SephoraFileParser<?> getParser(String filePath) {
        String path = filePath.toLowerCase(); // "Stores.CSV" should also match
        if (path.endsWith(".csv") && path.contains("store")) {
            return new CsvStoreParser();
        }
        if (path.endsWith(".json")) {
            return new JsonProductParser();
        }
        if (path.endsWith(".xml")) {
            return new XmlMaterialParser();
        }
        throw new IllegalArgumentException("Format non supporté : " + filePath);
    }
}