package com.github.thoughtstorm06.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.github.thoughtstorm06.config.DatabasePool;
import com.github.thoughtstorm06.model.Message;

public class messageStoring {

    public void storeMessage(int userId, Message message) {
        // Ensure table name 'messages' matches your DB
        String sql = "INSERT INTO message (userId, senderName, receiverId, senTime, content) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setString(2, message.getSenderName());
            pstmt.setInt(3, message.getReceiverId());
            pstmt.setTimestamp(4, Timestamp.valueOf(message.getSenTime()));
            
            // FIX: Use getContent() to avoid the null-return from the privacy check
            pstmt.setString(5, message.getContent()); 
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("[DB] Message stored successfully.");
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Could not store message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Message> retrieveMessages(int userId, int partnerId) {
        List<Message> messageList = new ArrayList<>();
        // REVISED SQL: Fetch messages for both sides of the conversation
        String sql = "SELECT userId, senderName, receiverId, senTime, content FROM message " +
                     "WHERE (userId = ? AND receiverId = ?) " +
                     "OR (userId = ? AND receiverId = ?) " +
                     "ORDER BY senTime ASC";
        
        try (Connection conn = DatabasePool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, partnerId);
            pstmt.setInt(3, partnerId);
            pstmt.setInt(4, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    Message message = new Message(
                        rs.getString("senderName"), 
                        rs.getInt("receiverId"), 
                        rs.getString("content")
                    );
                    
                    message.setUserId(rs.getInt("userId"));
                    message.setSenTime(rs.getTimestamp("senTime").toLocalDateTime());
                    messageList.add(message);
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB Error] Could not retrieve messages: " + e.getMessage());
            e.printStackTrace();
        }
        return messageList;
    }
}