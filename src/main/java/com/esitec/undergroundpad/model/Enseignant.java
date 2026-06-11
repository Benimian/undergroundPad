package com.esitec.undergroundpad.model;

public class Enseignant extends Utilisateur {
    public Enseignant() { this.role = Role.ENSEIGNANT; }
    public Enseignant(int id, String nom, String prenom, String email, boolean valide) {
        super(id, nom, prenom, email, Role.ENSEIGNANT, valide);
    }
    @Override
    public String getDashboardTitle() { return "Dashboard — Enseignant"; }
}
