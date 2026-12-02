package com.sephora.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sephora.data.client.AkeneoClient;
import com.sephora.data.client.ApiException;
import com.sephora.data.model.Product;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class ApiDemo {

    private static final Logger LOG = Logger.getLogger(ApiDemo.class.getName());

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        String outPath = "data/products_akeneo.json";

        AkeneoClient client = new AkeneoClient(baseUrl, "xxx", "yyy");
        try {
            List<Product> products = client.fetchAllProducts(50);
            new ObjectMapper().writerWithDefaultPrettyPrinter()
                    .writeValue(new File(outPath), products);
            LOG.info(products.size() + " produits écrits dans " + outPath);
        } catch (ApiException e) {  // must come before IOException: it is a subclass
            LOG.severe("Erreur API (" + e.getStatus() + ") : " + e.getMessage());
        } catch (JsonProcessingException e) {
            LOG.severe("JSON malformé : " + e.getOriginalMessage());
        } catch (IOException e) {
            LOG.severe("Erreur réseau ou fichier : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.severe("Appel interrompu");
        }
    }
}