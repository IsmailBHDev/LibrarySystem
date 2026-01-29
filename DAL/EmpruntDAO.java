package LibrarySystem.DAL;

import LibrarySystem.model.Emprunt;
import LibrarySystem.model.Exemplaire;
import LibrarySystem.model.Usager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.List;


//DAO pour la gestion des emprunts et de les exemplaires qui y sont associés.
public class EmpruntDAO {

    private final ExemplaireDAO exemplaireDAO = new ExemplaireDAO();

    // Insère un emprunt et ses exemplaires associés (simple et transactionnel).
    public Emprunt InsertEmpruntDB(Emprunt emprunt) {
        final String sqlInsertEmprunt = "INSERT INTO Emprunt(compte, dateRetour) VALUES (?, ?)";
        final String sqlInsertItem    = "INSERT INTO EmpruntItem(emprunt_id, exemplaire_rfid) VALUES (?, ?)";

        Connection c = DB.obtenirConnexion();
        try {
            c.setAutoCommit(false);

            int empruntId;

            try (PreparedStatement ps = c.prepareStatement(sqlInsertEmprunt)) {
                ps.setString(1, emprunt.getUsager().getCompte());
                ps.setString(2, emprunt.getDateRetour().toString());
                ps.executeUpdate();
            }

            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT last_insert_rowid()")) {
                rs.next();
                empruntId = rs.getInt(1);
            }

            List<Exemplaire> exemplaires = emprunt.getExemplaires();
            try (PreparedStatement psItem = c.prepareStatement(sqlInsertItem)) {
                for (Exemplaire ex : exemplaires) {
                    psItem.setInt(1, empruntId);
                    psItem.setString(2, ex.getRfid());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            // Mise à jour des exemplaires dans LA MÊME TRANSACTION/CONNEXION
            exemplaireDAO.miseAjourExemplaire(c, exemplaires);

            c.commit();
            c.setAutoCommit(true);
            return emprunt;
        } catch (SQLException e) {
            try {
                c.rollback();
                c.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Erreur lors de la création de l'emprunt", e);
        }
    }
    //TODO methode qui retourne tout les emprunt de l'usager (si le temps le permet).

}
