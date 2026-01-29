package conception.LibrarySystem;

import LibrarySystem.controller.AffichageController;
import LibrarySystem.DAL.DB;

public class Main {
    public static void main(String[] args) {
        DB database = new DB();
        // Initialise la base de données (création des tables si nécessaire)
        database.initialisationDB();

        AffichageController affichage = new AffichageController();
        affichage.showAccueil();

    }
}
