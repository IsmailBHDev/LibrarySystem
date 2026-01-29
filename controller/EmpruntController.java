package LibrarySystem.controller;

import LibrarySystem.DAL.EmpruntDAO;
import LibrarySystem.DAL.ExemplaireDAO;
import LibrarySystem.model.Emprunt;
import LibrarySystem.model.Exemplaire;
import LibrarySystem.model.Usager;

public class EmpruntController {

    private ExemplaireDAO exemplaireDAO;
    private final EmpruntDAO empruntDAO;
    private Emprunt empruntActuel;

    public EmpruntController() {
        this.exemplaireDAO = new ExemplaireDAO();
        this.empruntDAO = new EmpruntDAO();
    }

    // Initialise un emprunt pour l'usager authentifié (géré par UsagerController)
    public Emprunt demarrerEmprunt(Usager usager) {
        if (usager == null) return null;
        this.empruntActuel = new Emprunt(usager);
        return this.empruntActuel;
    }

    //Recherche un exemplaire par RFID et retourne un message d'erreur s'il y a un problème.
    public String scannerRFID(String rfid, Emprunt emprunt) {
        // Chercher l'exemplaire via la base de données
        Exemplaire ex = exemplaireDAO.RechercherParRFID(rfid);
        if (ex == null) {
            return "RFID introuvable.";
        }

        // Laisser le modèle valider l'ajout à l'emprunt (disponibilité + déduplication)
        return emprunt.validerAjoutExemplaire(ex);
    }

    public Exemplaire getExempaire(String rfid) {
        return exemplaireDAO.RechercherParRFID(rfid);
    }

    // Valide et persiste l'emprunt en base si valide
    public String finaliserEmprunt() {
        if (empruntActuel == null) {
            return "Aucun emprunt en cours.";
        }
        
        if (empruntActuel.estVide()) {
            return "Impossible de finaliser un emprunt sans exemplaire.";
        }
        
        empruntDAO.InsertEmpruntDB(empruntActuel);
        empruntActuel = null;
        return null; // Succès
    }

    // retourne l'emprunt a null
    public void cancellerEmprunt() {
        empruntActuel = null;
    }
}
