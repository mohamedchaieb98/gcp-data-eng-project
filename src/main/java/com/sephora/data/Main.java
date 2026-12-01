package com.sephora.data;

import com.sephora.data.model.Brand;
import com.sephora.data.model.Material;
import com.sephora.data.model.Product;
import com.sephora.data.model.Store;
import com.sephora.data.parser.JsonProductParser;
import com.sephora.data.parser.XmlMaterialParser;
import com.sephora.data.service.BrandService;
import com.sephora.data.service.MaterialStreamService;
import com.sephora.data.service.ProductStreamService;
import com.sephora.data.service.StoreService;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        StoreService service = new StoreService();
        List<Store> stores = service.loadStoresFromCsv(args.length > 0 ? args[0] : "data/stores.csv");

        System.out.println("=== Magasins par pays ===");
        for (Map.Entry<String, Integer> e : service.countStoresByCountry(stores).entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue() + " magasins");
        }

        System.out.println("=== Magasin le plus ancien ===");
        Store oldest = service.findOldestStore(stores);
        if (oldest != null) {
            System.out.println(oldest.getNom() + " (ouvert le " + oldest.getDateOuverture() + ")");
        }

        System.out.println("=== Magasins ouverts après 2020 ===");
        List<Store> recent = service.filterStoresAfter(stores, "2020");
        System.out.println(recent.size() + " magasins trouvés");

        BrandService brandService = new BrandService();
        List<Brand> brands = brandService.loadBrandsFromCsv(
                args.length > 1 ? args[1] : "data/brands.csv");

        System.out.println("=== Marques par catégorie ===");
        for (Map.Entry<String, Integer> e : brandService.countBrandsByCategory(brands).entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue() + " marques");
        }

        System.out.println("=== Top 3 groupes par nombre de marques ===");
        Map<String, Integer> byGroup = brandService.countBrandsByGroup(brands);
        for (Map.Entry<String, Integer> e : brandService.topGroups(byGroup, 3)) {
            System.out.println(e.getKey() + " : " + e.getValue() + " marques");
        }

        JsonProductParser productParser = new JsonProductParser();
        List<Product> products = productParser.parse(
                args.length > 2 ? args[2] : "data/products_full.json");
        ProductStreamService productStats = new ProductStreamService();

        System.out.println("=== Produits par catégorie ===");
        productStats.countByCategory(products)
                .forEach((cat, n) -> System.out.println(cat + " : " + n + " produits"));

        System.out.println("=== Produits vegan par marque ===");
        productStats.veganCountByBrand(products)
                .forEach((brandId, n) -> System.out.println("brand " + brandId + " : " + n + " vegan"));

        System.out.println("=== Prix moyen par catégorie ===");
        productStats.averagePriceByCategory(products)
                .forEach((cat, avg) -> System.out.printf("%s : %.2f €%n", cat, avg));

        System.out.println("=== Top 10 des produits les plus chers ===");
        for (Product p : productStats.top10MostExpensive(products)) {
            System.out.println(p.getNom() + " : " + p.getPrix() + " €");
        }

        XmlMaterialParser materialParser = new XmlMaterialParser();
        List<Material> materials = materialParser.parse(
                args.length > 3 ? args[3] : "data/materials_full.xml");
        MaterialStreamService materialStats = new MaterialStreamService();

        System.out.println("=== Composants par certification ===");
        materialStats.countByCertification(materials)
                .forEach((cert, n) -> System.out.println(cert + " : " + n));

        System.out.println("=== Top 5 matières (par nombre de produits) ===");
        for (Map.Entry<String, Long> e : materialStats.top5MaterialsByProducts(materials)) {
            System.out.println(e.getKey() + " : " + e.getValue() + " produits");
        }

        System.out.println("=== Top 5 fournisseurs ===");
        for (Map.Entry<String, Long> e : materialStats.top5Suppliers(materials)) {
            System.out.println(e.getKey() + " : " + e.getValue() + " composants");
        }
    }
}