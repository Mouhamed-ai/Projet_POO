package dao;
import model.Reservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {
    
    public void reserver(int idUser, int idLivre) throws SQLException {
        String sql = "INSERT INTO reservations (id_utilisateur, id_livre, date_reservation) VALUES (?, ?, CURDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.setInt(2, idLivre);
            ps.executeUpdate();
        }
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> liste = new ArrayList<>();
        String sql = "SELECT r.*, u.nom, l.titre FROM reservations r " +
                     "JOIN utilisateurs u ON r.id_utilisateur = u.id_utilisateur " +
                     "JOIN livres l ON r.id_livre = l.id_livre";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Reservation(
                    rs.getInt("id_reservation"), rs.getInt("id_utilisateur"),
                    rs.getInt("id_livre"), rs.getDate("date_reservation").toLocalDate(),
                    rs.getString("statut"), rs.getString("nom"), rs.getString("titre")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }
}