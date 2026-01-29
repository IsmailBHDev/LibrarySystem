package LibrarySystem.DAL;

import LibrarySystem.model.Livre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LivreDao {

    //retourne le livre selon l'identifiant reçu en param.
    public Livre RechercherParId(Connection conn, int id) {
        //String pour la requête de recherche
        final String sql = "SELECT titre, auteur, edition, anneeParution, pages FROM Livre WHERE id = ? LIMIT 1";
        
        Connection c = (conn != null) ? conn : DB.obtenirConnexion();
        
        try {
            PreparedStatement ps = c.prepareStatement(sql);
            //Ajout du param de recherche id à la requête
            ps.setInt(1, id);

            ResultSet resultat = ps.executeQuery();
            //Ici on verifie que la query a bien retournée une valeur afin de l'envoyer au mapper sinon on retourne null
            if (resultat.next()) {
                return LivreMapper(resultat);
            }
            ps.close();
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du Livre avec id=" + id, e);
        }
    }

    // Création d'un objet Livre via les données dans la base de données.
    public Livre LivreMapper(ResultSet resultat) throws SQLException {
        String titre = resultat.getString("titre");
        String auteur = resultat.getString("auteur");
        String edition = resultat.getString("edition");
        int anneeParution = resultat.getInt("anneeParution");
        int pages = resultat.getInt("pages");
        return new Livre(titre, auteur, edition, anneeParution, pages);
    }
}
