package com.github.thoughtstorm06.repository;

import java.sql.*;
import com.github.thoughtstorm06.config.DatabasePool;
import com.github.thoughtstorm06.model.Conversation;

public class contactLog {

    public void addContactLog(int userId, Conversation conversation) {
        String sql = "INSERT INTO conversation (userId, chatName, memberId) VALUES (?, ?, ?)";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setString(2, conversation.getChatName());
            pstmt.setInt(3, conversation.getMemberId());
            
            // FIX: Changed .execute() to .executeUpdate()
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Contact log added successfully.");
            } else {
                System.out.println("Failed to add contact log.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteContactLog(int userId, int memberId) {
        String sql = "DELETE FROM conversation WHERE userId = ? AND memberId = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, memberId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Contact log deleted successfully.");
            } else {
                System.out.println("No contact log found to delete.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateChatName(int userId, int memberId, String newChatName) {
        String sql = "UPDATE conversation SET chatName = ? WHERE userId = ? AND memberId = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newChatName);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, memberId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Chat name updated successfully.");
            } else {
                System.out.println("No contact log found to update.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void readContactLog(int userId) {
        String sql = "SELECT chatName, memberId FROM conversation WHERE userId = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            // FIX: Added ResultSet to try-with-resources
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String chatName = rs.getString("chatName");
                    int memberId = rs.getInt("memberId");
                    System.out.println("Chat Name: " + chatName + ", Member ID: " + memberId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}