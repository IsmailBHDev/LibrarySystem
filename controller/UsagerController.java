package LibrarySystem.controller;

import LibrarySystem.DAL.UsagerDAO;
import LibrarySystem.model.Usager;

public class UsagerController {

    private Usager usagerActuel;
    private UsagerDAO usagerDAO;

    public UsagerController() {
        this.usagerDAO = new UsagerDAO();
    }

    public String authentifier(String compte, String pin) {
        // Validate inputs using model methods
        Usager usagerTemp = new Usager(compte, pin);
        
        String erreur = usagerTemp.validerIdentifiants();
        if (erreur != null) {
            return erreur;
        }
        
        // Authentification via DAO
        Usager usagerDB = usagerDAO.authentifier(compte, pin);
        if (usagerDB != null) {
            this.usagerActuel = usagerDB;
            return null; // Success
        }
        
        return "Les identifiants sont incorrects.";
    }

    public Usager getUsagerActuel() {
        return usagerActuel;
    }
}

