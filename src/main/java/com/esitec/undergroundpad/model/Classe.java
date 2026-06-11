package com.esitec.undergroundpad.model;

public class Classe {
    private int id;
    private String nom;
    private int filiereId;
    private int responsableId;

    public Classe() {}
    public Classe(int id, String nom, int filiereId, int responsableId) {
        this.id = id; this.nom = nom;
        this.filiereId = filiereId; this.responsableId = responsableId;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getFiliereId() { return filiereId; }
    public void setFiliereId(int filiereId) { this.filiereId = filiereId; }
    public int getResponsableId() { return responsableId; }
    public void setResponsableId(int responsableId) { this.responsableId = responsableId; }
    @Override public String toString() { return nom; }
}
