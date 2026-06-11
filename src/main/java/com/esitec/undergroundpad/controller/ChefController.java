package com.esitec.undergroundpad.controller;

import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.model.*;
import com.esitec.undergroundpad.util.PdfGenerator;
import java.util.*;

public class ChefController {

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private CoursDAO coursDAO = new CoursDAO();
    private SeanceDAO seanceDAO = new SeanceDAO();
    private ClasseDAO classeDAO = new ClasseDAO();

    public int countEnseignants() { return utilisateurDAO.countByRole(Role.ENSEIGNANT); }
    public int countSeances()     { return seanceDAO.countTotal(); }
    public int countCours()       { return coursDAO.countTotal(); }
    public int countClasses()     { return classeDAO.countTotal(); }
    public int countComptesEnAttente() { return utilisateurDAO.findNonValides().size(); }
    public List<Utilisateur> getComptesEnAttente() { return utilisateurDAO.findNonValides(); }
    public List<Utilisateur> getEnseignants()  { return utilisateurDAO.findByRole(Role.ENSEIGNANT); }
    public List<Utilisateur> getResponsables() { return utilisateurDAO.findByRole(Role.RESPONSABLE); }
    public List<Classe> getClasses() { return classeDAO.findAll(); }
    public List<Cours> getTousCours() { return coursDAO.findAll(); }
    public boolean validerCompte(int id) { return utilisateurDAO.validerCompte(id); }
    public boolean supprimerUtilisateur(int id) { return utilisateurDAO.supprimerUtilisateur(id); }
    public boolean updatePhoto(int userId, String path) { return utilisateurDAO.updatePhotoPath(userId, path); }

    public List<Utilisateur> getTousUtilisateurs() {
        List<Utilisateur> tous = new ArrayList<>();
        tous.addAll(utilisateurDAO.findByRole(Role.ENSEIGNANT));
        tous.addAll(utilisateurDAO.findByRole(Role.RESPONSABLE));
        tous.addAll(utilisateurDAO.findByRole(Role.CHEF));
        return tous;
    }

    public boolean assignerCours(String matiere, int enseignantId, int classeId, int volume) {
        Cours c = new Cours();
        c.setMatiere(matiere); c.setEnseignantId(enseignantId);
        c.setClasseId(classeId); c.setVolumeHoraireTotal(volume);
        return coursDAO.ajouter(c);
    }

    public boolean ajouterClasse(String nom, int responsableId) {
        Classe cl = new Classe();
        cl.setNom(nom); cl.setFiliereId(1); cl.setResponsableId(responsableId);
        return classeDAO.ajouter(cl);
    }

    public String genererFicheSuivi(int enseignantId) {
        try {
            Utilisateur ens = utilisateurDAO.findByRole(Role.ENSEIGNANT)
                .stream().filter(u -> u.getId() == enseignantId)
                .findFirst().orElse(null);
            if (ens == null) return null;
            List<Cours> cours = coursDAO.findByEnseignant(enseignantId);
            List<Seance> seances = seanceDAO.findByEnseignant(enseignantId);
            String path = System.getProperty("user.home") +
                "/Desktop/fiche_suivi_" + ens.getNom() + "_" +
                System.currentTimeMillis() + ".pdf";
            PdfGenerator.genererFicheSuivi(ens, cours, seances, path);
            return path;
        } catch (Exception e) { e.printStackTrace(); return null; }
    }
}
