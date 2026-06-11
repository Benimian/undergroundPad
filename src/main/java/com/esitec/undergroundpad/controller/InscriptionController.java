package com.esitec.undergroundpad.controller;

import com.esitec.undergroundpad.dao.UtilisateurDAO;
import com.esitec.undergroundpad.model.*;

public class InscriptionController {

    private UtilisateurDAO dao = new UtilisateurDAO();

    public boolean inscrire(String nom, String prenom,
            String email, String motDePasse, Role role) {
        Utilisateur u = switch (role) {
            case ENSEIGNANT -> new Enseignant();
            case RESPONSABLE -> new ResponsableClasse();
            default -> new Enseignant();
        };
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        u.setRole(role);
        return dao.inscrire(u, motDePasse);
    }
}
