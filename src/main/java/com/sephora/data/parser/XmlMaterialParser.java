package com.sephora.data.parser;

import com.sephora.data.model.Material;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class XmlMaterialParser implements SephoraFileParser<Material> {

    @Override
    public List<Material> parse(String filePath) throws IOException, XMLStreamException {
        List<Material> materials = new ArrayList<>();

        try (FileInputStream in = new FileInputStream(filePath)) {
            XMLStreamReader reader = XMLInputFactory.newInstance().createXMLStreamReader(in);
            try {
                while (reader.hasNext()) {
                    int event = reader.next();
                    if (event == XMLStreamConstants.START_ELEMENT
                            && "material".equals(reader.getLocalName())) {
                        materials.add(readMaterial(reader));
                    }
                }
            } finally {
                reader.close(); // releases the parser; does not close the file stream
            }
        }
        return materials;
    }

    // Called right after <material> is read; consumes events up to </material>
    private Material readMaterial(XMLStreamReader reader) throws XMLStreamException {
        int id = 0;
        int productId = 0;
        String matiere = "";
        String fournisseur = "";
        String certification = "none";

        while (reader.hasNext()) {
            int event = reader.next();
            if (event == XMLStreamConstants.START_ELEMENT) {
                String name = reader.getLocalName();
                String text = reader.getElementText().trim(); // reads the child's text
                switch (name) {
                    case "id":            id = Integer.parseInt(text); break;
                    case "product_id":    productId = Integer.parseInt(text); break;
                    case "matiere":       matiere = text; break;
                    case "fournisseur":   fournisseur = text; break;
                    case "certification": certification = text.isEmpty() ? "none" : text; break;
                    default: break; // ignore unknown elements
                }
            } else if (event == XMLStreamConstants.END_ELEMENT
                    && "material".equals(reader.getLocalName())) {
                break;
            }
        }
        return new Material(id, productId, matiere, fournisseur, certification);
    }
}