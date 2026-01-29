package LibrarySystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Emprunt {
    private Usager usager;
    private List<Exemplaire> exemplaires = new ArrayList<>();
    private LocalDate dateRetour;
    public final int DELAIS_RETOUR  = 15; //jours

    public Emprunt(Usager usager) {
        this.usager = usager;
        this.dateRetour = LocalDate.now().plusDays(DELAIS_RETOUR); // Date de retour des emprunt
    }

    public List<Exemplaire> getExemplaires() { return exemplaires; }
    public LocalDate getDateRetour() { return dateRetour; }
    public Usager getUsager() { return usager; }

    // Ajoute un exemplaire à l'emprunt
    public void ajouterExemplaire(Exemplaire ex) {
        exemplaires.add(ex);
    }


     // Vérifie si un exemplaire avec le RFID donné existe déjà dans cet emprunt.
    public boolean contientExemplaireParRFID(String rfid) {
        return exemplaires.stream().anyMatch(ex -> ex.getRfid().equals(rfid));
    }


    // Valide si un exemplaire peut être ajouté à cet emprunt
    public String validerAjoutExemplaire(Exemplaire ex) {
        if (ex == null) {
            return "Exemplaire introuvable.";
        }

        // Vérifie si déjà dans dans la liste des exemplaires  de l'emprunt en cours.
        if (contientExemplaireParRFID(ex.getRfid())) {
            return "Cet exemplaire a déjà été sélectionné.";
        }

        // Vérifie la disponibilité
        if (!ex.estDisponible()) {
            return  "Cet exemplaire est déjà en emprunt ou est indisponible.";
        }
        return null; // Pas d'erreur
    }

    // Vérifie si l'emprunt est vide
    public boolean estVide() {
        return exemplaires.isEmpty();
    }
}
