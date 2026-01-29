package LibrarySystem.DAL;

import LibrarySystem.model.Exemplaire;
import LibrarySystem.model.Livre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class ExemplaireDAO {

    private final LivreDao livreDao = new LivreDao();

    // Recherche un exemplaire par son identifiant RFID.
    public Exemplaire RechercherParRFID(String rfid) {
        return RechercherParRFID(null, rfid);
    }

    public Exemplaire RechercherParRFID(Connection conn, String rfid) {
        final String sql = "SELECT rfid, livre_id, enEmprunt, antivolActif FROM Exemplaire WHERE rfid = ? LIMIT 1";
        
        Connection c = (conn != null) ? conn : DB.obtenirConnexion();

        try {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, rfid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return exemplaireMapper(c, rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération de l'exemplaire RFID=" + rfid, e);
        }
    }

    public void miseAjourExemplaire(Connection conn, java.util.List<Exemplaire> exemplaires) {
        final String sql = "Update Exemplaire set enEmprunt = 1, antivolActif = 0 where RFID = ?";
        
        Connection c = (conn != null) ? conn : DB.obtenirConnexion();
        
        try (PreparedStatement psItem = c.prepareStatement(sql)) {
            for (Exemplaire ex : exemplaires) {
                psItem.setString(1, ex.getRfid());
                psItem.addBatch();
            }
            psItem.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour d'un ou des exemplaires.", e);
        }
    }
    
    //Méthode permettant la création d'objet Exemplaire avec les données
    public Exemplaire exemplaireMapper(Connection conn, ResultSet rs) throws SQLException {
        String rfid = rs.getString("rfid");
        Boolean enEmprunt = rs.getBoolean("enEmprunt");
        Boolean antivolActif = rs.getBoolean("antivolActif");
        int livreId = rs.getInt("livre_id");
        // chercher le Livre associé via LivreDao
        Livre livre = livreDao.RechercherParId(conn, livreId);
        return new Exemplaire(rfid, livre, enEmprunt, antivolActif);
    }
}
