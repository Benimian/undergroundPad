package com.esitec.undergroundpad.model;

public class Chef extends Utilisateur {
    public Chef() { this.role = Role.CHEF; }
    public Chef(int id, String nom, String prenom, String email, boolean valide) {
        super(id, nom, prenom, email, Role.CHEF, valide);
    }
    @Override
    public String getDashboardTitle() { return "Dashboard — Chef de Département"; }
}
