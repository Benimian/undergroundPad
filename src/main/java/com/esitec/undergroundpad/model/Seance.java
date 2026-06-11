package com.esitec.undergroundpad.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Seance {
    public enum Statut { EN_ATTENTE, VALIDEE, REJETEE }

    private int id;
    private int coursId;
    private LocalDate dateSeance;
    private LocalTime heureDebut;
    private int duree;
    private String contenu;
    private String observations;
    private Statut statut;
    private String commentaireRejet;
    // Pour affichage
    private String matiereNom;
    private String classeNom;

    public Seance() { this.statut = Statut.EN_ATTENTE; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCoursId() { return coursId; }
    public void setCoursId(int coursId) { this.coursId = coursId; }
    public LocalDate getDateSeance() { return dateSeance; }
    public void setDateSeance(LocalDate dateSeance) { this.dateSeance = dateSeance; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public String getCommentaireRejet() { return commentaireRejet; }
    public void setCommentaireRejet(String c) { this.commentaireRejet = c; }
    public String getMatiereNom() { return matiereNom; }
    public void setMatiereNom(String m) { this.matiereNom = m; }
    public String getClasseNom() { return classeNom; }
    public void setClasseNom(String c) { this.classeNom = c; }
}
