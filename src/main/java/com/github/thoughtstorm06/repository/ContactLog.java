package com.github.thoughtstorm06.repository;

import java.sql.*;
import com.github.thoughtstorm06.config.DatabasePool;
import com.github.thoughtstorm06.model.Conversation;
import java.util.HashMap;
import java.util.Map;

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

    public boolean deleteContactLog(int userId, int memberId) {
        String sql = "DELETE FROM conversation WHERE userId = ? AND memberId = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, memberId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) 
                return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateChatName(int userId, int memberId, String newChatName) {
        String sql = "UPDATE conversation SET chatName = ? WHERE userId = ? AND memberId = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newChatName);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, memberId);
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) 
                return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Map<String,Integer> readContactLog(int userId) {
        Map<String, Integer> contact = new HashMap<>();
        String sql = "SELECT chatName, memberId FROM conversation WHERE userId = ?";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            // FIX: Added ResultSet to try-with-resources
            try (ResultSet rs = pstmt.executeQuery()) {
                
                while (rs.next()) {
                    contact.put(rs.getString("chatName"), rs.getInt("memberId"));
                }
                return contact;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return contact;
    }
}