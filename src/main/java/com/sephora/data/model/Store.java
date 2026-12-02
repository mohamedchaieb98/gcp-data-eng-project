package com.sephora.data.model;

public class Store {

    private final int id;
    private final String nom;
    private final String adresse;
    private final String pays;
    private final String region;
    private final int surface;
    private final String dateOuverture; // format YYYY-MM-DD
    private final String statut;
    private final int nbEmployes;

    public Store(int id, String nom, String adresse, String pays, String region,
                 int surface, String dateOuverture, String statut, int nbEmployes) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.pays = pays;
        this.region = region;
        this.surface = surface;
        this.dateOuverture = dateOuverture;
        this.statut = statut;
        this.nbEmployes = nbEmployes;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getAdresse() { return adresse; }
    public String getPays() { return pays; }
    public String getRegion() { return region; }
    public int getSurface() { return surface; }
    public String getDateOuverture() { return dateOuverture; }
    public String getStatut() { return statut; }
    public int getNbEmployes() { return nbEmployes; }

    @Override
    public String toString() {
        return "Store{id=" + id + ", nom='" + nom + "', pays=" + pays
                + ", region=" + region + ", statut=" + statut + "}";
    }
}