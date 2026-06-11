package com.esitec.undergroundpad.controller;

import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.model.*;
import java.util.List;

public class EnseignantController {

    private int enseignantId;
    private CoursDAO coursDAO = new CoursDAO();
    private SeanceDAO seanceDAO = new SeanceDAO();

    public EnseignantController(int enseignantId) {
        this.enseignantId = enseignantId;
    }

    public List<Cours> getMesCours() {
        return coursDAO.findByEnseignant(enseignantId);
    }

    public List<Seance> getMesSeances() {
        return seanceDAO.findByEnseignant(enseignantId);
    }

    public boolean ajouterSeance(Seance s) {
        return seanceDAO.ajouter(s);
    }

    public boolean modifierSeance(Seance s) {
        return seanceDAO.modifier(s);
    }
}
