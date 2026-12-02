package com.sephora.data.parser;

import com.sephora.data.model.Store;
import com.sephora.data.service.CsvUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvStoreParser implements SephoraFileParser<Store> {

    @Override
    public List<Store> parse(String filePath) throws IOException {
        List<Store> stores = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            reader.readLine(); // skip the header

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] f = CsvUtils.parseLine(line);
                stores.add(new Store(
                        Integer.parseInt(f[0]),  // id
                        f[1],                    // nom
                        f[2],                    // adresse
                        f[3],                    // pays
                        f[4],                    // region
                        Integer.parseInt(f[5]),  // surface
                        f[6],                    // dateOuverture
                        f[7],                    // statut
                        Integer.parseInt(f[8])   // nbEmployes
                ));
            }
        }
        return stores;
    }
}