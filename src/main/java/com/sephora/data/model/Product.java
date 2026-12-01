package com.sephora.data.model;

import java.math.BigDecimal;

public class Product {

    private final int id;
    private final String nom;
    private final int brandId;
    private final String categorie;
    private final String sousCategorie;
    private final BigDecimal prix;
    private final String dateLancement; // format YYYY-MM-DD
    private final boolean isVegan;
    private final boolean isBio;

    public Product(int id, String nom, int brandId, String categorie, String sousCategorie,
                   BigDecimal prix, String dateLancement, boolean isVegan, boolean isBio) {
        this.id = id;
        this.nom = nom;
        this.brandId = brandId;
        this.categorie = categorie;
        this.sousCategorie = sousCategorie;
        this.prix = prix;
        this.dateLancement = dateLancement;
        this.isVegan = isVegan;
        this.isBio = isBio;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public int getBrandId() { return brandId; }
    public String getCategorie() { return categorie; }
    public String getSousCategorie() { return sousCategorie; }
    public BigDecimal getPrix() { return prix; }
    public String getDateLancement() { return dateLancement; }
    public boolean isVegan() { return isVegan; }
    public boolean isBio() { return isBio; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", nom='" + nom + "', brandId=" + brandId
                + ", prix=" + prix + ", vegan=" + isVegan + ", bio=" + isBio + "}";
    }
}