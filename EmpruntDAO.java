package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Emprunt;

public class EmpruntDAO {

    /**
     * ENREGISTRER UN EMPRUNT
     * Adapté pour le TRIGGER 'before_emprunt_insert'
     */
    public void enregistrerEmprunt(Emprunt e) throws SQLException {
        // On n'envoie PAS la date_retour_prevue car ton TRIGGER la calcule 
        // automatiquement (Date + 14 jours).
        String sql = "INSERT INTO emprunts (id_utilisateur, id_livre, date_emprunt) VALUES (?, ?, ?)";
        
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setInt(1, e.getId_utilisateur());
            ps.setInt(2, e.getId_livre());
            ps.setDate(3, Date.valueOf(LocalDate.now())); // On envoie la date du jour
            
            ps.executeUpdate();
            // Note : Le trigger 'after_emprunt_insert' a déjà baissé le stock de -1 ici.
        }
    }

    /**
     * ENREGISTRER UN RETOUR
     * Adapté pour le TRIGGER 'before_emprunt_update_return'
     */
    public void enregistrerRetour(int id_emprunt, LocalDate dateRetour) {
        // On met seulement à jour la date de retour effective.
        // Ton TRIGGER va calculer la pénalité via DATEDIFF automatiquement.
        String sql = "UPDATE emprunts SET date_retour_effective = ? WHERE id_emprunt = ?";
        
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setDate(1, Date.valueOf(dateRetour));
            ps.setInt(2, id_emprunt);
            ps.executeUpdate();
            // Note : Le trigger 'after_emprunt_update_return' a déjà remonté le stock de +1.
            
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * HISTORIQUE COMPLET
     * Avec jointures pour l'affichage JavaFX
     */
    public List<Emprunt> getHistoriqueEmprunts() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT e.*, u.nom, l.titre FROM emprunts e " +
                     "JOIN utilisateurs u ON e.id_utilisateur = u.id_utilisateur " +
                     "JOIN livres l ON e.id_livre = l.id_livre ORDER BY e.id_emprunt DESC";
        
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                Emprunt e = new Emprunt();
                e.setId_emprunt(rs.getInt("id_emprunt"));
                e.setId_utilisateur(rs.getInt("id_utilisateur"));
                e.setId_livre(rs.getInt("id_livre"));
                e.setNomUtilisateur(rs.getString("nom"));
                e.setTitreLivre(rs.getString("titre"));

                // Conversion SQL Date -> LocalDate pour JavaFX
                if (rs.getDate("date_emprunt") != null) 
                    e.setDate_emprunt(rs.getDate("date_emprunt").toLocalDate());
                
                if (rs.getDate("date_retour_prevue") != null) 
                    e.setDate_retour_prevue(rs.getDate("date_retour_prevue").toLocalDate());
                
                if (rs.getDate("date_retour_effective") != null) 
                    e.setDate_retour_effective(rs.getDate("date_retour_effective").toLocalDate());

                // La pénalité est celle calculée par le TRIGGER en base
                e.setPenalite(rs.getDouble("penalite"));
                
                emprunts.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return emprunts;
    }

    /**
     * RÉCUPÉRER LES NOTIFICATIONS DE RETARD (Pour le Dashboard)
     */
    public List<Emprunt> getNotificationsRetard() {
        List<Emprunt> retards = new ArrayList<>();
        // On récupère les infos et le calcul de jours de retard fait par SQL
        String sql = "SELECT e.*, u.nom, l.titre, DATEDIFF(CURDATE(), e.date_retour_prevue) as jours_diff " +
                     "FROM emprunts e " +
                     "JOIN utilisateurs u ON e.id_utilisateur = u.id_utilisateur " +
                     "JOIN livres l ON e.id_livre = l.id_livre " +
                     "WHERE e.date_retour_effective IS NULL AND e.date_retour_prevue < CURDATE()";
        
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                Emprunt e = new Emprunt();
                e.setNomUtilisateur(rs.getString("nom"));
                e.setTitreLivre(rs.getString("titre"));
                e.setPenalite(rs.getInt("jours_diff") * 1.0); // Règle : 1 XX par jour
                retards.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return retards;
    }

    /**
     * COMPTEUR DE RETARDS (Pour le Dashboard)
     */
    public int getTotalRetardsCount() {
        String sql = "SELECT COUNT(*) FROM emprunts WHERE date_retour_effective IS NULL AND date_retour_prevue < CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}