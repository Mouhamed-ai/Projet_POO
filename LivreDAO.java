package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Livre;

/**
 * DAO pour la gestion des livres.
 * Respecte l'usage obligatoire des Collections Java (ArrayList, Map).
 */
public class LivreDAO {

    // 1. AJOUTER UN LIVRE
    public void ajouterLivre(Livre livre) {
        String query = "INSERT INTO livres (titre, auteur, isbn, quantite_totale, quantite_disponible) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getIsbn());
            stmt.setInt(4, livre.getQuantiteTotale());
            stmt.setInt(5, livre.getQuantiteDisponible());
            
            int rowsAffected = stmt.executeUpdate();

            // Récupération de l'ID généré pour mettre à jour l'objet Java
            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        livre.setIdLivre(rs.getInt(1));
                    }
                }
                System.out.println("Livre ajouté : " + livre.getTitre() + " (ID: " + livre.getIdLivre() + ")");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    // 2. RÉCUPÉRER TOUS LES LIVRES (Usage de List/ArrayList)
    public List<Livre> getAllLivres() {
        List<Livre> livres = new ArrayList<>(); 
        String query = "SELECT * FROM livres";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                livres.add(new Livre(
                    rs.getInt("id_livre"),
                    rs.getString("titre"),
                    rs.getString("auteur"),
                    rs.getString("isbn"),
                    rs.getInt("quantite_totale"),
                    rs.getInt("quantite_disponible")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération : " + e.getMessage());
        }
        return livres;
    }

    // 3. MODIFIER UN LIVRE
    public void modifierLivre(Livre livre) {
        String query = "UPDATE livres SET titre=?, auteur=?, isbn=?, quantite_totale=?, quantite_disponible=? WHERE id_livre=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getIsbn());
            stmt.setInt(4, livre.getQuantiteTotale());
            stmt.setInt(5, livre.getQuantiteDisponible());
            stmt.setInt(6, livre.getIdLivre());
            
            stmt.executeUpdate();
            System.out.println("Livre ID " + livre.getIdLivre() + " mis à jour.");
        } catch (SQLException e) {
            System.err.println("Erreur modification : " + e.getMessage());
        }
    }

    // 4. SUPPRIMER UN LIVRE
    public void supprimerLivre(int id) {
        String query = "DELETE FROM livres WHERE id_livre = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Livre supprimé.");
        } catch (SQLException e) {
            System.err.println("Erreur suppression : " + e.getMessage());
        }
    }

    // 5. RECHERCHER (Titre, Auteur ou ISBN)
    public List<Livre> rechercherLivres(String motCle) {
        List<Livre> resultats = new ArrayList<>();
        String query = "SELECT * FROM livres WHERE titre LIKE ? OR auteur LIKE ? OR isbn LIKE ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            String filtre = "%" + motCle + "%";
            stmt.setString(1, filtre);
            stmt.setString(2, filtre);
            stmt.setString(3, filtre);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultats.add(new Livre(
                        rs.getInt("id_livre"),
                        rs.getString("titre"),
                        rs.getString("auteur"),
                        rs.getString("isbn"),
                        rs.getInt("quantite_totale"),
                        rs.getInt("quantite_disponible")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur recherche : " + e.getMessage());
        }
        return resultats;
    }

    // --- MÉTHODES BONUS POUR LE DASHBOARD ET STATS ---

    // 6. COMPTEUR TOTAL DE LIVRES
    public int getTotalLivres() {
        String sql = "SELECT SUM(quantite_totale) FROM livres";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // 7. STATISTIQUES POUR LE PIE CHART (Disponible vs Sortis)
    public int[] getStatsStock() {
        int total = 0;
        int dispo = 0;
        String sql = "SELECT SUM(quantite_totale), SUM(quantite_disponible) FROM livres";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                total = rs.getInt(1);
                dispo = rs.getInt(2);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new int[]{dispo, (total - dispo)}; // [Disponibles, Empruntés]
    }

    // 8. TOP 5 LIVRES LES PLUS EMPRUNTÉS (Pour le BarChart)
    // On utilise Map pour ne pas importer de classes JavaFX ici (Respect du MVC)
    public Map<String, Integer> getTop5LivresData() {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT l.titre, COUNT(e.id_emprunt) as total_emprunts " +
                     "FROM livres l JOIN emprunts e ON l.id_livre = e.id_livre " +
                     "GROUP BY l.id_livre ORDER BY total_emprunts DESC LIMIT 5";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("titre"), rs.getInt("total_emprunts"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return stats;
    }
}