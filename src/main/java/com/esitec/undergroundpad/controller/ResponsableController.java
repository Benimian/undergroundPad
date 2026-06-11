package com.esitec.undergroundpad.controller;

import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.model.*;
import java.util.List;

public class ResponsableController {

    private int responsableId;
    private SeanceDAO seanceDAO = new SeanceDAO();
    private ClasseDAO classeDAO = new ClasseDAO();

    public ResponsableController(int responsableId) {
        this.responsableId = responsableId;
    }

    public Classe getMaClasse() {
        return classeDAO.findByResponsable(responsableId);
    }

    public List<Seance> getSeancesClasse() {
        Classe cl = getMaClasse();
        if (cl == null) return List.of();
        return seanceDAO.findByClasse(cl.getId());
    }

    public boolean validerSeance(int seanceId) {
        return seanceDAO.valider(seanceId);
    }

    public boolean rejeterSeance(int seanceId, String commentaire) {
        return seanceDAO.rejeter(seanceId, commentaire);
    }
}
