package com.sephora.data.service;

public final class CsvUtils {

    // Splits on commas that are NOT inside double quotes
    private static final String CSV_SPLIT_REGEX = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    private CsvUtils() {
        // utility class: no instances
    }

    public static String[] parseLine(String line) {
        String[] raw = line.split(CSV_SPLIT_REGEX, -1);
        for (int i = 0; i < raw.length; i++) {
            raw[i] = raw[i].trim().replace("\"", "");
        }
        return raw;
    }
}