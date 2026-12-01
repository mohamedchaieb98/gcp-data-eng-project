package com.sephora.data.parser;

import com.sephora.data.model.Material;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class XmlMaterialParserTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldParseMaterialsFromXml() throws Exception {
        Path xml = tempDir.resolve("materials.xml");
        Files.write(xml, List.of(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                "<materials>",
                "  <material>",
                "    <id>1</id>",
                "    <product_id>10</product_id>",
                "    <matiere>Glycerin</matiere>",
                "    <fournisseur>ChemCo</fournisseur>",
                "    <certification>vegan</certification>",
                "  </material>",
                "  <material>",
                "    <id>2</id>",
                "    <product_id>10</product_id>",
                "    <matiere>Beeswax</matiere>",
                "    <fournisseur>BeeCo</fournisseur>",
                "    <certification></certification>",
                "  </material>",
                "</materials>"
        ));

        List<Material> materials = new XmlMaterialParser().parse(xml.toString());

        assertEquals(2, materials.size());
        assertEquals("Glycerin", materials.get(0).getMatiere());
        assertEquals(10, materials.get(0).getProductId());
        assertEquals("vegan", materials.get(0).getCertification());
        // Empty certification becomes "none"
        assertEquals("none", materials.get(1).getCertification());
    }
}