package com.sephora.data.model;

public class Material {

    private final int id;
    private final int productId;
    private final String matiere;
    private final String fournisseur;
    private final String certification; // bio, vegan, cruelty-free, or none

    public Material(int id, int productId, String matiere,
                    String fournisseur, String certification) {
        this.id = id;
        this.productId = productId;
        this.matiere = matiere;
        this.fournisseur = fournisseur;
        this.certification = certification;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public String getMatiere() { return matiere; }
    public String getFournisseur() { return fournisseur; }
    public String getCertification() { return certification; }

    @Override
    public String toString() {
        return "Material{id=" + id + ", productId=" + productId
                + ", matiere='" + matiere + "', fournisseur='" + fournisseur
                + "', certification=" + certification + "}";
    }
}