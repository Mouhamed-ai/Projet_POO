package dao;

import java.sql.*;

public class AdminDAO {
    public boolean checkLogin(String user, String pass) {
        String sql = "SELECT * FROM admins WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, user);
            ps.setString(2, pass);
            
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // Retourne true si une ligne est trouvée
            }
        } catch (SQLException e) {
            System.err.println("[ERREUR LOGIN] " + e.getMessage());
            return false;
        }
    }
}