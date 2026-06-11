package com.esitec.undergroundpad.model;

public class Cours {
    private int id;
    private String matiere;
    private int enseignantId;
    private int classeId;
    private int volumeHoraireTotal;
    // Pour affichage
    private String nomEnseignant;
    private String nomClasse;

    public Cours() {}
    public Cours(int id, String matiere, int enseignantId, int classeId, int volumeHoraireTotal) {
        this.id = id; this.matiere = matiere;
        this.enseignantId = enseignantId; this.classeId = classeId;
        this.volumeHoraireTotal = volumeHoraireTotal;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMatiere() { return matiere; }
    public void setMatiere(String matiere) { this.matiere = matiere; }
    public int getEnseignantId() { return enseignantId; }
    public void setEnseignantId(int enseignantId) { this.enseignantId = enseignantId; }
    public int getClasseId() { return classeId; }
    public void setClasseId(int classeId) { this.classeId = classeId; }
    public int getVolumeHoraireTotal() { return volumeHoraireTotal; }
    public void setVolumeHoraireTotal(int v) { this.volumeHoraireTotal = v; }
    public String getNomEnseignant() { return nomEnseignant; }
    public void setNomEnseignant(String n) { this.nomEnseignant = n; }
    public String getNomClasse() { return nomClasse; }
    public void setNomClasse(String n) { this.nomClasse = n; }
    @Override public String toString() { return matiere + " — " + nomClasse; }
}
