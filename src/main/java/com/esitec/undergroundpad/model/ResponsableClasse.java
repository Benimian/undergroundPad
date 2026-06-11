package com.esitec.undergroundpad.model;

public class ResponsableClasse extends Utilisateur {
    public ResponsableClasse() { this.role = Role.RESPONSABLE; }
    public ResponsableClasse(int id, String nom, String prenom, String email, boolean valide) {
        super(id, nom, prenom, email, Role.RESPONSABLE, valide);
    }
    @Override
    public String getDashboardTitle() { return "Dashboard — Responsable de Classe"; }
}
