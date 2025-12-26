package com.github.thoughtstorm06.repository;

import java.sql.*;
import com.github.thoughtstorm06.config.DatabasePool;
import com.github.thoughtstorm06.model.User;

public class Access {

    public boolean signUp(User user) {
        String sql = "INSERT INTO user (user_name, user_id) VALUES (?, ?)";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setInt(2, user.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            // Handle duplicate IDs specifically
            if (e instanceof SQLIntegrityConstraintViolationException) {
                System.err.println("Error: User ID " + user.getId() + " already exists.");
            } else {
                e.printStackTrace();
            }
            return false;
        }
    }

    public boolean signIn(User user) {
        String sql = "SELECT 1 FROM user WHERE user_name = ? AND user_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setInt(2, user.getId());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next(); // Returns true if a record was found
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        // Removed finally { return 0; } - it was overriding your logic!
    }

    public boolean updateName(User user, String newName) {
        String sql = "UPDATE user SET user_name = ? WHERE user_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newName);
            pstmt.setInt(2, user.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(User user) {
        String sql = "DELETE FROM user WHERE user_name = ? AND user_id = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setInt(2, user.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}