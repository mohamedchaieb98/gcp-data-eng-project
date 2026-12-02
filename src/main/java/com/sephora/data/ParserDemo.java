package com.sephora.data;

import com.sephora.data.parser.FileParserFactory;
import com.sephora.data.parser.SephoraFileParser;

import java.util.List;

public class ParserDemo {

    public static void main(String[] args) throws Exception {
        String[] files = args.length > 0 ? args : new String[] {
                "data/stores_full.csv",
                "data/products_full.json",
                "data/materials_full.xml"
        };

        for (String file : files) {
            SephoraFileParser<?> parser = FileParserFactory.getParser(file);
            List<?> records = parser.parse(file);
            System.out.println(file + " -> " + parser.getClass().getSimpleName()
                    + " : " + records.size() + " enregistrements");
        }
    }
}