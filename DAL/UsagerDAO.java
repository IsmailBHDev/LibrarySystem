package LibrarySystem.DAL;

import LibrarySystem.model.Usager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsagerDAO {

    // Recherche un usager par compte et pin
    public Usager authentifier(String compte, String pin) {
        final String sql = "SELECT compte, pin, nom, prenom FROM Usager WHERE compte = ? AND pin = ? LIMIT 1";
        
        Connection conn = DB.obtenirConnexion();
        
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, compte);
            ps.setString(2, pin);
            
            ResultSet resultat = ps.executeQuery();
            if (resultat.next()) {
                return UsagerMapper(resultat);
            }
            ps.close();
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'authentification de l'usager: " + compte, e);
        }
    }

    // Crée un objet Usager à partir des données de la base de données
    public Usager UsagerMapper(ResultSet resultat) throws SQLException {
        String compte = resultat.getString("compte");
        String pin = resultat.getString("pin");
        String nom = resultat.getString("nom");
        String prenom = resultat.getString("prenom");
        return new Usager(compte, pin, nom, prenom);
    }
}
