package com.sephora.data.model;

public class Brand {

    private final int id;
    private final String nom;
    private final String groupe;
    private final String categorie;
    private final String datePartenariat; // format YYYY-MM-DD
    private final String paysOrigine;

    public Brand(int id, String nom, String groupe, String categorie,
                 String datePartenariat, String paysOrigine) {
        this.id = id;
        this.nom = nom;
        this.groupe = groupe;
        this.categorie = categorie;
        this.datePartenariat = datePartenariat;
        this.paysOrigine = paysOrigine;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getGroupe() { return groupe; }
    public String getCategorie() { return categorie; }
    public String getDatePartenariat() { return datePartenariat; }
    public String getPaysOrigine() { return paysOrigine; }

    @Override
    public String toString() {
        return "Brand{id=" + id + ", nom='" + nom + "', groupe=" + groupe
                + ", categorie=" + categorie + ", paysOrigine=" + paysOrigine + "}";
    }
}