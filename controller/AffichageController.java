package LibrarySystem.controller;

import LibrarySystem.DAL.ExemplaireDAO;
import LibrarySystem.model.Emprunt;
import LibrarySystem.model.Exemplaire;
import LibrarySystem.model.Livre;
import LibrarySystem.view.AccueilFrame;
import LibrarySystem.view.LoginFrame;
import LibrarySystem.view.ScannerFrame;
import LibrarySystem.view.SummaryFrame;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import LibrarySystem.controller.EmpruntController;
import LibrarySystem.controller.UsagerController;

public class AffichageController {

    private final EmpruntController empruntController;
    private final UsagerController usagerController;

    public AffichageController() {
        this.empruntController = new EmpruntController();
        this.usagerController = new UsagerController();
    }

    //affichage de la view accueil
    public void showAccueil() {
        new AccueilFrame(this);
    }

    //afficahge de la page de connexion
    public void showLogin(JFrame from) {
        if (from != null) from.dispose();
        new LoginFrame(this);
    }

    //affichage de lka vue the scan d'exemplaire pour un emprunt
    public void showScanner(JFrame from, Emprunt emprunt) {
        if (from != null) from.dispose();
        new ScannerFrame(this, emprunt);
    }

    //Affichage du sommaire de l'emprunt
    public void showSummary(JFrame from, Emprunt emprunt ) {
        if (from != null) from.dispose();
        new SummaryFrame(emprunt, this);
    }

    //Methode suite à des évènements dans les vues

    public void afficherLogin(JFrame from) { showLogin(from); }

    public void ConnecterUsager(String compte, String pin, JFrame from) {
        String error = usagerController.authentifier(compte, pin);
        if (error == null) {
            Emprunt emprunt = empruntController.demarrerEmprunt(usagerController.getUsagerActuel());
            showScanner(from, emprunt);
        } else {
            JOptionPane.showMessageDialog(from, error, "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Exemplaire ScannerRFID(String code, JFrame from, Emprunt emprunt) {
        // Vérifier s'il y a une erreur
        String error = empruntController.scannerRFID(code, emprunt);
        if (error != null) {
            JOptionPane.showMessageDialog(from, error, "Erreur", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        // Si pas d'erreur, récupérer l'exemplaire et l'ajouter
        Exemplaire ex = empruntController.getExempaire(code);
        if (ex != null) {
            emprunt.ajouterExemplaire(ex);
            Livre livre = ex.getLivre();
            String info = code + " – " + livre.getTitre()
                    + " (" + livre.getAuteur()
                    + ", " + livre.getEdition()
                    + ", " + livre.getAnneeParution()
                    + ", " + livre.getPages() + " pages)";
            JOptionPane.showMessageDialog(from, "Exemplaire ajouté: " + info);
            return ex;
        }
        return null;
    }

    public void terminerEmprunt(JFrame from, Emprunt emprunt) {
        // Vérifier si l'emprunt est vide
        if (emprunt.estVide()) {
            JOptionPane.showMessageDialog(
                    from,
                    "Vous devez sélectionner au moins un livre avant de terminer.",
                    "Emprunt vide",
                    JOptionPane.ERROR_MESSAGE
            );
            return; // Ne pas continuer
        }

        // Finaliser l'emprunt (avec validation)
        String error = empruntController.finaliserEmprunt();
        if (error != null) {
            JOptionPane.showMessageDialog(from, error, "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Affichage du message de confirmation de l'emprunt
        JOptionPane.showMessageDialog(
                from,
                "L'emprunt a été sauvegardé avec succès!",
                "Emprunt confirmé",
                JOptionPane.INFORMATION_MESSAGE
        );

        // on demande a l'utilisateur s'il veux sont recu ou se déconnecter
        String[] options = {"Voir le reçu", "Se déconnecter"};
        int response = JOptionPane.showOptionDialog(
                from,
                "Que souhaitez-vous faire?",
                "Options",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (response == 0) { // Voir le reçu - afficher le sommaire
            showSummary(from, emprunt);
        } else if (response == 1) { // Se déconnecter - retourn à l'accueil
            showAccueil();
            if (from != null) from.dispose();
        }
    }

    public void cancellerEmprunt(JFrame from) {
        // Confirmation avant annulation
        String[] options = {"Oui", "Non"};
        int response = JOptionPane.showOptionDialog(
                from,
                "Êtes-vous sûr(e) ? La transaction sera annulée et aucun livre ne sera emprunté.",
                "Annuler la transaction",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[1]
        );

        if (response == 0) { // Oui
            // Annuler l'emprunt sans le sauvegarder
            empruntController.cancellerEmprunt();

            // Retourner à l'accueil
            if (from != null) from.dispose();
            showAccueil();
        }
    }
}
