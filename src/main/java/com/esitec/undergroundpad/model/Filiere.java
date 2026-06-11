package com.esitec.undergroundpad.model;

public class Filiere {
    private int id;
    private String nom;
    private int chefId;

    public Filiere() {}
    public Filiere(int id, String nom, int chefId) {
        this.id = id; this.nom = nom; this.chefId = chefId;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getChefId() { return chefId; }
    public void setChefId(int chefId) { this.chefId = chefId; }
    @Override public String toString() { return nom; }
}
