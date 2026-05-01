package groupassignment.vehicle_identification_system.dao;

import groupassignment.vehicle_identification_system.model.AuthUser;
import groupassignment.vehicle_identification_system.util.DBConnection;
import java.sql.*;

public class UserDAO {

    public boolean registerUser(AuthUser user) {
        String sql = "INSERT INTO users(username, password, role) VALUES(?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole());

            ps.executeUpdate();
            System.out.println("✅ Registration SUCCESS: " + user.getUsername());
            return true;

        } catch (SQLException e) {
            System.err.println("❌ REGISTRATION FAILED: " + e.getMessage());
            return false;
        }
    }

    //  UPDATED LOGIN
    public AuthUser loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("✅ LOGIN SUCCESS: " + username);

                return new AuthUser(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("❌ LOGIN FAILED");
        return null;
    }
}