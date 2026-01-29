package LibrarySystem.DAL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Nous avons utilisé ce site à titre de référence dans l'implémentation de la connexion avec
// la base de données SQLite.
// Cette classe nous permet d'établir une connexion avec la base de données SQLite et d'initialiser les tables.
public final class DB {

    // Fichier SQLite relatif au projet (créé au besoin)
    private static final String URL = "jdbc:sqlite:data/librarySystem.db";
    private static Connection connexionPartagee;
    private static final Object lock = new Object();

    // Retourne une connexion partagée évite des connexions concurantes. Utilisation du design singelton afin
    // de limiter a une connexion active.
    public static Connection obtenirConnexion() {
        if (connexionPartagee == null) {
            synchronized (lock) {
                if (connexionPartagee == null) {
                    try {
                        connexionPartagee = DriverManager.getConnection(URL);
                        ActivationClesEtrangeres(connexionPartagee);
                    } catch (Exception e) {
                        throw new RuntimeException("Erreur lors de l'ouverture de la connexion SQLite", e);
                    }
                }
            }
        }
        return connexionPartagee;
    }

    // Pour SQLite, l'activation des clés étrangères est par connexion
    private static void ActivationClesEtrangeres(Connection conn) throws SQLException {
        try (Statement s = conn.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
    }

    // Initialise la base de données
    public void initialisationDB() {
        Connection conn = obtenirConnexion();
        try (Statement stmt = conn.createStatement()) {
            // Réduire les risques de verrous et améliorer la concurrence lecture/écriture
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA busy_timeout=5000");

            // Création de la table Livre
            String sqlCreateLivre =
                    "CREATE TABLE IF NOT EXISTS Livre (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "titre TEXT NOT NULL, " +
                            "auteur TEXT NOT NULL, " +
                            "edition TEXT NOT NULL, " +
                            "anneeParution INTEGER NOT NULL, " +
                            "pages INTEGER NOT NULL" +
                            ");";
            stmt.execute(sqlCreateLivre);

            // Création de la table Usager
            String sqlCreateUsager =
                    "CREATE TABLE IF NOT EXISTS Usager (" +
                            "compte TEXT PRIMARY KEY, " +
                            "pin TEXT NOT NULL," +
                            "nom Text Not null,"+
                            "prenom Text not null"+
                            ");";
            stmt.execute(sqlCreateUsager);

            // Création de la table Exemplaire (lié à Livre)
            String sqlCreateExemplaire =
                    "CREATE TABLE IF NOT EXISTS Exemplaire (" +
                            "rfid INTEGER PRIMARY KEY, " +
                            "livre_id INTEGER NOT NULL, " +
                            "enEmprunt bit not null default(0),"+
                            "antivolActif bit not null default(1),"+
                            "FOREIGN KEY(livre_id) REFERENCES Livre(id) ON UPDATE CASCADE ON DELETE RESTRICT" +
                            ")";
            stmt.execute(sqlCreateExemplaire);

            // Création de la table Emprunt (un emprunt par usager, plusieurs exemplaires via table d'association)
            String sqlCreateEmprunt =
                    "CREATE TABLE IF NOT EXISTS Emprunt (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "compte TEXT NOT NULL, " +
                            "dateRetour TEXT NOT NULL, " + // ISO-8601 string (LocalDate)
                            "FOREIGN KEY(compte) REFERENCES Usager(compte) ON UPDATE CASCADE ON DELETE RESTRICT" +
                            ");";
            stmt.execute(sqlCreateEmprunt);

            // Table d'association Emprunt-Exemplaire (plusieurs exemplaires par emprunt)
            String sqlCreateEmpruntItem =
                    "CREATE TABLE IF NOT EXISTS EmpruntItem (" +
                            "emprunt_id INTEGER NOT NULL, " +
                            "exemplaire_rfid TEXT NOT NULL, " +
                            "PRIMARY KEY (emprunt_id, exemplaire_rfid), " +
                            "FOREIGN KEY(emprunt_id) REFERENCES Emprunt(id) ON UPDATE CASCADE ON DELETE CASCADE, " +
                            "FOREIGN KEY(exemplaire_rfid) REFERENCES Exemplaire(rfid) ON UPDATE CASCADE ON DELETE RESTRICT" +
                            ");";
            stmt.execute(sqlCreateEmpruntItem);

            // Insertion initiale des livres (compatible SQLite)
            // On insère seulement si la table est vide pour éviter les doublons au démarrage suivant.
            //on
            int nbLignes = VerificationInsertData("Livre", stmt);
            if (nbLignes == 0 ) {
                String sqlInsertLivre =
                        "INSERT INTO Livre (titre, auteur, edition, anneeParution, pages) VALUES " +
                                "('La Peste','Albert Camus','Gallimard',1947,336)," +
                                "('L''Étranger','Albert Camus','Folio',1942,185)," +
                                "('Les Misérables','Victor Hugo','Folio Classique',1862,1488)," +
                                "('Le Petit Prince','Antoine de Saint-Exupéry','Gallimard',1943,96)," +
                                "('1984','George Orwell','Secker & Warburg',1949,328)," +
                                "('Le Rouge et le Noir','Stendhal','Garnier',1830,544)," +
                                "('Le Comte de Monte-Cristo','Alexandre Dumas','Pocket',1846,1312)," +
                                "('Madame Bovary','Gustave Flaubert','Michel Lévy',1857,384)," +
                                "('L''Alchimiste','Paulo Coelho','HarperCollins',1988,20)," +
                                "('Le Seigneur des Anneaux','J.R.R. Tolkien','Allen & Unwin',1954,1216)," +
                                "('Fables','Jean de La Fontaine','GF Flammarion',1668,320)," +
                                "('Crime et Châtiment','Fiodor Dostoïevski','Actes Sud',1866,671)," +
                                "('Le Vieil Homme et la Mer','Ernest Hemingway','Scribner',1952,127)," +
                                "('Don Quichotte','Miguel de Cervantes','Folio Classique',1605,940)," +
                                "('L’Île Mystérieuse','Jules Verne','Hetzel',1874,768)," +
                                "('La Condition Humaine','André Malraux','Gallimard',1933,320)," +
                                "('Bel-Ami','Guy de Maupassant','Pocket',1885,416)," +
                                "('Germinal','Émile Zola','Folio',1885,592)," +
                                "('Orgueil et Préjugés','Jane Austen','Penguin Classics',1813,432)," +
                                "('Fahrenheit 451','Ray Bradbury','Ballantine Books',1953,194)";
                stmt.execute(sqlInsertLivre);
            }

            nbLignes = VerificationInsertData("Exemplaire", stmt);
            if (nbLignes == 0 ) {
                String sqlInsertExemplaire = "Insert into Exemplaire (RFID, Livre_id) values" +
                        "('123456',1)," +
                        "('234567',2)," +
                        "('345678',3)," +
                        "('456789',4)," +
                        "('567890',5)," +
                        "('678901',6)," +
                        "('789012',7)," +
                        "('890123',8)," +
                        "('901234',9)," +
                        "('102345',10)," +
                        "('112233',11)," +
                        "('223344',12)," +
                        "('334455',13)," +
                        "('445566',14)," +
                        "('556677',15)," +
                        "('667788',16)," +
                        "('778899',17)," +
                        "('889900',18)," +
                        "('990011',19)," +
                        "('101112',20),"+
                        "('111213',1)," +
                        "('121314',2)," +
                        "('131415',1)," +
                        "('141516',2)," +
                        "('151617',3)," +
                        "('161718',3)," +
                        "('171819',3)";
                stmt.execute(sqlInsertExemplaire);
            }

            nbLignes = VerificationInsertData("Usager", stmt);
            if (nbLignes == 0 ) {
                String sqlInsertUsager = "INSERT INTO Usager (compte, pin, nom, prenom) VALUES " +
                        "('jean123', '1234', 'Jean', 'Jean'), " +
                        "('jeanne456', '4567', 'Jeannne', 'Jeanne') ";
                stmt.execute(sqlInsertUsager);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de données", e);
        }
    }

    public int VerificationInsertData(String table, Statement stmt) {
        try {
            ResultSet resultat = stmt.executeQuery("Select ifnull(count(*),0) from " + table);
            int nbLignes = resultat.getInt(1);
            return nbLignes;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}


